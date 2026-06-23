package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Booking;
import com.playbnb.service.ReviewService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** UC-10 Write a Review with star picker. */
public class WriteReviewDialog {

    public static void open(Booking booking, Runnable onDone) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Write Review — " + booking.getVenueName());

        int[] rating = {5};
        ToggleButton[] stars = new ToggleButton[5];
        HBox starRow = new HBox(6);
        for (int i = 0; i < 5; i++) {
            final int idx = i + 1;
            ToggleButton star = new ToggleButton("★");
            star.setStyle("-fx-font-size: 28px; -fx-background-color: transparent; "
                    + "-fx-text-fill: #f0c048; -fx-cursor: hand;");
            stars[i] = star;
            star.setOnAction(e -> { rating[0] = idx; paintStars(stars, idx); });
            starRow.getChildren().add(star);
        }
        paintStars(stars, 5);

        TextArea comment = new TextArea();
        comment.setPromptText("Share your experience (optional)");
        comment.setPrefRowCount(4);

        Label err = new Label(); err.getStyleClass().add("error-text");

        Button submit = new Button("Submit Review");
        submit.getStyleClass().add("primary-button");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("ghost-button");

        submit.setOnAction(e -> {
            submit.setDisable(true);
            submit.setText("Submitting…");
            err.setText("");
            int finalRating = rating[0];
            String finalComment = comment.getText();
            Task<Void> task = new Task<>() {
                @Override protected Void call() {
                    AppContext.get().reviews().submit(booking, finalRating, finalComment);
                    return null;
                }
            };
            task.setOnSucceeded(ev -> {
                submit.setDisable(false); submit.setText("Submit Review");
                UiUtil.info("Thanks for your review!");
                if (onDone != null) onDone.run();
                stage.close();
            });
            task.setOnFailed(ev -> {
                submit.setDisable(false); submit.setText("Submit Review");
                Throwable ex = task.getException();
                if (ex instanceof ReviewService.ReviewException) err.setText(ex.getMessage());
                else err.setText("Error: " + ex.getMessage());
            });
            new Thread(task, "review-thread").start();
        });
        cancel.setOnAction(e -> stage.close());

        HBox btns = new HBox(10, cancel, submit);
        HBox.setHgrow(submit, Priority.ALWAYS);
        submit.setMaxWidth(Double.MAX_VALUE);

        VBox box = new VBox(14,
                Theme.h2("Rate your experience"),
                Theme.subtitle("Booking #" + booking.getBookingId() + " at " + booking.getVenueName()),
                starRow,
                new Label("Comment"), comment,
                err, btns);
        box.setPadding(new Insets(24));
        box.getStyleClass().add("card");

        javafx.scene.layout.StackPane sceneRoot = new javafx.scene.layout.StackPane(box);
        sceneRoot.setStyle("-fx-background-color: #0d1117;");
        sceneRoot.setPadding(new Insets(16));

        Scene s = new Scene(sceneRoot, 500, 480);
        s.getStylesheets().add(WriteReviewDialog.class.getResource("/styles.css").toExternalForm());
        stage.setScene(s);
        stage.showAndWait();
    }

    private static void paintStars(ToggleButton[] stars, int n) {
        for (int i = 0; i < stars.length; i++) {
            stars[i].setText(i < n ? "★" : "☆");
        }
    }
}
