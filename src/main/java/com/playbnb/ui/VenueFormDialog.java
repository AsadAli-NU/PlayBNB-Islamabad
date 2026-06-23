package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Amenity;
import com.playbnb.domain.Sport;
import com.playbnb.domain.TimeSlot;
import com.playbnb.domain.Venue;
import com.playbnb.service.Session;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** UC-07 List Venue / UC-08 Manage Venue (incl. block slots). */
public class VenueFormDialog {

    private static final String[][] AMENITIES = {
        {"Parking",         "🅿️"},
        {"Changing Rooms",  "🚿"},
        {"Lights",          "💡"},
        {"Washroom",        "🚻"},
        {"Cafeteria",       "☕"},
        {"First Aid",       "🩹"},
    };

    public static void open(Venue existing, Runnable onDone) {
        boolean editing = existing != null;
        Venue v = editing ? existing : new Venue();
        if (!editing) v.setHostId(Session.get().getCurrentUser().getUserId());

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(editing ? "Edit Venue" : "List a Venue");

        // ---- left column fields ----
        TextField name    = new TextField(safe(v.getVenueName()));
        TextArea  desc    = new TextArea(safe(v.getDescription())); desc.setPrefRowCount(3);
        TextField sector  = new TextField(safe(v.getSector()));
        TextField address = new TextField(safe(v.getFullAddress()));

        // ---- right column fields ----
        TextField price     = new TextField(v.getPricePerHour() == null ? "" : v.getPricePerHour().toString());
        TextField openTime  = new TextField(v.getOperatingHoursStart() == null ? "06:00" : v.getOperatingHoursStart().toString());
        TextField closeTime = new TextField(v.getOperatingHoursEnd()   == null ? "23:00" : v.getOperatingHoursEnd().toString());
        TextField cancelHrs = new TextField(String.valueOf(v.getCancellationWindowHours()));
        TextField photos    = new TextField(safe(v.getPhotos()));
        photos.setPromptText("Image URLs separated by ;");

        GridPane left = new GridPane(); left.setHgap(10); left.setVgap(8);
        int r = 0;
        left.add(new Label("Venue name"),   0, r); left.add(name,    1, r++);
        left.add(new Label("Description"),  0, r); left.add(desc,    1, r++);
        left.add(new Label("Sector"),       0, r); left.add(sector,  1, r++);
        left.add(new Label("Full address"), 0, r); left.add(address, 1, r++);

        GridPane right = new GridPane(); right.setHgap(10); right.setVgap(8);
        r = 0;
        right.add(new Label("Price/hour (PKR)"),  0, r); right.add(price,     1, r++);
        right.add(new Label("Open time"),         0, r); right.add(openTime,  1, r++);
        right.add(new Label("Close time"),        0, r); right.add(closeTime, 1, r++);
        right.add(new Label("Cancellation (hrs)"),0, r); right.add(cancelHrs, 1, r++);
        right.add(new Label("Photos (;-separated URLs)"), 0, r); right.add(photos, 1, r++);

        HBox columns = new HBox(20, left, right);

        // ---- sport pill chips ----
        Map<Sport, ToggleButton> sportBoxes = new LinkedHashMap<>();
        FlowPane sportsPane = new FlowPane(8, 8);
        for (Sport s : Sport.values()) {
            ToggleButton tb = Theme.chip(Theme.sportEmoji(s) + "  " + s.getSportName());
            tb.setSelected(v.getSports().contains(s));
            if (tb.isSelected()) tb.getStyleClass().add("selected");
            sportBoxes.put(s, tb);
            sportsPane.getChildren().add(tb);
        }

        // ---- amenity pill chips ----
        Map<String, ToggleButton> amenityBoxes = new LinkedHashMap<>();
        FlowPane amenityPane = new FlowPane(8, 8);
        for (String[] a : AMENITIES) {
            ToggleButton tb = Theme.chip(a[1] + "  " + a[0]);
            tb.setSelected(v.getAmenities().stream().anyMatch(x -> x.getAmenityName().equalsIgnoreCase(a[0])));
            if (tb.isSelected()) tb.getStyleClass().add("selected");
            amenityBoxes.put(a[0], tb);
            amenityPane.getChildren().add(tb);
        }

        Label err = new Label(); err.getStyleClass().add("error-text");
        Button save   = new Button(editing ? "Save Changes" : "List Venue");
        save.getStyleClass().add("primary-button");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("ghost-button");

        save.setOnAction(e -> {
            try {
                v.setVenueName(name.getText().trim());
                v.setDescription(desc.getText());
                v.setSector(sector.getText().trim());
                v.setFullAddress(address.getText().trim());
                v.setPricePerHour(new BigDecimal(price.getText().trim()));
                v.setOperatingHoursStart(LocalTime.parse(openTime.getText().trim()));
                v.setOperatingHoursEnd(LocalTime.parse(closeTime.getText().trim()));
                v.setCancellationWindowHours(Integer.parseInt(cancelHrs.getText().trim()));
                v.setPhotos(photos.getText());

                v.getSports().clear();
                sportBoxes.forEach((sp, tb) -> { if (tb.isSelected()) v.getSports().add(sp); });

                v.getAmenities().clear();
                amenityBoxes.forEach((aname, tb) -> {
                    if (tb.isSelected()) v.getAmenities().add(new Amenity(aname, true));
                });

                if (editing) AppContext.get().venues().updateVenue(v);
                else         AppContext.get().venues().listVenue(v);

                if (onDone != null) onDone.run();
                stage.close();
            } catch (Exception ex) { err.setText(ex.getMessage()); }
        });
        cancel.setOnAction(e -> stage.close());

        VBox root = new VBox(16,
                Theme.title(editing ? "Edit Venue" : "List a Venue"),
                Theme.subtitle("Fill in the details below. Use the pill chips to pick sports and amenities."),
                columns,
                Theme.h2("Sports offered"), sportsPane,
                Theme.h2("Amenities"), amenityPane);

        // ---- BLOCK SLOTS section (only when editing) ----
        if (editing && v.getVenueId() > 0) {
            root.getChildren().add(buildBlockSlotsSection(v));
        }

        root.getChildren().add(err);
        root.getChildren().add(new HBox(10, cancel, save));
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #0d1117;");

        ScrollPane sp = new ScrollPane(root);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: #0d1117; -fx-background: #0d1117;");
        Scene s = new Scene(sp, 760, 720);
        s.getStylesheets().add(VenueFormDialog.class.getResource("/styles.css").toExternalForm());
        stage.setScene(s);
        stage.showAndWait();
    }

