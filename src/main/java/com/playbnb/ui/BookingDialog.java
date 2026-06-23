package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Booking;
import com.playbnb.domain.TimeSlot;
import com.playbnb.domain.Venue;
import com.playbnb.service.BookingService;
import com.playbnb.service.Session;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** UC-05 Book a Venue confirmation dialog. */
public class BookingDialog {

    public static void open(Venue venue, TimeSlot slot, Runnable onConfirmed) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Confirm Booking");

        Spinner<Integer> duration = new Spinner<>(1, 6, 1);
        duration.setEditable(true);

        Label totalLbl = new Label();
        totalLbl.setStyle("-fx-text-fill: #58c96a; -fx-font-size: 18px; -fx-font-weight: bold;");
        Runnable recalc = () -> totalLbl.setText("Total: PKR " + venue.computeCost(duration.getValue()));
        duration.valueProperty().addListener((o,a,b) -> recalc.run());
        recalc.run();

        Label endTimeLbl = new Label(slot.getStartTime().plusHours(1).toString());
        duration.valueProperty().addListener((o, a, b) ->
                endTimeLbl.setText(slot.getStartTime().plusHours(b).toString()));

        Label err = new Label(); err.getStyleClass().add("error-text");

        Button confirm = new Button("Confirm Booking");
        confirm.getStyleClass().add("primary-button");
        confirm.setMaxWidth(Double.MAX_VALUE);
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("ghost-button");

        confirm.setOnAction(e -> {
            confirm.setDisable(true);
            confirm.setText("Processing…");
            err.setText("");
            int playerId = Session.get().getCurrentUser().getUserId();
            int dur = duration.getValue();
            Task<Booking> task = new Task<>() {
                @Override protected Booking call() {
                    return AppContext.get().bookings().book(playerId, venue, slot, dur);
                }
            };
            task.setOnSucceeded(ev -> {
                confirm.setDisable(false); confirm.setText("Confirm Booking");
                Booking b = task.getValue();
                UiUtil.info("Booking confirmed!\nBooking ID: #" + b.getBookingId() +
                        "\nPayment: Pay at Venue.");
                if (onConfirmed != null) onConfirmed.run();
                stage.close();
            });
            task.setOnFailed(ev -> {
                confirm.setDisable(false); confirm.setText("Confirm Booking");
                Throwable ex = task.getException();
                if (ex instanceof BookingService.BookingException) err.setText(ex.getMessage());
                else err.setText("Error: " + ex.getMessage());
            });
            new Thread(task, "booking-thread").start();
        });
        cancel.setOnAction(e -> stage.close());

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(10);
        g.add(new Label("Venue"),    0, 0); g.add(boldLabel(venue.getVenueName()),                         1, 0);
        g.add(new Label("Date"),     0, 1); g.add(new Label(slot.getSlotDate().toString()),                1, 1);
        g.add(new Label("Start"),    0, 2); g.add(new Label(slot.getStartTime().toString()),               1, 2);
        g.add(new Label("End"),      0, 3); g.add(endTimeLbl,                                              1, 3);
        g.add(new Label("Duration"), 0, 4); g.add(duration,                                               1, 4);
        g.add(new Label("Price"),    0, 5); g.add(new Label("PKR " + venue.getPricePerHour() + " / hr"), 1, 5);

        HBox btns = new HBox(10, cancel, confirm);
        HBox.setHgrow(confirm, Priority.ALWAYS);

        VBox box = new VBox(18, Theme.h2("Confirm your booking"), g, totalLbl, err, btns);
        box.setPadding(new Insets(24));
        box.getStyleClass().add("card");

        javafx.scene.layout.StackPane sceneRoot = new javafx.scene.layout.StackPane(box);
        sceneRoot.setStyle("-fx-background-color: #0d1117;");
        sceneRoot.setPadding(new Insets(16));

        Scene s = new Scene(sceneRoot, 460, 420);
        s.getStylesheets().add(BookingDialog.class.getResource("/styles.css").toExternalForm());
        stage.setScene(s);
        stage.showAndWait();
    }

    private static Label boldLabel(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-weight: bold;");
        return l;
    }
}
