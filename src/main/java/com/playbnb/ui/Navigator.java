package com.playbnb.ui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Tiny navigation helper – swaps the root of the primary stage's scene. */
public final class Navigator {
    private static Stage primaryStage;

    private Navigator() {}

    public static void init(Stage stage) { primaryStage = stage; }

    public static void go(Parent root, String title) {
        Scene s = primaryStage.getScene();
        if (s == null) {
            s = new Scene(root, 1100, 720);
            s.getStylesheets().add(Navigator.class.getResource("/styles.css").toExternalForm());
            primaryStage.setScene(s);
        } else {
            s.setRoot(root);
        }
        primaryStage.setTitle("PlayBnB Islamabad — " + title);
        primaryStage.show();
    }

    public static Stage stage() { return primaryStage; }
}
