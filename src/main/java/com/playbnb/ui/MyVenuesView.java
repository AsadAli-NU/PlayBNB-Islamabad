package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Sport;
import com.playbnb.domain.Venue;
import com.playbnb.service.Session;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

/** UC-07/UC-08 Host venue management. */
public class MyVenuesView {

    public static Node build() {
        VBox container = new VBox(18);
        container.setPadding(new Insets(28));

        Label title = Theme.title("My Venues");
        Label sub   = Theme.subtitle("Manage the venues you list on PlayBnB.");

        HBox statsRow = new HBox(14);
        FlowPane grid = new FlowPane(16, 16);
        grid.setPadding(new Insets(14));
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("card-flat");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Runnable[] refreshHolder = new Runnable[1];
        Runnable refresh = () -> {
            int hostId = Session.get().getCurrentUser().getUserId();
            grid.getChildren().setAll(addCard(refreshHolder[0]));
            Task<List<Venue>> task = new Task<>() {
                @Override protected List<Venue> call() {
                    return AppContext.get().venues().listByHost(hostId);
                }
            };
            task.setOnSucceeded(ev -> {
                List<Venue> mine = task.getValue();
                long active = mine.stream().filter(v -> v.getStatus() == Venue.Status.ACTIVE).count();
                BigDecimal avg = mine.isEmpty() ? BigDecimal.ZERO :
                        BigDecimal.valueOf(mine.stream().mapToDouble(Venue::getOverallRating).average().orElse(0));
                statsRow.getChildren().setAll(
                        Theme.statCard("My Venues",    String.valueOf(mine.size()), "blue"),
                        Theme.statCard("Active",       String.valueOf(active),      "green"),
                        Theme.statCard("Avg Rating ★", String.format("%.1f", avg.doubleValue()), "amber"));
                grid.getChildren().clear();
                grid.getChildren().add(addCard(refreshHolder[0]));
                if (mine.isEmpty()) {
                    grid.getChildren().add(emptyHint());
                } else {
                    for (Venue v : mine) grid.getChildren().add(card(v, refreshHolder[0]));
                }
            });
            task.setOnFailed(ev -> {});
            new Thread(task, "venues-thread").start();
        };
        refreshHolder[0] = refresh;
        refresh.run();

        container.getChildren().addAll(title, sub, statsRow, scroll);
        return container;
    }

    private static Node addCard(Runnable refresh) {
        Label icon = new Label("＋"); icon.setStyle("-fx-font-size: 36px; -fx-text-fill: #58c96a;");
        Label l = new Label("List a New Venue");
        l.setStyle("-fx-text-fill: #58c96a; -fx-font-weight: bold;");
        Label s = new Label("Click to open the venue form");
        s.getStyleClass().add("muted");
        VBox box = new VBox(6, icon, l, s);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40, 18, 40, 18));
        box.setStyle("-fx-background-color: transparent; -fx-border-color: #30363d; "
                + "-fx-border-style: dashed; -fx-border-radius: 12; -fx-cursor: hand;");
        box.setPrefWidth(280);
        box.setOnMouseClicked(e -> VenueFormDialog.open(null, refresh));
        return box;
    }

    private static Node card(Venue v, Runnable refresh) {
        Sport primary = v.getSports().isEmpty() ? null : v.getSports().iterator().next();
        Node banner = Theme.banner(primary);

        Label statusPill = new Label(v.getStatus().name());
        statusPill.getStyleClass().addAll("pill",
                v.getStatus() == Venue.Status.ACTIVE ? "pill-green" : "pill-gray");
        StackPane stack = new StackPane(banner, statusPill);
        StackPane.setAlignment(statusPill, Pos.TOP_RIGHT);
        StackPane.setMargin(statusPill, new Insets(8));

        Label name = new Label(v.getVenueName());
        name.getStyleClass().add("venue-name");
        Label sub = new Label("📍 " + v.getSector() + "  •  PKR " + v.getPricePerHour() + "/hr");
        sub.getStyleClass().add("muted");
        Label rating = new Label("★ " + String.format("%.1f", v.getOverallRating()));
        rating.getStyleClass().addAll("pill","pill-amber");

        Button edit = new Button("Edit");
        edit.getStyleClass().add("ghost-button");
        edit.setOnAction(e -> VenueFormDialog.open(v, refresh));

        Button toggle = new Button(v.getStatus() == Venue.Status.ACTIVE ? "Deactivate" : "Activate");
        toggle.getStyleClass().add(v.getStatus() == Venue.Status.ACTIVE ? "danger-button" : "success-button");
        toggle.setOnAction(e -> {
            Venue.Status next = v.getStatus()==Venue.Status.ACTIVE ? Venue.Status.INACTIVE : Venue.Status.ACTIVE;
            AppContext.get().venues().setStatus(v, next);
            refresh.run();
        });

        HBox actions = new HBox(8, edit, toggle);
        VBox body = new VBox(8, name, sub, rating, actions);
        body.setPadding(new Insets(14));

        VBox card = new VBox(stack, body);
        card.getStyleClass().add("venue-card");
        card.setPrefWidth(280);
        return card;
    }

    private static Node emptyHint() {
        Label icon = new Label("🏟"); icon.setStyle("-fx-font-size: 48px;");
        Label t = new Label("No venues listed yet"); t.getStyleClass().add("title");
        Label s = new Label("Add your first ground using the green dashed card to start receiving bookings.");
        s.getStyleClass().add("subtitle");
        s.setWrapText(true);
        VBox box = new VBox(8, icon, t, s);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40, 20, 40, 20));
        box.setMaxWidth(520);
        return box;
    }
}
