package com.playbnb;

import com.playbnb.app.AppContext;
import com.playbnb.db.Database;
import com.playbnb.ui.LoginView;
import com.playbnb.ui.Navigator;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.sql.Connection;

/** JavaFX entry point. */
public class Main extends Application {

    @Override
    public void start(Stage primary) {
        Navigator.init(primary);

        // Eager DB connectivity check (fail-fast with friendly message).
        try (Connection c = Database.get().open()) {
            c.isValid(2);
        } catch (Exception e) {
        	Alert a = new Alert(Alert.AlertType.ERROR,
        		       "Could not connect to MS SQL Server.\n\nPlease make sure:\n" +
        		       "  • MS SQL Server is running\n" +
        		       "  • You created the 'PlayBnB' database in SSMS\n" +
        		       "  • Credentials in src/main/resources/db.properties are correct\n\n" +
        		       "Error: " + e.getMessage());
            a.setHeaderText("Database connection failed");
            a.showAndWait();
            return;
        }

        // Touch AppContext so all services initialize.
        AppContext.get();
        LoginView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
