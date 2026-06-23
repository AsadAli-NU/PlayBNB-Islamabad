package com.playbnb.domain;

import java.time.LocalDate;

public class Host extends User {
    private String businessName;

    public Host() {}

    public Host(int id, String name, String email, String phone, String passwordHash,
                LocalDate dateRegistered, String businessName, String profilePicture) {
        super(id, name, email, phone, passwordHash, dateRegistered, profilePicture);
        this.businessName = businessName;
    }

    @Override public String getRole() { return "HOST"; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String b) { this.businessName = b; }
}