    private static VBox buildBlockSlotsSection(Venue v) {
        DatePicker dp = new DatePicker(LocalDate.now().plusDays(1));
        FlowPane slots = new FlowPane(8, 8);
        slots.setPadding(new Insets(8));

        Runnable refresh = () -> {
            slots.getChildren().clear();
            if (dp.getValue() == null) return;
            List<TimeSlot> ts = AppContext.get().venues().getSlotsForDate(v, dp.getValue());
            for (TimeSlot s : ts) {
                Label tile = new Label(s.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")));
                tile.getStyleClass().add("slot-tile");
                tile.getStyleClass().add(switch (s.getStatus()) {
                    case OPEN    -> "slot-open";
                    case BOOKED  -> "slot-booked";
                    case BLOCKED -> "slot-blocked";
                });
                if (s.getStatus() != TimeSlot.SlotStatus.BOOKED) {
                    tile.setOnMouseClicked(e -> {
                        try {
                            AppContext.get().venues().toggleBlockSlot(s);
                        } catch (Exception ex) { UiUtil.error(ex.getMessage()); }
                        // refresh by re-running
                        slots.getChildren().clear();
                        // Simulated reuse:
                        // Re-emit the slot rebuild via runnable below.
                    });
                }
                slots.getChildren().add(tile);
            }
        };
        // Clicks need to refresh; wire via wrapper:
        Runnable[] holder = {refresh};
        // Replace tile click logic to call holder[0]
        Runnable rebuild = () -> {
            slots.getChildren().clear();
            if (dp.getValue() == null) return;
            List<TimeSlot> ts = AppContext.get().venues().getSlotsForDate(v, dp.getValue());
            for (TimeSlot s : ts) {
                Label tile = new Label(s.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")));
                tile.getStyleClass().add("slot-tile");
                tile.getStyleClass().add(switch (s.getStatus()) {
                    case OPEN    -> "slot-open";
                    case BOOKED  -> "slot-booked";
                    case BLOCKED -> "slot-blocked";
                });
                if (s.getStatus() != TimeSlot.SlotStatus.BOOKED) {
                    tile.setOnMouseClicked(e -> {
                        try {
                            AppContext.get().venues().toggleBlockSlot(s);
                            holder[0].run();
                        } catch (Exception ex) { UiUtil.error(ex.getMessage()); }
                    });
                }
                slots.getChildren().add(tile);
            }
        };
        holder[0] = rebuild;
        dp.valueProperty().addListener((o,a,b) -> rebuild.run());
        rebuild.run();

        Label hint = new Label("Click an OPEN tile to BLOCK it (e.g. for maintenance). Click a BLOCKED tile to re-open it.");
        hint.getStyleClass().add("muted");
        hint.setWrapText(true);

        VBox box = new VBox(8,
                Theme.h2("Block Time Slots"),
                hint,
                new HBox(8, new Label("Date:"), dp),
                slots);
        return box;
    }

    private static String safe(String s) { return s == null ? "" : s; }
}
