package com.playbnb.service;

import com.playbnb.domain.User;

/** Singleton session holder for the currently logged in user. */
public final class Session {
    private static final Session INSTANCE = new Session();
    private User currentUser;

    private Session() {}
    public static Session get() { return INSTANCE; }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User u) { this.currentUser = u; }
    public void invalidate() { currentUser = null; }
    public boolean isLoggedIn() { return currentUser != null; }
}
