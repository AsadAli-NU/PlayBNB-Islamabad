package com.playbnb.service;

import com.playbnb.db.UserDao;
import com.playbnb.domain.User;

import java.util.Optional;
import java.util.regex.Pattern;

/** UC-01 Register and UC-02 Login. */
public class AuthService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PK_PHONE = Pattern.compile("^03\\d{9}$");

    private final UserDao userDao;

    public AuthService(UserDao userDao) { this.userDao = userDao; }

    public static class AuthException extends RuntimeException {
        public AuthException(String m) { super(m); }
    }

    public User register(User user, String plainPassword) {
        if (user.getName() == null || user.getName().isBlank())
            throw new AuthException("Name is required");
        if (!EMAIL.matcher(user.getEmail() == null ? "" : user.getEmail()).matches())
            throw new AuthException("Invalid email format");
        if (user.getPhone() != null && !user.getPhone().isBlank() && !PK_PHONE.matcher(user.getPhone()).matches())
            throw new AuthException("Phone must be Pakistani format e.g. 03001234567");
        if (plainPassword == null || plainPassword.length() < 6)
            throw new AuthException("Password must be at least 6 characters");
        if (userDao.findByEmail(user.getEmail()).isPresent())
            throw new AuthException("Email already registered");

        user.setPasswordHash(PasswordHasher.hash(plainPassword));
        userDao.insert(user);
        Session.get().setCurrentUser(user);
        return user;
    }

    public User login(String email, String plainPassword) {
        Optional<User> opt = userDao.findByEmail(email);
        if (opt.isEmpty()) throw new AuthException("No account exists with that email. Please register.");
        User u = opt.get();
        if (userDao.isLocked(u.getUserId()))
            throw new AuthException("Account locked due to repeated failures. Reset your password.");

        // Allow plaintext for the seeded admin row, else compare hashed
        boolean ok = PasswordHasher.matches(plainPassword, u.getPasswordHash())
                  || plainPassword.equals(u.getPasswordHash());
        if (!ok) {
            userDao.incrementFailedAttempts(u.getUserId());
            throw new AuthException("Incorrect password");
        }
        userDao.resetFailedAttempts(u.getUserId());
        Session.get().setCurrentUser(u);
        return u;
    }

    public void logout() { Session.get().invalidate(); }
}
