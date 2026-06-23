package com.playbnb.domain;

import java.time.LocalDate;

/**
 * Abstract base class for all users (GRASP: Polymorphism / Information Expert).
 * Concrete subclasses: Player, Host, Admin.
 */
public abstract class User {
    protected int userId;
    protected String name;
    protected String email;
    protected String phone;
    protected String passwordHash;
    protected LocalDate dateRegistered;
    protected String profilePicture;

    protected User() {}

    protected User(int userId, String name, String email, String phone,
                   String passwordHash, LocalDate dateRegistered, String profilePicture) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.dateRegistered = dateRegistered;
        this.profilePicture = profilePicture;
    }

    public abstract String getRole();

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public LocalDate getDateRegistered() { return dateRegistered; }
    public void setDateRegistered(LocalDate d) { this.dateRegistered = d; }
    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    @Override public String toString() { return name + " <" + email + ">"; }
}
