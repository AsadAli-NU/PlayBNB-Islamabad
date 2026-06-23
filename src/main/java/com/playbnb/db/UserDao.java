package com.playbnb.db;

import com.playbnb.domain.Admin;
import com.playbnb.domain.Host;
import com.playbnb.domain.Player;
import com.playbnb.domain.User;

import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;

/** DAO for users table. Builds correct subclass via UserFactory-style logic. */
public class UserDao {

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email=?";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public java.util.List<User> findAll() {
        java.util.List<User> list = new java.util.ArrayList<>();
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users ORDER BY user_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public void setLocked(int userId, boolean locked) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET locked=? WHERE user_id=?")) {
            ps.setInt(1, locked ? 1 : 0); ps.setInt(2, userId); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE user_id=?";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public int insert(User u) {
        String sql = "INSERT INTO users(role,name,email,phone,password_hash,date_registered," +
                "preferred_sector,business_name,profile_picture,admin_level) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"user_id"})) {
            ps.setString(1, u.getRole());
            ps.setString(2, u.getName());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getPhone());
            ps.setString(5, u.getPasswordHash());
            ps.setObject(6, u.getDateRegistered() == null ? LocalDate.now() : u.getDateRegistered());
            ps.setString(7, u instanceof Player p ? p.getPreferredSector() : null);
            ps.setString(8, u instanceof Host h ? h.getBusinessName() : null);
            ps.setString(9, u.getProfilePicture());
            if (u instanceof Admin a) ps.setInt(10, a.getAdminLevel()); else ps.setNull(10, Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) { int id = keys.getInt(1); u.setUserId(id); return id; }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return -1;
    }

    public void update(User u) {
        String sql = "UPDATE users SET name=?, phone=?, password_hash=?, preferred_sector=?, " +
                "business_name=?, profile_picture=? WHERE user_id=?";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getName());
            ps.setString(2, u.getPhone());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u instanceof Player p ? p.getPreferredSector() : null);
            ps.setString(5, u instanceof Host h ? h.getBusinessName() : null);
            ps.setString(6, u.getProfilePicture());
            ps.setInt(7, u.getUserId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void incrementFailedAttempts(int userId) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE users SET failed_attempts=failed_attempts+1, " +
                 "locked = CASE WHEN failed_attempts+1 >= 5 THEN CAST(1 AS BIT) ELSE locked END WHERE user_id=?")) {
            ps.setInt(1, userId); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void resetFailedAttempts(int userId) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE users SET failed_attempts=0 WHERE user_id=?")) {
            ps.setInt(1, userId); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean isLocked(int userId) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("SELECT locked FROM users WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    /** Factory-style mapping: chooses the concrete User subclass from the role column. */
    public static User map(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        int id = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String pwd = rs.getString("password_hash");
        LocalDate reg = rs.getObject("date_registered", LocalDate.class);
        String pic = rs.getString("profile_picture");
        return switch (role) {
            case "PLAYER" -> new Player(id, name, email, phone, pwd, reg, rs.getString("preferred_sector"), pic);
            case "HOST"   -> new Host(id, name, email, phone, pwd, reg, rs.getString("business_name"), pic);
            case "ADMIN"  -> new Admin(id, name, email, phone, pwd, reg, rs.getInt("admin_level"));
            default -> throw new IllegalStateException("Unknown role " + role);
        };
    }
}
