package com.playbnb.db;

import com.playbnb.domain.Review;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReviewDao {

    public int insert(Review r) {
        String sql = "INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified) " +
                "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"review_id"})) {
            ps.setInt(1, r.getBookingId());
            ps.setInt(2, r.getVenueId());
            ps.setInt(3, r.getPlayerId());
            ps.setInt(4, r.getRating());
            ps.setString(5, r.getComment());
            ps.setObject(6, r.getDateWritten());
            ps.setInt(7, r.isVerified() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { r.setReviewId(rs.getInt(1)); return r.getReviewId(); }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return -1;
    }

    public Optional<Review> findByBooking(int bookingId) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM reviews WHERE booking_id=?")) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public List<Review> findByVenue(int venueId) {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT r.*, u.name AS player_name FROM reviews r " +
                "JOIN users u ON r.player_id=u.user_id WHERE r.venue_id=? ORDER BY r.date_written DESC";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, venueId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = map(rs);
                    r.setPlayerName(rs.getString("player_name"));
                    list.add(r);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public double averageRating(int venueId) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                "SELECT AVG(rating) FROM reviews WHERE venue_id=?")) {
            ps.setInt(1, venueId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return 0.0;
    }

    static Review map(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setReviewId(rs.getInt("review_id"));
        r.setBookingId(rs.getInt("booking_id"));
        r.setVenueId(rs.getInt("venue_id"));
        r.setPlayerId(rs.getInt("player_id"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setDateWritten(rs.getObject("date_written", java.time.LocalDateTime.class));
        r.setVerified(rs.getBoolean("is_verified"));
        return r;
    }
}
