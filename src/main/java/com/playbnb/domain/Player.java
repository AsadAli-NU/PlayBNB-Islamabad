package com.playbnb.domain;

import java.time.LocalDate;

public class Player extends User {
    private String preferredSector;

    public Player() {}

    public Player(int id, String name, String email, String phone, String passwordHash,
                  LocalDate dateRegistered, String preferredSector, String profilePicture) {
        super(id, name, email, phone, passwordHash, dateRegistered, profilePicture);
        this.preferredSector = preferredSector;
    }

    @Override public String getRole() { return "PLAYER"; }
    public String getPreferredSector() { return preferredSector; }
    public void setPreferredSector(String s) { this.preferredSector = s; }
}
