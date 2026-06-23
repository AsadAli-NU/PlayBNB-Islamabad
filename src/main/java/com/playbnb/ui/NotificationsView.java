package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Notification;
import com.playbnb.service.Session;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/** Notification inbox (gap #2). */
public class NotificationsView {

    public static Node build(Runnable onChanged) {
        VBox container = new VBox(14);
        container.setPadding(new Insets(28));

        Label title = Theme.title("Notifications");
        Button markAll = new Button("Mark all as read");
        markAll.getStyleClass().add("ghost-button");

        HBox header = new HBox(12, title, Theme.hSpacer(), markAll);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox list = new VBox(8);
        ScrollPane sp = new ScrollPane(list);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("card-flat");
        VBox.setVgrow(sp, Priority.ALWAYS);

        Runnable refresh = () -> {
            list.getChildren().clear();
            int uid = Session.get().getCurrentUser().getUserId();
            Label loading = new Label("Loading…"); loading.getStyleClass().add("muted");
            list.getChildren().add(loading);
            Task<List<Notification>> task = new Task<>() {
                @Override protected List<Notification> call() {
                    return AppContext.get().notify_().inbox(uid);
                }
            };
            task.setOnSucceeded(ev -> {
                list.getChildren().clear();
                List<Notification> notes = task.getValue();
                if (notes.isEmpty()) {
                    list.getChildren().add(emptyState());
                    return;
                }
                for (Notification n : notes) list.getChildren().add(row(n, () -> {
                    Task<Void> markTask = new Task<>() {
                        @Override protected Void call() {
                            AppContext.get().notify_().markRead(n.getNotificationId());
                            return null;
                        }
                    };
                    markTask.setOnSucceeded(e2 -> { if (onChanged != null) onChanged.run(); });
                    new Thread(markTask, "mark-read-thread").start();
                }));
            });
            task.setOnFailed(ev -> {
                list.getChildren().clear();
                list.getChildren().add(Theme.muted("Failed to load notifications."));
            });
            new Thread(task, "notifications-thread").start();
        };

        markAll.setOnAction(e -> {
            int uid = Session.get().getCurrentUser().getUserId();
            Task<Void> t = new Task<>() {
                @Override protected Void call() {
                    AppContext.get().notify_().markAllRead(uid); return null;
                }
            };
            t.setOnSucceeded(ev -> { refresh.run(); if (onChanged != null) onChanged.run(); });
            new Thread(t, "mark-all-thread").start();
        });

        refresh.run();
        container.getChildren().addAll(header, sp);
        return container;
    }

    private static HBox row(Notification n, Runnable onMarkRead) {
        Region dot = new Region();
        dot.setMinSize(10,10); dot.setPrefSize(10,10); dot.setMaxSize(10,10);
        dot.setStyle("-fx-background-radius: 50%; -fx-background-color: "
                + (n.isRead() ? "#30363d" : "#58c96a") + ";");

        Label msg = new Label(n.getMessage());
        msg.setWrapText(true);
        msg.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(msg, Priority.ALWAYS);
        if (n.isRead()) msg.getStyleClass().add("muted");

        Label when = new Label(
                n.getSentAt() == null ? "" :
                n.getSentAt().format(DateTimeFormatter.ofPattern("MMM d, HH:mm")));
        when.getStyleClass().add("muted");

        Button mark = new Button("Mark read");
        mark.getStyleClass().add("link-button");
        mark.setVisible(!n.isRead());
        mark.setManaged(!n.isRead());
        mark.setOnAction(e -> onMarkRead.run());

        HBox row = new HBox(12, dot, msg, when, mark);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("card");
        row.setPadding(new Insets(12, 16, 12, 16));
        return row;
    }

    private static Node emptyState() {
        Label icon = new Label("🔔");
        Label t = new Label("All caught up!");
        Label s = new Label("New booking, cancellation, and review events will appear here.");
        t.getStyleClass().add("title");
        s.getStyleClass().add("subtitle");
        VBox box = new VBox(8, icon, t, s);
        box.setAlignment(Pos.CENTER);
        icon.setStyle("-fx-font-size: 48px;");
        StackPane wrapper = new StackPane(box);
        wrapper.setPadding(new Insets(60));
        return wrapper;
    }
}
