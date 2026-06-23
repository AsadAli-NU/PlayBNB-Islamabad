package com.playbnb.ui;

public class AdminDashboard {
    public static void show() {
        DashboardShell shell = new DashboardShell("ADMIN", "role-pill-admin");
        shell.add(new DashboardShell.NavItem("users",         "👤", "Users",         AdminUsersView::build));
        shell.add(new DashboardShell.NavItem("venues",        "🏟", "Venues",        AdminVenuesView::build));
        shell.add(new DashboardShell.NavItem("notifications", "🔔", "Notifications", () -> NotificationsView.build(() -> {})));
        shell.add(new DashboardShell.NavItem("profile",       "⚙", "My Profile",    ProfileView::build));
        shell.show("users", "Admin Dashboard");
    }
}
