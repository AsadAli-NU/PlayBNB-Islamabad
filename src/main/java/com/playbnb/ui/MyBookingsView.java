package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Booking;
import com.playbnb.service.BookingService;
import com.playbnb.service.Session;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/** UC-12 Booking History (Player). Stats + status pills + date filter + smart buttons. */
public class MyBookingsView {

    public static Node build() {
        VBox container = new VBox(18);
        container.setPadding(new Insets(28));

        Label title = Theme.title("My Bookings");

        // --- Status filter chips ---
        ToggleGroup statusGroup = new ToggleGroup();
        ToggleButton tAll       = filterTab("All",       statusGroup, true);
        ToggleButton tUpcoming  = filterTab("Upcoming",  statusGroup, false);
        ToggleButton tCompleted = filterTab("Completed", statusGroup, false);
        ToggleButton tCancelled = filterTab("Cancelled", statusGroup, false);
        HBox tabBar = new HBox(8, tAll, tUpcoming, tCompleted, tCancelled);

        // --- Date filter ---
        DatePicker fromDate = new DatePicker(); fromDate.setPromptText("From");
        DatePicker toDate   = new DatePicker(); toDate.setPromptText("To");
        Button clearDates = new Button("Clear dates");
        clearDates.getStyleClass().add("ghost-button");

        HBox dateRow = new HBox(10,
                new VBox(2, Theme.muted("From"), fromDate),
                new VBox(2, Theme.muted("To"),   toDate),
                bottom(clearDates));
        dateRow.setAlignment(Pos.BOTTOM_LEFT);

        HBox statsRow = new HBox(14);
        VBox list = new VBox(10);
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("card-flat");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        AtomicReference<Runnable> refreshHolder = new AtomicReference<>();
        record BookingData(List<Booking> bookings, Set<Integer> reviewed) {}
        Runnable refresh = () -> {
            int pid = Session.get().getCurrentUser().getUserId();
            list.getChildren().setAll(loadingLabel());
            Task<BookingData> task = new Task<>() {
                @Override protected BookingData call() {
                    List<Booking> all = AppContext.get().bookings().historyForPlayer(pid);
                    Set<Integer> reviewed = all.stream()
                            .filter(b -> b.getStatus() == Booking.Status.COMPLETED)
                            .filter(b -> AppContext.get().reviews().hasReviewed(b.getBookingId()))
                            .map(Booking::getBookingId)
                            .collect(Collectors.toSet());
                    return new BookingData(all, reviewed);
                }
            };
            task.setOnSucceeded(ev -> {
                List<Booking> all = task.getValue().bookings();
                Set<Integer> reviewed = task.getValue().reviewed();
                long upcoming    = all.stream().filter(b -> b.getStatus() == Booking.Status.CONFIRMED).count();
                BigDecimal spent = all.stream()
                        .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
                        .map(Booking::getTotalCost)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                statsRow.getChildren().setAll(
                        Theme.statCard("Total Bookings", String.valueOf(all.size()), "blue"),
                        Theme.statCard("Upcoming",       String.valueOf(upcoming),   "green"),
                        Theme.statCard("Spent (PKR)",    spent.toPlainString(),      "amber"));

                Toggle sel = statusGroup.getSelectedToggle();
                String which = (sel instanceof ToggleButton tb) ? tb.getText() : "All";
                LocalDate from = fromDate.getValue();
                LocalDate to   = toDate.getValue();
                List<Booking> shown = all.stream()
                        .filter(b -> matchesStatus(b, which))
                        .filter(b -> from == null || !b.getBookingDate().toLocalDate().isBefore(from))
                        .filter(b -> to   == null || !b.getBookingDate().toLocalDate().isAfter(to))
                        .collect(Collectors.toList());

                list.getChildren().clear();
                if (shown.isEmpty()) {
                    list.getChildren().add(emptyState());
                } else {
                    for (Booking b : shown)
                        list.getChildren().add(bookingRow(b, reviewed.contains(b.getBookingId()), refreshHolder.get()));
                }
            });
            task.setOnFailed(ev -> {
                list.getChildren().clear();
                list.getChildren().add(Theme.muted("Failed to load bookings. Please try again."));
            });
            new Thread(task, "bookings-thread").start();
        };
        refreshHolder.set(refresh);

        statusGroup.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == null) statusGroup.selectToggle(a);   // never deselect all
            else refresh.run();
        });
        fromDate.valueProperty().addListener((o, a, b) -> refresh.run());
        toDate.valueProperty().addListener((o, a, b) -> refresh.run());
        clearDates.setOnAction(e -> { fromDate.setValue(null); toDate.setValue(null); });

        refresh.run();
        container.getChildren().addAll(title, statsRow, tabBar, dateRow, scroll);
        return container;
    }

    private static ToggleButton filterTab(String text, ToggleGroup g, boolean selected) {
        ToggleButton tb = Theme.chip(text);
        tb.setToggleGroup(g);
        if (selected) { tb.setSelected(true); tb.getStyleClass().add("selected"); }
        return tb;
    }

    private static boolean matchesStatus(Booking b, String filter) {
        return switch (filter) {
            case "Upcoming"  -> b.getStatus() == Booking.Status.CONFIRMED;
            case "Completed" -> b.getStatus() == Booking.Status.COMPLETED;
            case "Cancelled" -> b.getStatus() == Booking.Status.CANCELLED;
            default -> true;
        };
    }

    private static HBox bookingRow(Booking b, boolean alreadyReviewed, Runnable refresh) {
        Label icon = new Label("🏟"); icon.setStyle("-fx-font-size: 22px;");
        StackPane iconBox = new StackPane(icon);
        iconBox.setMinSize(44, 44); iconBox.setPrefSize(44, 44); iconBox.setMaxSize(44, 44);
        iconBox.setStyle("-fx-background-color: #16341e; -fx-background-radius: 8;");

        Label name = new Label("#" + b.getBookingId() + "  " + b.getVenueName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label when = new Label(
                b.getBookingDate().format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm"))
                + "  •  " + b.getDuration() + "h");
        when.getStyleClass().add("muted");
        VBox info = new VBox(2, name, when);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label statusPill = new Label(b.getStatus().name());
        statusPill.getStyleClass().addAll("pill",
                switch (b.getStatus()) {
                    case CONFIRMED -> "pill-green";
                    case COMPLETED -> "pill-blue";
                    case CANCELLED -> "pill-gray";
                });

        Label cost = new Label("PKR " + b.getTotalCost());
        cost.setStyle("-fx-text-fill: #58c96a; -fx-font-weight: bold; -fx-font-size: 14px;");

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("danger-button");
        cancelBtn.setDisable(b.getStatus() != Booking.Status.CONFIRMED);
        cancelBtn.setOnAction(e -> {
            if (!UiUtil.confirm("Cancel booking #" + b.getBookingId() + "?")) return;
            try {
                AppContext.get().bookings().cancel(b);
                UiUtil.info("Booking cancelled.");
                if (refresh != null) refresh.run();
            } catch (BookingService.BookingException ex) { UiUtil.error(ex.getMessage()); }
        });

        Button reviewBtn = new Button(alreadyReviewed ? "Reviewed ✓" : "Review");
        reviewBtn.getStyleClass().add(alreadyReviewed ? "ghost-button" : "success-button");
        reviewBtn.setDisable(b.getStatus() != Booking.Status.COMPLETED || alreadyReviewed);
        reviewBtn.setOnAction(e -> WriteReviewDialog.open(b, refresh));

        HBox actions = new HBox(8, cancelBtn, reviewBtn);

        HBox row = new HBox(14, iconBox, info, statusPill, cost, actions);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("card");
        row.setPadding(new Insets(12, 16, 12, 16));
        return row;
    }

    private static Node loadingLabel() {
        Label l = new Label("Loading…"); l.getStyleClass().add("muted"); return l;
    }

    private static Node bottom(Node n) {
        VBox v = new VBox(n); v.setAlignment(Pos.BOTTOM_LEFT); return v;
    }

    private static Node emptyState() {
        Label icon = new Label("📅"); icon.setStyle("-fx-font-size: 48px;");
        Label t = new Label("No bookings here"); t.getStyleClass().add("title");
        Label s = new Label("Try clearing the date or status filters.");
        s.getStyleClass().add("subtitle");
        VBox box = new VBox(8, icon, t, s);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(60));
        return box;
    }
}
