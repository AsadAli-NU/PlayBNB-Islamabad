package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Venue;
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

/** Admin: list/deactivate venues across the platform. */
public class AdminVenuesView {

    public static Node build() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(28));

        Label title = Theme.title("All Venues");
        Label sub   = Theme.subtitle("Activate or deactivate any venue listed on the platform.");

        ListView<Venue> list = new ListView<>();
        list.setPrefHeight(520);
        list.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Venue v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setGraphic(null); return; }

                Label name = new Label(v.getVenueName());
                name.setStyle("-fx-font-weight: bold;");
                Label addr = new Label(v.getSector() + " • PKR " + v.getPricePerHour() + "/hr • ★ "
                        + String.format("%.1f", v.getOverallRating()));
                addr.getStyleClass().add("muted");
                VBox who = new VBox(2, name, addr);

                Label statusPill = new Label(v.getStatus().name());
                statusPill.getStyleClass().addAll("pill",
                        v.getStatus()==Venue.Status.ACTIVE ? "pill-green" : "pill-gray");

                HBox row = new HBox(14, who, statusPill);
                row.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(who, Priority.ALWAYS);
                setText(null); setGraphic(row);
            }
        });

        Label statusLine = new Label();
        statusLine.getStyleClass().add("muted");

        Runnable refresh = () -> {
            statusLine.setText("Loading…");
            Task<List<Venue>> task = new Task<>() {
                @Override protected List<Venue> call() { return AppContext.get().admin().allVenues(); }
            };
            task.setOnSucceeded(ev -> {
                List<Venue> all = task.getValue();
                list.setItems(FXCollections.observableArrayList(all));
                statusLine.setText(all.size() + " venues platform-wide.");
            });
            new Thread(task, "admin-venues-thread").start();
        };
        refresh.run();

        Button toggleBtn = new Button("Toggle Active/Inactive");
        toggleBtn.getStyleClass().add("ghost-button");
        toggleBtn.setDisable(true);
        list.getSelectionModel().selectedItemProperty().addListener((o,a,sel) ->
                toggleBtn.setDisable(sel == null));

        toggleBtn.setOnAction(e -> {
            Venue v = list.getSelectionModel().getSelectedItem();
            if (v == null) return;
            toggleBtn.setDisable(true);
            Venue.Status next = v.getStatus()==Venue.Status.ACTIVE ? Venue.Status.INACTIVE : Venue.Status.ACTIVE;
            Task<Void> t = new Task<>() {
                @Override protected Void call() { AppContext.get().admin().setVenueStatus(v, next); return null; }
            };
            t.setOnSucceeded(ev -> { toggleBtn.setDisable(false); refresh.run(); });
            t.setOnFailed(ev -> { toggleBtn.setDisable(false); UiUtil.error("Failed to update venue status."); });
            new Thread(t, "admin-toggle-thread").start();
        });

        HBox actions = new HBox(10, toggleBtn, Theme.hSpacer(), statusLine);
        actions.setAlignment(Pos.CENTER_LEFT);
        container.getChildren().addAll(title, sub, list, actions);
        VBox.setVgrow(list, Priority.ALWAYS);
        return container;
    }
}
