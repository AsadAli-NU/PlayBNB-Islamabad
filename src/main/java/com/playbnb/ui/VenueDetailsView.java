package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Amenity;
import com.playbnb.domain.Review;
import com.playbnb.domain.Sport;
import com.playbnb.domain.TimeSlot;
import com.playbnb.domain.Venue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javafx.concurrent.Task;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** UC-04 View Venue Details + UC-05 entry. Dark themed, slot grid, photos. */
public class VenueDetailsView {

    public static void show(Venue v) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(v.getVenueName());

        // -------- LEFT: Hero + info --------
        Sport primary = v.getSports().isEmpty() ? null : v.getSports().iterator().next();
        Node banner = Theme.banner(primary);
        Label ratingPill = new Label("★ " + String.format("%.1f", v.getOverallRating()));
        ratingPill.getStyleClass().addAll("pill", "pill-amber");
        StackPane bannerStack = new StackPane(banner, ratingPill);
        StackPane.setAlignment(ratingPill, Pos.TOP_LEFT);
        StackPane.setMargin(ratingPill, new Insets(10));

        Label name = Theme.title(v.getVenueName());
        Label addr = new Label("📍 " + v.getSector() + " — " + v.getFullAddress());
        addr.getStyleClass().add("muted");
        addr.setWrapText(true);

        Label price = pillBlock("PKR " + v.getPricePerHour() + " / hr", "pill-green");
        Label hours = pillBlock("⏰ " + v.getOperatingHoursStart() + " - " + v.getOperatingHoursEnd(), "pill-blue");
        Label cancel= pillBlock("Cancel ≥ " + v.getCancellationWindowHours() + "h prior", "pill-gray");
        FlowPane infoPills = new FlowPane(8, 8, price, hours, cancel);

        FlowPane sportsPane = new FlowPane(6, 6);
        for (Sport s : v.getSports()) {
            Label l = new Label(Theme.sportEmoji(s) + " " + s.getSportName());
            l.getStyleClass().add("tag");
            sportsPane.getChildren().add(l);
        }

        FlowPane amenitiesPane = new FlowPane(6, 6);
        for (Amenity a : v.getAmenities()) {
            Label l = new Label(a.getAmenityName());
            l.getStyleClass().add("tag");
            amenitiesPane.getChildren().add(l);
        }

        Label desc = new Label(v.getDescription() == null ? "" : v.getDescription());
        desc.setWrapText(true);

        VBox photosBox = buildPhotos(v.getPhotos());

        VBox left = new VBox(12,
                bannerStack, name, addr, infoPills,
                Theme.h2("Sports"), sportsPane,
                Theme.h2("Amenities"), amenitiesPane,
                Theme.h2("About"), desc,
                photosBox);
        left.setPadding(new Insets(20));
        left.setPrefWidth(440);

