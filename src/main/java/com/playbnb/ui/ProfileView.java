package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Host;
import com.playbnb.domain.Player;
import com.playbnb.domain.User;
import com.playbnb.service.Session;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** UC-11 Manage User Profile. */
public class ProfileView {

    public static Node build() {
        User u = Session.get().getCurrentUser();

        TextField name = new TextField(u.getName());
        TextField phone = new TextField(u.getPhone());
        TextField pic = new TextField(u.getProfilePicture() == null ? "" : u.getProfilePicture());
        TextField extra = new TextField(
                u instanceof Player p ? safe(p.getPreferredSector())
              : u instanceof Host h   ? safe(h.getBusinessName())
              : "");
        boolean isPlayer = u instanceof Player;
        boolean isHost   = u instanceof Host;

        Label err = new Label(); err.getStyleClass().add("error-text");
        Label ok  = new Label(); ok.getStyleClass().add("success-text");

        Button save = new Button("Save Profile");
        save.getStyleClass().add("primary-button");
        save.setOnAction(e -> {
            err.setText(""); ok.setText("");
            save.setDisable(true);
            String nameVal = name.getText(), phoneVal = phone.getText();
            String picVal = pic.getText(), extraVal = extra.getText();
            Task<Void> task = new Task<>() {
                @Override protected Void call() {
                    AppContext.get().profiles().update(u, nameVal, phoneVal, picVal,
                            isPlayer ? extraVal : null, isHost ? extraVal : null);
                    return null;
                }
            };
            task.setOnSucceeded(ev -> { save.setDisable(false); ok.setText("Profile updated."); });
            task.setOnFailed(ev -> { save.setDisable(false); err.setText(task.getException().getMessage()); });
            new Thread(task, "profile-save-thread").start();
        });

        PasswordField cur = new PasswordField(); cur.setPromptText("Current password");
        PasswordField np  = new PasswordField(); np.setPromptText("New password");
        Button changePw = new Button("Change Password");
        changePw.getStyleClass().add("danger-button");
        changePw.setOnAction(e -> {
            err.setText(""); ok.setText("");
            changePw.setDisable(true);
            String curPw = cur.getText(), newPw = np.getText();
            Task<Void> task = new Task<>() {
                @Override protected Void call() {
                    AppContext.get().profiles().changePassword(u, curPw, newPw);
                    return null;
                }
            };
            task.setOnSucceeded(ev -> {
                changePw.setDisable(false);
                UiUtil.info("Password changed. Please log in again.");
                LoginView.show();
            });
            task.setOnFailed(ev -> { changePw.setDisable(false); err.setText(task.getException().getMessage()); });
            new Thread(task, "pw-change-thread").start();
        });

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(8);
        int r = 0;
        g.add(new Label("Name"),  0, r); g.add(name, 1, r++);
        g.add(new Label("Email"), 0, r); g.add(roLabel(u.getEmail()), 1, r++);
        g.add(new Label("Phone"), 0, r); g.add(phone, 1, r++);
        g.add(new Label("Profile picture path"), 0, r); g.add(pic, 1, r++);
        if (isPlayer || isHost) {
            g.add(new Label(isPlayer ? "Preferred Sector" : "Business Name"), 0, r);
            g.add(extra, 1, r++);
        }

        VBox profileCard = new VBox(12, Theme.h2("My Profile"), g, save, ok, err);
        profileCard.getStyleClass().add("card");

        VBox pwCard = new VBox(10, Theme.h2("Change Password"), cur, np, changePw);
        pwCard.getStyleClass().add("card");

        VBox container = new VBox(18, Theme.title("My Profile"), Theme.subtitle("Update your details or password."), profileCard, pwCard);
        container.setPadding(new Insets(28));
        return container;
    }

    private static Node roLabel(String s) {
        Label l = new Label(s);
        l.getStyleClass().add("muted");
        l.setPadding(new Insets(6, 0, 6, 4));
        return l;
    }

    private static String safe(String s) { return s == null ? "" : s; }
}
