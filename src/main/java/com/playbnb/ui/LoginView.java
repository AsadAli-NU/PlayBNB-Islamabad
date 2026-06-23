package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Admin;
import com.playbnb.domain.Host;
import com.playbnb.domain.Player;
import com.playbnb.domain.User;
import com.playbnb.service.AuthService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** UC-02 Login. */
public class LoginView {

    public static void show() {
        // Branding side
        Label logoPlay = new Label("Play");
        logoPlay.setStyle("-fx-text-fill: #58c96a; -fx-font-size: 36px; -fx-font-weight: bold;");
        Label logoBnB = new Label("BnB");
        logoBnB.setStyle("-fx-text-fill: #e6edf3; -fx-font-size: 36px; -fx-font-weight: bold;");
        HBox logo = new HBox(logoPlay, logoBnB);

        Label tagline = new Label("Book your court. Own the game.");
        tagline.getStyleClass().add("subtitle");

        Label rotator = new Label("⚽");
        rotator.setStyle("-fx-font-size: 64px;");
        // Tiny icon rotation: not animated to avoid timeline boilerplate; placeholder.

        VBox brand = new VBox(8, logo, tagline, rotator);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(28, 30, 28, 28));
        brand.setPrefWidth(280);
        brand.setStyle("-fx-background-color: #161b22; -fx-background-radius: 10 0 0 10;");

        // Form side
        Label title = Theme.h2("Welcome back");
        Label sub   = Theme.subtitle("Sign in to your PlayBnB account");

        TextField emailFld = new TextField();
        emailFld.setPromptText("Email");
        PasswordField pwFld = new PasswordField();
        pwFld.setPromptText("Password");

        Label err = new Label();
        err.getStyleClass().add("error-text");

        Button loginBtn = new Button("Login");
        loginBtn.getStyleClass().add("primary-button");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Hyperlink registerLink = new Hyperlink("Don't have an account? Register");

        loginBtn.setOnAction(e -> {
            err.setText("");
            loginBtn.setDisable(true);
            loginBtn.setText("Logging in…");
            String email = emailFld.getText().trim();
            String pw    = pwFld.getText();
            Task<User> task = new Task<>() {
                @Override protected User call() { return AppContext.get().auth().login(email, pw); }
            };
            task.setOnSucceeded(ev -> {
                loginBtn.setDisable(false); loginBtn.setText("Login");
                routeToDashboard(task.getValue());
            });
            task.setOnFailed(ev -> {
                loginBtn.setDisable(false); loginBtn.setText("Login");
                Throwable ex = task.getException();
                if (ex instanceof AuthService.AuthException) err.setText(ex.getMessage());
                else err.setText("Unexpected error: " + ex.getMessage());
            });
            new Thread(task, "login-thread").start();
        });
        registerLink.setOnAction(e -> RegisterView.show());
        emailFld.setOnAction(e -> loginBtn.fire());
        pwFld.setOnAction(e -> loginBtn.fire());

        VBox form = new VBox(12,
                title, sub,
                gap(),
                new Label("Email"), emailFld,
                new Label("Password"), pwFld,
                err, loginBtn, registerLink);
        form.setPadding(new Insets(28, 30, 28, 30));
        form.setPrefWidth(360);
        form.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 0 10 10 0;");

        HBox card = new HBox(brand, form);
        card.getStyleClass().add("card-flat");
        card.setMaxWidth(700);

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(40));
        Navigator.go(root, "Login");
    }

    private static javafx.scene.Node gap() {
        javafx.scene.layout.Region r = new javafx.scene.layout.Region();
        r.setMinHeight(8);
        return r;
    }

    static void routeToDashboard(User u) {
        if (u instanceof Player) PlayerDashboard.show();
        else if (u instanceof Host) HostDashboard.show();
        else if (u instanceof Admin) AdminDashboard.show();
        else UiUtil.error("Unknown user role.");
    }
}
