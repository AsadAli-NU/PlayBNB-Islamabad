package com.playbnb.ui;

import com.playbnb.app.AppContext;
import com.playbnb.domain.User;
import com.playbnb.service.Session;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Reusable sidebar+content shell. A dashboard configures nav items
 * and the shell handles routing between the corresponding content panes.
 */
public class DashboardShell {

    public static class NavItem {
        final String id;
        final String emoji;
        final String label;
        final Supplier<Node> contentBuilder;
        Button button;
        Label badge;
        public NavItem(String id, String emoji, String label, Supplier<Node> builder) {
            this.id = id; this.emoji = emoji; this.label = label; this.contentBuilder = builder;
        }
    }

    private final String roleLabel;
    private final String rolePillClass;
    private final List<NavItem> items = new ArrayList<>();
    private final StackPane content = new StackPane();
    private NavItem currentItem;

    public DashboardShell(String roleLabel, String rolePillClass) {
        this.roleLabel = roleLabel;
        this.rolePillClass = rolePillClass;
    }

    public DashboardShell add(NavItem item) { items.add(item); return this; }

    public void show(String startId, String windowTitle) {
        BorderPane root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(content);
        navigate(findById(startId));
        Navigator.go(root, windowTitle);
    }

    private NavItem findById(String id) {
        for (NavItem n : items) if (n.id.equals(id)) return n;
        return items.isEmpty() ? null : items.get(0);
    }

    public void navigate(NavItem item) {
        if (item == null) return;
        // Reset old active
        if (currentItem != null && currentItem.button != null) {
            currentItem.button.getStyleClass().remove("active");
        }
        currentItem = item;
        item.button.getStyleClass().add("active");
        content.getChildren().setAll(item.contentBuilder.get());
        // Refresh notification badges any time we navigate
        refreshAllBadges();
    }

    public void refreshBadge(String navId) {
        for (NavItem n : items) if (n.id.equals(navId)) refreshOne(n);
    }

    public void refreshAllBadges() {
        User u = Session.get().getCurrentUser();
        if (u == null) return;
        for (NavItem n : items) refreshOne(n);
    }

    private void refreshOne(NavItem n) {
        if (n.badge == null) return;
        if ("notifications".equals(n.id)) {
            int c = AppContext.get().notify_().unreadCount(Session.get().getCurrentUser().getUserId());
            n.badge.setText(String.valueOf(c));
            n.badge.setVisible(c > 0);
            n.badge.setManaged(c > 0);
        }
    }

    private VBox buildSidebar() {
        VBox side = new VBox();
        side.getStyleClass().add("sidebar");

        // Logo
        Label playLbl = new Label("Play");
        playLbl.setStyle("-fx-text-fill: #58c96a;");
        Label bnbLbl = new Label("BnB");
        bnbLbl.setStyle("-fx-text-fill: #e6edf3;");
        HBox logoRow = new HBox(playLbl, bnbLbl);
        logoRow.getStyleClass().add("sidebar-logo");
        Label tagline = new Label("Book your court. Own the game.");
        tagline.getStyleClass().add("sidebar-tagline");

        // Avatar pill
        User u = Session.get().getCurrentUser();
        StackPane avatar = Theme.avatarCircle(u == null ? "?" : u.getName());
        VBox nameBox = new VBox(2);
        Label name = new Label(u == null ? "" : u.getName());
        name.setStyle("-fx-font-weight: bold;");
        Label role = new Label(roleLabel);
        role.getStyleClass().add(rolePillClass);
        nameBox.getChildren().addAll(name, role);
        HBox avatarPill = new HBox(10, avatar, nameBox);
        avatarPill.getStyleClass().add("avatar-pill");
        avatarPill.setAlignment(Pos.CENTER_LEFT);
        avatarPill.setPadding(new Insets(2, 8, 2, 8));

        side.getChildren().addAll(logoRow, tagline, avatarPill, separator(8));

        // Nav buttons
        for (NavItem it : items) {
            HBox row = buildNavButton(it);
            side.getChildren().add(row);
        }

        side.getChildren().add(Theme.vSpacer());

        Button logout = new Button("⏻  Logout");
        logout.getStyleClass().add("sidebar-link");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> { Session.get().invalidate(); LoginView.show(); });
        side.getChildren().add(logout);

        return side;
    }

    private HBox buildNavButton(NavItem it) {
        Button btn = new Button(it.emoji + "   " + it.label);
        btn.getStyleClass().add("sidebar-link");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> navigate(it));
        it.button = btn;

        Label badge = new Label("0");
        badge.getStyleClass().add("nav-badge");
        badge.setVisible(false); badge.setManaged(false);
        it.badge = badge;

        StackPane container = new StackPane(btn, badge);
        StackPane.setAlignment(badge, Pos.CENTER_RIGHT);
        StackPane.setMargin(badge, new Insets(0, 14, 0, 0));
        HBox.setHgrow(container, Priority.ALWAYS);

        HBox row = new HBox(container);
        row.setMaxWidth(Double.MAX_VALUE);
        return row;
    }

    private Region separator(double padTop) {
        Region r = new Region();
        r.setMinHeight(1); r.setPrefHeight(1);
        r.setStyle("-fx-background-color: #21262d;");
        VBox.setMargin(r, new Insets(padTop, 6, padTop, 6));
        return r;
    }
}
