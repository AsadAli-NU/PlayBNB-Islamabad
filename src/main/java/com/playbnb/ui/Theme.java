package com.playbnb.ui;

import com.playbnb.domain.Sport;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Reusable styled UI building blocks. */
public final class Theme {
    private Theme() {}

    public static Label title(String t)    { Label l = new Label(t); l.getStyleClass().add("title"); return l; }
    public static Label h2(String t)       { Label l = new Label(t); l.getStyleClass().add("h2"); return l; }
    public static Label subtitle(String t) { Label l = new Label(t); l.getStyleClass().add("subtitle"); return l; }
    public static Label muted(String t)    { Label l = new Label(t); l.getStyleClass().add("muted"); return l; }

    public static Region hSpacer() {
        Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r;
    }
    public static Region vSpacer() {
        Region r = new Region(); VBox.setVgrow(r, Priority.ALWAYS); return r;
    }

    public static Label pill(String text, String kind) {
        Label l = new Label(text);
        l.getStyleClass().addAll("pill", "pill-" + kind);
        return l;
    }

    /** A toggle chip used in filters. Apply listeners externally. */
    public static ToggleButton chip(String text) {
        ToggleButton b = new ToggleButton(text);
        b.getStyleClass().add("chip");
        b.selectedProperty().addListener((o, a, sel) -> {
            if (sel) { if (!b.getStyleClass().contains("selected")) b.getStyleClass().add("selected"); }
            else b.getStyleClass().remove("selected");
        });
        return b;
    }

    public static VBox statCard(String label, String value, String tone) {
        Label lbl = new Label(label.toUpperCase()); lbl.getStyleClass().add("stat-label");
        Label val = new Label(value);
        val.getStyleClass().addAll("stat-value", "stat-value-" + tone);
        VBox v = new VBox(4, val, lbl);
        v.getStyleClass().add("stat-card");
        return v;
    }

    public static String sportEmoji(Sport s) {
        if (s == null) return "🎯";
        return switch (s) {
            case FUTSAL     -> "⚽";
            case CRICKET    -> "🏏";
            case PADEL      -> "🎾";
            case BADMINTON  -> "🏸";
            case TENNIS     -> "🎾";
            case BASKETBALL -> "🏀";
        };
    }

    public static String bannerClassFor(Sport s) {
        if (s == null) return "venue-banner-multi";
        return switch (s) {
            case FUTSAL     -> "venue-banner-futsal";
            case CRICKET    -> "venue-banner-cricket";
            case PADEL      -> "venue-banner-padel";
            case BADMINTON  -> "venue-banner-badminton";
            case TENNIS     -> "venue-banner-tennis";
            case BASKETBALL -> "venue-banner-basketball";
        };
    }

    public static Node banner(Sport primary) {
        Label emoji = new Label(sportEmoji(primary));
        emoji.setStyle("-fx-font-size: 36px;");
        StackPane sp = new StackPane(emoji);
        sp.getStyleClass().addAll("venue-banner", bannerClassFor(primary));
        return sp;
    }

    public static StackPane avatarCircle(String name) {
        String letter = (name == null || name.isBlank()) ? "?"
                : name.trim().substring(0, 1).toUpperCase();
        Label l = new Label(letter);
        StackPane p = new StackPane(l);
        p.getStyleClass().add("avatar-circle");
        p.setAlignment(Pos.CENTER);
        return p;
    }
}
