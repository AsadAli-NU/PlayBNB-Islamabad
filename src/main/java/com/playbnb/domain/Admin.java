package com.playbnb.domain;

import java.time.LocalDate;

public class Admin extends User {
    private int adminLevel;

    public Admin() {}

    public Admin(int id, String name, String email, String phone, String passwordHash,
                 LocalDate dateRegistered, int adminLevel) {
        super(id, name, email, phone, passwordHash, dateRegistered, null);
        this.adminLevel = adminLevel;
    }

    @Override public String getRole() { return "ADMIN"; }
    public int getAdminLevel() { return adminLevel; }
    public void setAdminLevel(int l) { this.adminLevel = l; }
}