        // -------- RIGHT: Date + Slots + Booking + Reviews --------
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setDayCellFactory(dp -> new javafx.scene.control.DateCell() {
            @Override public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(LocalDate.now()));
            }
        });
        FlowPane slotsGrid = new FlowPane(8, 8);
        slotsGrid.setPadding(new Insets(8));
        slotsGrid.setMaxWidth(360);

        Label[] selectedHolder = new Label[1];
        TimeSlot[] selectedSlot = new TimeSlot[1];

        Spinner<Integer> dur = new Spinner<>(1, 6, 1);
        Label total = new Label("Total: PKR " + v.computeCost(1));
        total.setStyle("-fx-text-fill: #58c96a; -fx-font-weight: bold; -fx-font-size: 16px;");

        Button bookBtn = new Button("Confirm Booking →");
        bookBtn.getStyleClass().add("primary-button");
        bookBtn.setMaxWidth(Double.MAX_VALUE);
        bookBtn.setDisable(true);

        // Cache the slots so we don't query the database every time the duration changes
        @SuppressWarnings("unchecked")
        final List<TimeSlot>[] cachedSlots = new List[1];

        Runnable renderSlots = () -> {
            slotsGrid.getChildren().clear();
            selectedSlot[0] = null;
            selectedHolder[0] = null;
            bookBtn.setDisable(true);

            if (cachedSlots[0] == null) return;

            LocalTime openTime = v.getOperatingHoursStart();
            LocalTime closeTime = v.getOperatingHoursEnd();
            int durationHours = dur.getValue();

            for (TimeSlot s : cachedSlots[0]) {
                LocalTime start = s.getStartTime();

                // 1. Slot cannot start before the venue opens
                if (start.isBefore(openTime)) continue;

                // 2. Calculate when the game will end based on duration
                LocalTime end = start.plusHours(durationHours);

                // 3. Check if the game overflows past midnight
                boolean wrapped = end.isBefore(start) || end.equals(LocalTime.MIDNIGHT);

                if (closeTime.equals(LocalTime.MIDNIGHT)) {
                    // Venue closes at exactly midnight.
                    // An end time of midnight is perfect, but wrapping to 01:00 is invalid.
                    if (wrapped && !end.equals(LocalTime.MIDNIGHT)) continue;
                } else {
                    // Venue closes before midnight (e.g. 23:00).
                    // Wrapping past midnight is invalid, and finishing after closing time is invalid.
                    if (wrapped || end.isAfter(closeTime)) continue;
                }

                Label tile = new Label(start.format(DateTimeFormatter.ofPattern("HH:mm")));
                tile.getStyleClass().add("slot-tile");
                tile.getStyleClass().add(switch (s.getStatus()) {
                    case OPEN    -> "slot-open";
                    case BOOKED  -> "slot-booked";
                    case BLOCKED -> "slot-blocked";
                });

                if (s.getStatus() == TimeSlot.SlotStatus.OPEN) {
                    tile.setOnMouseClicked(e -> {
                        if (selectedHolder[0] != null) {
                            selectedHolder[0].getStyleClass().remove("slot-selected");
                            selectedHolder[0].getStyleClass().add("slot-open");
                        }
                        tile.getStyleClass().remove("slot-open");
                        tile.getStyleClass().add("slot-selected");
                        selectedHolder[0] = tile;
                        selectedSlot[0] = s;
                        bookBtn.setDisable(false);
                    });
                }
                slotsGrid.getChildren().add(tile);
            }
        };

        Runnable fetchSlots = () -> {
            slotsGrid.getChildren().clear();
            selectedSlot[0] = null;
            selectedHolder[0] = null;
            bookBtn.setDisable(true);
            if (datePicker.getValue() == null) return;
            
            LocalDate chosenDate = datePicker.getValue();
            Label loadingTile = new Label("Loading slots…");
            loadingTile.getStyleClass().add("muted");
            slotsGrid.getChildren().add(loadingTile);
            
            Task<List<TimeSlot>> slotTask = new Task<>() {
                @Override protected List<TimeSlot> call() {
                    return AppContext.get().venues().getSlotsForDate(v, chosenDate);
                }
            };
            slotTask.setOnSucceeded(ev -> {
                cachedSlots[0] = slotTask.getValue();
                renderSlots.run(); // Render the strictly validated slots
            });
            slotTask.setOnFailed(ev -> {
                cachedSlots[0] = null;
                slotsGrid.getChildren().clear();
                Throwable ex = slotTask.getException();
                String msg = ex != null ? ex.getMessage() : "Unknown error";
                slotsGrid.getChildren().add(Theme.muted("Failed to load slots: " + msg));
            });
            new Thread(slotTask, "slots-thread").start();
        };

        // Fetch from DB only when the date changes
        datePicker.valueProperty().addListener((o,a,b) -> fetchSlots.run());
        
        // Render from memory and re-validate when duration changes
        dur.valueProperty().addListener((o, a, b) -> {
            total.setText("Total: PKR " + v.computeCost(b));
            renderSlots.run();
        });
        
        fetchSlots.run();

        bookBtn.setOnAction(e -> {
            if (selectedSlot[0] == null) { UiUtil.error("Pick a time slot"); return; }
            BookingDialog.open(v, selectedSlot[0], () -> {
                fetchSlots.run();
                stage.close();
            });
        });

        // Reviews — loaded async
        Label reviewsHeader = Theme.h2("Reviews");
        VBox reviewsBox = new VBox(8);
        Label reviewsLoadingLbl = Theme.muted("Loading reviews…");
        reviewsBox.getChildren().add(reviewsLoadingLbl);
        ScrollPane reviewsScroll = new ScrollPane(reviewsBox);
        reviewsScroll.setFitToWidth(true);
        reviewsScroll.setMaxHeight(280);
        reviewsScroll.getStyleClass().add("card-flat");

        // Legend
        HBox legend = new HBox(8,
                legendDot("slot-open", "Open"),
                legendDot("slot-booked", "Booked"),
                legendDot("slot-blocked", "Blocked"),
                legendDot("slot-selected", "Selected"));
        legend.setAlignment(Pos.CENTER_LEFT);

        VBox right = new VBox(12,
                Theme.h2("Pick a date"),
                datePicker,
                legend,
                slotsGrid,
                new HBox(8, new Label("Duration:"), dur, Theme.hSpacer(), total),
                bookBtn,
                reviewsHeader,
                reviewsScroll);

        // Load reviews on background thread
        Task<List<Review>> reviewTask = new Task<>() {
            @Override protected List<Review> call() {
                return AppContext.get().reviews().reviewsFor(v.getVenueId());
            }
        };
        reviewTask.setOnSucceeded(ev -> {
            List<Review> reviews = reviewTask.getValue();
            reviewsBox.getChildren().clear();
            reviewsHeader.setText("Reviews (" + reviews.size() + ")");
            if (reviews.isEmpty()) {
                reviewsBox.getChildren().add(Theme.muted("No reviews yet."));
            } else {
                double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0);
                Label aggLabel = new Label(String.format("%.1f  ", avg) + starStr((int) Math.round(avg))
                        + "  " + reviews.size() + " review" + (reviews.size() == 1 ? "" : "s"));
                aggLabel.setStyle("-fx-text-fill: #f0c048; -fx-font-size: 15px; -fx-font-weight: bold;");
                reviewsBox.getChildren().add(aggLabel);
                for (Review r : reviews) reviewsBox.getChildren().add(reviewCard(r));
            }
        });
        reviewTask.setOnFailed(ev ->
                reviewsBox.getChildren().setAll(Theme.muted("Could not load reviews.")));
        new Thread(reviewTask, "reviews-thread").start();
        right.setPadding(new Insets(20));
        right.setPrefWidth(420);

        HBox content = new HBox(left, right);
        content.setStyle("-fx-background-color: #0d1117;");
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: #0d1117; -fx-background: #0d1117;");
        sp.getStyleClass().add("card-flat");

        Scene scene = new Scene(sp, 920, 720);
        scene.getStylesheets().add(VenueDetailsView.class.getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.showAndWait();
    }

    private static HBox legendDot(String klass, String label) {
        StackPane dot = new StackPane();
        dot.getStyleClass().add(klass);
        dot.setMinSize(16,16); dot.setPrefSize(16,16); dot.setMaxSize(16,16);
        Label l = new Label(label); l.getStyleClass().add("muted");
        HBox h = new HBox(6, dot, l);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private static Label pillBlock(String text, String tone) {
        Label l = new Label(text);
        l.getStyleClass().addAll("pill", tone);
        return l;
    }

    private static Node reviewCard(Review r) {
        Label stars = new Label(starStr(r.getRating()));
        stars.setStyle("-fx-text-fill: #f0c048; -fx-font-size: 15px;");
        Label who = new Label(r.getPlayerName() == null ? "Anonymous" : r.getPlayerName());
        who.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        String dateStr = r.getDateWritten() == null ? "" :
                r.getDateWritten().format(DateTimeFormatter.ofPattern("d MMM yyyy"));
        Label date = new Label(dateStr);
        date.getStyleClass().add("muted");
        HBox topRow = new HBox(8, stars, who, Theme.hSpacer(), date);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label comment = new Label(r.getComment() == null ? "" : r.getComment());
        comment.setWrapText(true);
        comment.setStyle("-fx-font-size: 13px;");
        VBox box = new VBox(6, topRow, comment);
        box.getStyleClass().add("card");
        box.setPadding(new Insets(12, 16, 12, 16));
        return box;
    }

    private static String starStr(int rating) {
        return "★".repeat(Math.max(0, Math.min(rating, 5)))
             + "☆".repeat(Math.max(0, 5 - Math.min(rating, 5)));
    }

    private static VBox buildPhotos(String csv) {
        VBox box = new VBox(8);
        if (csv == null || csv.isBlank()) return box;
        FlowPane pane = new FlowPane(8, 8);
        for (String url : csv.split("[;,]")) {
            String u = url.trim();
            if (u.isEmpty()) continue;
            try {
                Image img = new Image(u, 240, 140, true, true, true);
                ImageView iv = new ImageView(img);
                iv.setFitWidth(240); iv.setFitHeight(140); iv.setPreserveRatio(true);
                StackPane sp = new StackPane(iv);
                sp.setStyle("-fx-background-radius: 8; -fx-background-color: #161b22;");
                pane.getChildren().add(sp);
            } catch (Exception ignored) {}
        }
        if (!pane.getChildren().isEmpty()) {
            box.getChildren().addAll(Theme.h2("Photos"), pane);
        }
        return box;
    }
}