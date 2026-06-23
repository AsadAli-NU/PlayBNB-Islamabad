package com.playbnb.ui;

public class PlayerDashboard {
    public static void show() {
        DashboardShell shell = new DashboardShell("PLAYER", "role-pill-player");
        shell.add(new DashboardShell.NavItem("search",        "🔎", "Find a Venue",  SearchView::build));
        shell.add(new DashboardShell.NavItem("bookings",      "📅", "My Bookings",   MyBookingsView::build));
        shell.add(new DashboardShell.NavItem("notifications", "🔔", "Notifications", () -> NotificationsView.build(shell::refreshAllBadges)));
        shell.add(new DashboardShell.NavItem("profile",       "⚙", "My Profile",    ProfileView::build));
        shell.show("search", "Player Dashboard");
    }
}
