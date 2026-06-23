package com.playbnb.service;

import com.playbnb.db.UserDao;
import com.playbnb.domain.Host;
import com.playbnb.domain.Player;
import com.playbnb.domain.User;

import java.util.regex.Pattern;

/** UC-11 Manage User Profile. */
public class ProfileService {
    private static final Pattern PK_PHONE = Pattern.compile("^03\\d{9}$");

    private final UserDao userDao;

    public ProfileService(UserDao userDao) { this.userDao = userDao; }

    public void update(User user, String newName, String newPhone, String newProfilePic,
                       String newPreferredSector, String newBusinessName) {
        if (newName != null && !newName.isBlank()) user.setName(newName);
        if (newPhone != null && !newPhone.isBlank()) {
            if (!PK_PHONE.matcher(newPhone).matches())
                throw new IllegalArgumentException("Phone must be Pakistani format e.g. 03001234567");
            user.setPhone(newPhone);
        }
        if (newProfilePic != null) user.setProfilePicture(newProfilePic);
        if (user instanceof Player p && newPreferredSector != null) p.setPreferredSector(newPreferredSector);
        if (user instanceof Host h && newBusinessName != null) h.setBusinessName(newBusinessName);
        userDao.update(user);
    }

    public void changePassword(User user, String currentPlain, String newPlain) {
        if (!PasswordHasher.matches(currentPlain, user.getPasswordHash())
            && !currentPlain.equals(user.getPasswordHash()))
            throw new IllegalArgumentException("Current password is incorrect");
        if (newPlain == null || newPlain.length() < 6)
            throw new IllegalArgumentException("New password must be at least 6 characters");
        user.setPasswordHash(PasswordHasher.hash(newPlain));
        userDao.update(user);
        // UC-11 post: invalidate sessions
        Session.get().invalidate();
    }
}
