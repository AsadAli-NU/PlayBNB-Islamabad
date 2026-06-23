package com.playbnb.ui;

public class HostDashboard {
    public static void show() {
        DashboardShell shell = new DashboardShell("HOST", "role-pill-host");
        shell.add(new DashboardShell.NavItem("venues",        "🏟", "My Venues",     MyVenuesView::build));
        shell.add(new DashboardShell.NavItem("bookings",      "📅", "Bookings",      HostBookingsView::build));
        shell.add(new DashboardShell.NavItem("notifications", "🔔", "Notifications", () -> NotificationsView.build(shell::refreshAllBadges)));
        shell.add(new DashboardShell.NavItem("profile",       "⚙", "My Profile",    ProfileView::build));
        shell.show("venues", "Host Dashboard");
    }
}
