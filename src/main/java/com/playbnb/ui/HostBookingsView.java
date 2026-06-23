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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/** UC-09 View & Manage Booking Requests (Host). */
public class HostBookingsView {

    public static Node build() {
        VBox container = new VBox(18);
        container.setPadding(new Insets(28));

        Label title = Theme.title("Bookings");

        ToggleGroup g = new ToggleGroup();
        ToggleButton tAll       = chip("All", g, true);
        ToggleButton tUpcoming  = chip("Upcoming", g, false);
        ToggleButton tCompleted = chip("Completed", g, false);
        ToggleButton tCancelled = chip("Cancelled", g, false);
        HBox tabBar = new HBox(8, tAll, tUpcoming, tCompleted, tCancelled);

        HBox statsRow = new HBox(14);
        VBox list = new VBox(10);
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("card-flat");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        AtomicReference<Runnable> refreshHolder = new AtomicReference<>();
        Runnable refresh = () -> {
            int hostId = Session.get().getCurrentUser().getUserId();
            list.getChildren().setAll(loadingLabel());
            Task<List<Booking>> task = new Task<>() {
                @Override protected List<Booking> call() {
                    return AppContext.get().bookings().requestsForHost(hostId);
                }
            };
            task.setOnSucceeded(ev -> {
                List<Booking> all = task.getValue();
                long pending = all.stream().filter(b -> b.getStatus() == Booking.Status.CONFIRMED).count();
                BigDecimal revenue = all.stream()
                        .filter(b -> b.getStatus() == Booking.Status.COMPLETED)
                        .map(Booking::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add);
                statsRow.getChildren().setAll(
                        Theme.statCard("Total Bookings",      String.valueOf(all.size()), "blue"),
                        Theme.statCard("Pending Bookings",    String.valueOf(pending),    "amber"),
                        Theme.statCard("Total Revenue (PKR)", revenue.toPlainString(),    "green"));

                ToggleButton selected = (ToggleButton) g.getSelectedToggle();
                String which = selected == null ? "All" : selected.getText();
                List<Booking> shown = all.stream()
                        .filter(b -> matches(b, which))
                        .collect(Collectors.toList());

                list.getChildren().clear();
                if (shown.isEmpty()) {
                    list.getChildren().add(empty());
                } else {
                    for (Booking b : shown) list.getChildren().add(row(b, refreshHolder.get()));
                }
            });
            task.setOnFailed(ev -> {
                list.getChildren().clear();
                list.getChildren().add(Theme.muted("Failed to load bookings. Please try again."));
            });
            new Thread(task, "host-bookings-thread").start();
        };
        refreshHolder.set(refresh);

        g.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == null) g.selectToggle(a);
            else refresh.run();
        });

        refresh.run();
        container.getChildren().addAll(title, statsRow, tabBar, scroll);
        return container;
    }

    private static ToggleButton chip(String t, ToggleGroup g, boolean sel) {
        ToggleButton tb = Theme.chip(t);
        tb.setToggleGroup(g);
        if (sel) { tb.setSelected(true); tb.getStyleClass().add("selected"); }
        return tb;
    }
    private static boolean matches(Booking b, String f) {
        return switch (f) {
            case "Upcoming"  -> b.getStatus() == Booking.Status.CONFIRMED;
            case "Completed" -> b.getStatus() == Booking.Status.COMPLETED;
            case "Cancelled" -> b.getStatus() == Booking.Status.CANCELLED;
            default -> true;
        };
    }

    private static HBox row(Booking b, Runnable refresh) {
        Label name = new Label("#" + b.getBookingId() + "  " + b.getVenueName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label sub = new Label("Player: " + (b.getPlayerName() == null ? "?" : b.getPlayerName())
                + "  •  " + b.getBookingDate().format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm"))
                + "  •  " + b.getDuration() + "h");
        sub.getStyleClass().add("muted");
        VBox info = new VBox(2, name, sub);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label statusPill = new Label(b.getStatus().name());
        statusPill.getStyleClass().addAll("pill", switch (b.getStatus()) {
            case CONFIRMED -> "pill-green";
            case COMPLETED -> "pill-blue";
            case CANCELLED -> "pill-gray";
        });

        Label cost = new Label("PKR " + b.getTotalCost());
        cost.setStyle("-fx-text-fill: #58c96a; -fx-font-weight: bold;");

        Button complete = new Button("Mark Completed");
        complete.getStyleClass().add("success-button");
        complete.setDisable(b.getStatus() != Booking.Status.CONFIRMED);
        complete.setOnAction(e -> {
            try {
                AppContext.get().bookings().markCompleted(b);
                if (refresh != null) refresh.run();
            } catch (BookingService.BookingException ex) { UiUtil.error(ex.getMessage()); }
        });

        HBox row = new HBox(14, info, statusPill, cost, complete);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("card");
        row.setPadding(new Insets(12, 16, 12, 16));
        return row;
    }

    private static Node loadingLabel() {
        Label l = new Label("Loading…"); l.getStyleClass().add("muted"); return l;
    }

    private static Node empty() {
        Label icon = new Label("📭"); icon.setStyle("-fx-font-size: 48px;");
        Label t = new Label("No bookings yet"); t.getStyleClass().add("title");
        Label s = new Label("Once players book your venues, they'll appear here.");
        s.getStyleClass().add("subtitle");
        VBox box = new VBox(8, icon, t, s);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(60));
        return box;
    }
}
