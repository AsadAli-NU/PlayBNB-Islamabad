package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.User;
import com.playbnb.service.AuthService;
import com.playbnb.service.UserFactory;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** UC-01 Register Account with role-card + password strength. */
public class RegisterView {

    public static void show() {
        Label title = Theme.title("Create your account");
        Label sub   = Theme.subtitle("Pick your role to get started");

        // --- Role selection cards ---
        VBox playerCard = roleCard("🏃‍♂️", "Player", "Find and book sports venues across Islamabad.");
        VBox hostCard   = roleCard("🏟",   "Host",   "List venues and manage incoming bookings.");
        playerCard.getStyleClass().add("selected");

        boolean[] isPlayer = {true};
        playerCard.setOnMouseClicked(e -> { isPlayer[0] = true;  selectRole(playerCard, hostCard); });
        hostCard.setOnMouseClicked(e   -> { isPlayer[0] = false; selectRole(hostCard,   playerCard); });
        HBox roleRow = new HBox(14, playerCard, hostCard);

        TextField name = new TextField();
        TextField email = new TextField();
        TextField phone = new TextField();
        TextField extra = new TextField();
        Label extraLabel = new Label("Preferred Sector (e.g. F-7)");
        // hostCard click should change extraLabel — wire it
        playerCard.setOnMouseClicked(e -> {
            isPlayer[0] = true;
            selectRole(playerCard, hostCard);
            extraLabel.setText("Preferred Sector (e.g. F-7)");
        });
        hostCard.setOnMouseClicked(e -> {
            isPlayer[0] = false;
            selectRole(hostCard, playerCard);
            extraLabel.setText("Business Name");
        });

        PasswordField pw = new PasswordField(); pw.setPromptText("New password");
        PasswordField pwc = new PasswordField(); pwc.setPromptText("Confirm password");

        // Password strength bar
        Region s1 = strengthSeg(); Region s2 = strengthSeg();
        Region s3 = strengthSeg(); Region s4 = strengthSeg();
        HBox bar = new HBox(4, s1, s2, s3, s4);
        s1.setMaxWidth(Double.MAX_VALUE); s2.setMaxWidth(Double.MAX_VALUE);
        s3.setMaxWidth(Double.MAX_VALUE); s4.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(s1, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(s2, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(s3, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(s4, javafx.scene.layout.Priority.ALWAYS);
        Label strengthLbl = new Label("");
        strengthLbl.getStyleClass().add("muted");
        pw.textProperty().addListener((o,a,b) -> {
            int score = scorePassword(b);
            paintBar(score, s1, s2, s3, s4);
            strengthLbl.setText(scoreLabel(score));
        });

        Label err = new Label(); err.getStyleClass().add("error-text");
        Button reg = new Button("Create Account");
        reg.getStyleClass().add("primary-button");
        reg.setMaxWidth(Double.MAX_VALUE);
        Hyperlink loginLink = new Hyperlink("Already have an account? Login");

        reg.setOnAction(e -> {
            err.setText("");
            if (!pw.getText().equals(pwc.getText())) { err.setText("Passwords do not match"); return; }
            reg.setDisable(true);
            reg.setText("Creating account…");
            User u = isPlayer[0]
                    ? UserFactory.createPlayer(name.getText().trim(), email.getText().trim(),
                            phone.getText().trim(), null, extra.getText().trim())
                    : UserFactory.createHost(name.getText().trim(), email.getText().trim(),
                            phone.getText().trim(), null, extra.getText().trim());
            String plainPw = pw.getText();
            Task<User> task = new Task<>() {
                @Override protected User call() { return AppContext.get().auth().register(u, plainPw); }
            };
            task.setOnSucceeded(ev -> {
                reg.setDisable(false); reg.setText("Create Account");
                LoginView.routeToDashboard(task.getValue());
            });
            task.setOnFailed(ev -> {
                reg.setDisable(false); reg.setText("Create Account");
                Throwable ex = task.getException();
                if (ex instanceof AuthService.AuthException) err.setText(ex.getMessage());
                else err.setText("Unexpected: " + ex.getMessage());
            });
            new Thread(task, "register-thread").start();
        });
        loginLink.setOnAction(e -> LoginView.show());

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(8);
        int r = 0;
        g.add(new Label("Full Name"),  0, r); g.add(name, 1, r++);
        g.add(new Label("Email"),      0, r); g.add(email, 1, r++);
        g.add(new Label("Phone (03xxxxxxxxx)"), 0, r); g.add(phone, 1, r++);
        g.add(extraLabel,              0, r); g.add(extra, 1, r++);
        g.add(new Label("Password"),   0, r); g.add(pw, 1, r++);
        g.add(new Label("Confirm Password"), 0, r); g.add(pwc, 1, r++);

        VBox card = new VBox(14, title, sub, roleRow, g, bar, strengthLbl, err, reg, loginLink);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(28));
        card.setMaxWidth(640);
        StackPane root = new StackPane(card);
        root.setPadding(new Insets(28));
        Navigator.go(root, "Register");
    }

    private static VBox roleCard(String emoji, String role, String desc) {
        Label e = new Label(emoji);
        e.setStyle("-fx-font-size: 32px;");
        Label r = new Label(role);
        r.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label d = new Label(desc); d.setWrapText(true); d.getStyleClass().add("muted");
        VBox box = new VBox(6, e, r, d);
        box.setAlignment(Pos.TOP_LEFT);
        box.getStyleClass().add("role-card");
        return box;
    }

    private static void selectRole(VBox selected, VBox other) {
        if (!selected.getStyleClass().contains("selected")) selected.getStyleClass().add("selected");
        other.getStyleClass().remove("selected");
    }

    private static Region strengthSeg() {
        Region r = new Region();
        r.getStyleClass().addAll("pwbar", "pwbar-seg-off");
        return r;
    }

    private static int scorePassword(String pw) {
        if (pw == null || pw.isEmpty()) return 0;
        int score = 0;
        if (pw.length() >= 6) score++;
        if (pw.length() >= 10) score++;
        if (pw.matches(".*[A-Z].*") && pw.matches(".*[a-z].*")) score++;
        if (pw.matches(".*\\d.*") && pw.matches(".*[^A-Za-z0-9].*")) score++;
        return Math.min(score, 4);
    }

    private static void paintBar(int score, Region... segs) {
        for (int i = 0; i < segs.length; i++) {
            segs[i].getStyleClass().removeAll("pwbar-seg-off","pwbar-seg-mid","pwbar-seg-on");
            if (i < score) {
                segs[i].getStyleClass().add(score >= 3 ? "pwbar-seg-on" : "pwbar-seg-mid");
            } else {
                segs[i].getStyleClass().add("pwbar-seg-off");
            }
        }
    }

    private static String scoreLabel(int s) {
        return switch (s) {
            case 0 -> "";
            case 1 -> "Weak — at least 6 characters required";
            case 2 -> "Fair — try mixing case and longer length";
            case 3 -> "Good";
            default -> "Strong 💪";
        };
    }
}
