package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Host;
import com.playbnb.domain.Player;
import com.playbnb.domain.User;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** Admin: list/lock/unlock all users. */
public class AdminUsersView {

    public static Node build() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(28));

        Label title = Theme.title("All Users");
        Label sub   = Theme.subtitle("Lock or unlock accounts. Locked users cannot log in.");

        ListView<User> list = new ListView<>();
        list.setPrefHeight(520);
        list.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) { setText(null); setGraphic(null); return; }

                Label name = new Label(u.getName());
                name.setStyle("-fx-font-weight: bold;");
                Label email = new Label(u.getEmail());
                email.getStyleClass().add("muted");
                VBox who = new VBox(2, name, email);

                Label rolePill = new Label(u.getRole());
                rolePill.getStyleClass().addAll("pill",
                        switch (u.getRole()) {
                            case "PLAYER" -> "pill-blue";
                            case "HOST"   -> "pill-amber";
                            default        -> "pill-red";
                        });

                Label extra = new Label(
                        u instanceof Player p && p.getPreferredSector()!=null ? "📍 " + p.getPreferredSector()
                      : u instanceof Host h && h.getBusinessName()!=null     ? "🏟 " + h.getBusinessName()
                      : "");
                extra.getStyleClass().add("muted");

                HBox row = new HBox(14, who, rolePill, extra);
                row.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(who, Priority.ALWAYS);
                setText(null); setGraphic(row);
            }
        });

        Label statusLine = new Label();
        statusLine.getStyleClass().add("muted");

        Runnable refresh = () -> {
            List<User> all = AppContext.get().admin().allUsers();
            list.setItems(FXCollections.observableArrayList(all));
            statusLine.setText(all.size() + " users registered.");
        };
        refresh.run();

        Button lockBtn = new Button("Lock Selected");
        lockBtn.getStyleClass().add("danger-button");
        Button unlockBtn = new Button("Unlock Selected");
        unlockBtn.getStyleClass().add("success-button");

        lockBtn.setDisable(true); unlockBtn.setDisable(true);
        list.getSelectionModel().selectedItemProperty().addListener((o,a,sel) -> {
            boolean none = (sel == null);
            lockBtn.setDisable(none);
            unlockBtn.setDisable(none);
        });

        lockBtn.setOnAction(e -> {
            User u = list.getSelectionModel().getSelectedItem();
            if (u == null) return;
            lockBtn.setDisable(true);
            Task<Void> t = new Task<>() {
                @Override protected Void call() { AppContext.get().admin().setUserLocked(u, true); return null; }
            };
            t.setOnSucceeded(ev -> {
                lockBtn.setDisable(false);
                UiUtil.info(u.getName() + " is now locked.");
                refresh.run();
            });
            t.setOnFailed(ev -> { lockBtn.setDisable(false); UiUtil.error("Failed to lock user."); });
            new Thread(t, "admin-lock-thread").start();
        });
        unlockBtn.setOnAction(e -> {
            User u = list.getSelectionModel().getSelectedItem();
            if (u == null) return;
            unlockBtn.setDisable(true);
            Task<Void> t = new Task<>() {
                @Override protected Void call() { AppContext.get().admin().setUserLocked(u, false); return null; }
            };
            t.setOnSucceeded(ev -> {
                unlockBtn.setDisable(false);
                UiUtil.info(u.getName() + " is unlocked.");
                refresh.run();
            });
            t.setOnFailed(ev -> { unlockBtn.setDisable(false); UiUtil.error("Failed to unlock user."); });
            new Thread(t, "admin-unlock-thread").start();
        });

        HBox actions = new HBox(10, lockBtn, unlockBtn, Theme.hSpacer(), statusLine);
        actions.setAlignment(Pos.CENTER_LEFT);
        container.getChildren().addAll(title, sub, list, actions);
        VBox.setVgrow(list, Priority.ALWAYS);
        return container;
    }
}
