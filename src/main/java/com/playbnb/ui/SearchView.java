package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.Sport;
import com.playbnb.domain.Venue;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** UC-03 Search for Venues — pill-chip sport filters, dark venue cards. */
public class SearchView {

    public static Node build() {
        VBox container = new VBox(18);
        container.setPadding(new Insets(28));

        Label title = Theme.title("Find a Venue");
        Label sub   = Theme.subtitle("Filter by sport, sector, price and rating across Islamabad.");

        // ---- Sport pill chips ----
        Map<Sport, ToggleButton> chips = new LinkedHashMap<>();
        ToggleButton anyChip = Theme.chip("All Sports");
        anyChip.setSelected(true);
        anyChip.getStyleClass().add("selected");
        FlowPane chipsBox = new FlowPane(8, 8);
        chipsBox.getChildren().add(anyChip);
        for (Sport s : Sport.values()) {
            ToggleButton chip = Theme.chip(Theme.sportEmoji(s) + "  " + s.getSportName());
            chips.put(s, chip);
            chipsBox.getChildren().add(chip);
        }

        // ---- Sector + price filters ----
        ComboBox<String> sector = new ComboBox<>(FXCollections.observableArrayList(
                null, "F-6","F-7","F-8","F-10","F-11","E-11","G-9","G-10","G-13","I-8","I-10","Bahria Town","DHA"));
        sector.setPromptText("Any sector");

        TextField minPrice = new TextField(); minPrice.setPromptText("Min PKR/hr");
        TextField maxPrice = new TextField(); maxPrice.setPromptText("Max PKR/hr");
        minPrice.setMaxWidth(120);
        maxPrice.setMaxWidth(120);

        ComboBox<String> minRating = new ComboBox<>(FXCollections.observableArrayList(
                "Any rating", "3+ ★★★", "4+ ★★★★", "4.5+ ★★★★½"));
        minRating.setValue("Any rating");
        minRating.setMaxWidth(140);

        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("primary-button");

        HBox filters = new HBox(10,
                new VBox(4, Theme.muted("Sector"), sector),
                new VBox(4, Theme.muted("Min"), minPrice),
                new VBox(4, Theme.muted("Max"), maxPrice),
                new VBox(4, Theme.muted("Rating"), minRating),
                Theme.hSpacer(),
                bottomAligned(searchBtn));
        filters.setAlignment(Pos.BOTTOM_LEFT);

        // ---- Results grid ----
        FlowPane results = new FlowPane(16, 16);
        Label statusLbl = new Label();
        statusLbl.getStyleClass().add("muted");

        ScrollPane scroll = new ScrollPane(results);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("card-flat");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        results.setPadding(new Insets(14));

        Runnable doSearch = () -> {
            results.getChildren().clear();
            statusLbl.setText("Searching…");
            searchBtn.setDisable(true);
            // Determine selected sport
            Sport selected = null;
            if (!anyChip.isSelected()) {
                for (var e : chips.entrySet()) if (e.getValue().isSelected()) { selected = e.getKey(); break; }
            }
            final Sport finalSport = selected;
            final BigDecimal min = parseDecimal(minPrice.getText());
            final BigDecimal max = parseDecimal(maxPrice.getText());
            final String sectorVal = sector.getValue();
            final double ratingThreshold = switch (minRating.getValue()) {
                case "3+ ★★★"    -> 3.0;
                case "4+ ★★★★"   -> 4.0;
                case "4.5+ ★★★★½" -> 4.5;
                default           -> 0.0;
            };
            Task<List<Venue>> task = new Task<>() {
                @Override protected List<Venue> call() {
                    List<Venue> v = AppContext.get().venues().search(finalSport, sectorVal, min, max);
                    v.removeIf(venue -> venue.getStatus() != Venue.Status.ACTIVE);
                    if (ratingThreshold > 0) v.removeIf(venue -> venue.getOverallRating() < ratingThreshold);
                    return v;
                }
            };
            task.setOnSucceeded(ev -> {
                searchBtn.setDisable(false);
                List<Venue> venues = task.getValue();
                if (venues.isEmpty()) {
                    statusLbl.setText("");
                    results.getChildren().add(emptyState());
                } else {
                    statusLbl.setText(venues.size() + " venue(s) found.");
                    for (Venue v : venues) results.getChildren().add(card(v));
                }
            });
            task.setOnFailed(ev -> {
                searchBtn.setDisable(false);
                statusLbl.setText("Search failed. Check your connection.");
            });
            new Thread(task, "search-thread").start();
        };

        // Make chips behave like a single-select group with "All"
        anyChip.setOnAction(e -> {
            if (anyChip.isSelected()) {
                chips.values().forEach(b -> b.setSelected(false));
            } else { anyChip.setSelected(true); }
            doSearch.run();
        });
        for (var entry : chips.entrySet()) {
            ToggleButton tb = entry.getValue();
            tb.setOnAction(e -> {
                if (tb.isSelected()) {
                    anyChip.setSelected(false);
                    chips.values().forEach(b -> { if (b != tb) b.setSelected(false); });
                } else if (chips.values().stream().noneMatch(ToggleButton::isSelected)) {
                    anyChip.setSelected(true);
                }
                doSearch.run();
            });
        }
        minRating.setOnAction(e -> doSearch.run());
        sector.setOnAction(e -> doSearch.run());
        searchBtn.setOnAction(e -> doSearch.run());

        doSearch.run();

        container.getChildren().addAll(title, sub, chipsBox, filters, statusLbl, scroll);
        return container;
    }

