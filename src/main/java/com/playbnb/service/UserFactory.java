package com.playbnb.service;

import com.playbnb.domain.Host;
import com.playbnb.domain.Player;
import com.playbnb.domain.User;

import java.time.LocalDate;

/** GoF Factory: encapsulates creation of User subclasses (UC-01 Register). */
public final class UserFactory {
    private UserFactory() {}

    public static User createPlayer(String name, String email, String phone,
                                    String passwordHash, String preferredSector) {
        return new Player(0, name, email, phone, passwordHash, LocalDate.now(), preferredSector, null);
    }

    public static User createHost(String name, String email, String phone,
                                  String passwordHash, String businessName) {
        return new Host(0, name, email, phone, passwordHash, LocalDate.now(), businessName, null);
    }
}