    private static Node bottomAligned(Node n) {
        VBox b = new VBox(n); b.setAlignment(Pos.BOTTOM_LEFT); return b;
    }

    private static BigDecimal parseDecimal(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    private static Node card(Venue v) {
        Sport primary = v.getSports().isEmpty() ? null : v.getSports().iterator().next();

        Node banner = Theme.banner(primary);

        // Star rating + status badges overlay
        Label ratingPill = new Label("★ " + String.format("%.1f", v.getOverallRating()));
        ratingPill.getStyleClass().addAll("pill","pill-amber");

        StackPane bannerStack = new StackPane(banner, ratingPill);
        StackPane.setAlignment(ratingPill, Pos.TOP_LEFT);
        StackPane.setMargin(ratingPill, new Insets(8));

        Label name = new Label(v.getVenueName());
        name.getStyleClass().add("venue-name");
        Label sub = new Label("📍 " + v.getSector());
        sub.getStyleClass().add("muted");

        FlowPane sportTags = new FlowPane(6,6);
        for (Sport sp : v.getSports()) {
            Label tag = new Label(Theme.sportEmoji(sp) + " " + sp.getSportName());
            tag.getStyleClass().add("tag");
            sportTags.getChildren().add(tag);
        }

        Label price = new Label("PKR " + v.getPricePerHour() + " / hr");
        price.getStyleClass().add("venue-price");

        Button view = new Button("Book Now");
        view.getStyleClass().add("success-button");
        view.setMaxWidth(Double.MAX_VALUE);
        view.setOnAction(e -> VenueDetailsView.show(v));

        VBox body = new VBox(8, name, sub, sportTags, price, view);
        body.getStyleClass().add("venue-body");
        body.setPadding(new Insets(14));

        VBox card = new VBox(bannerStack, body);
        card.getStyleClass().add("venue-card");
        card.setPrefWidth(280);
        card.setMaxWidth(280);
        card.setOnMouseClicked(e -> { if (e.getClickCount() == 2) VenueDetailsView.show(v); });
        return card;
    }

    private static Node emptyState() {
        Label icon = new Label("🔭"); icon.setStyle("-fx-font-size: 48px;");
        Label t = new Label("No venues match your filters"); t.getStyleClass().add("title");
        Label s = new Label("Try clearing some filters or selecting a different sport.");
        s.getStyleClass().add("subtitle");
        VBox box = new VBox(8, icon, t, s);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(60));
        return box;
    }
}
