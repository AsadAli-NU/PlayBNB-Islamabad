package com.playbnb.db;

import com.playbnb.domain.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingDao {

    public int insert(Booking b) {
        String sql = "INSERT INTO bookings(player_id,venue_id,slot_id,booking_date,duration," +
                "total_cost,status,payment_method) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"booking_id"})) {
            ps.setInt(1, b.getPlayerId());
            ps.setInt(2, b.getVenueId());
            ps.setInt(3, b.getSlotId());
            ps.setObject(4, b.getBookingDate());
            ps.setInt(5, b.getDuration());
            ps.setBigDecimal(6, b.getTotalCost());
            ps.setString(7, b.getStatus().name());
            ps.setString(8, b.getPaymentMethod());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { b.setBookingId(rs.getInt(1)); return b.getBookingId(); }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return -1;
    }

    public void updateStatus(int bookingId, Booking.Status status) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("UPDATE bookings SET status=? WHERE booking_id=?")) {
            ps.setString(1, status.name());
            ps.setInt(2, bookingId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<Booking> findById(int id) {
        String sql = "SELECT b.*, v.venue_name, u.name AS player_name " +
                     "FROM bookings b JOIN venues v ON b.venue_id=v.venue_id " +
                     "JOIN users u ON b.player_id=u.user_id WHERE b.booking_id=?";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public List<Booking> findByPlayer(int playerId) {
        return queryWith("WHERE b.player_id=?", playerId);
    }

    public List<Booking> findByHost(int hostId) {
        return queryWith("WHERE v.host_id=?", hostId);
    }

    private List<Booking> queryWith(String whereClause, int param) {
        String sql = "SELECT b.*, v.venue_name, u.name AS player_name " +
                     "FROM bookings b JOIN venues v ON b.venue_id=v.venue_id " +
                     "JOIN users u ON b.player_id=u.user_id " + whereClause +
                     " ORDER BY b.booking_date DESC";
        List<Booking> list = new ArrayList<>();
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    static Booking map(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setPlayerId(rs.getInt("player_id"));
        b.setVenueId(rs.getInt("venue_id"));
        b.setSlotId(rs.getInt("slot_id"));
        b.setBookingDate(rs.getObject("booking_date", java.time.LocalDateTime.class));
        b.setDuration(rs.getInt("duration"));
        b.setTotalCost(rs.getBigDecimal("total_cost"));
        b.setStatus(Booking.Status.valueOf(rs.getString("status")));
        b.setPaymentMethod(rs.getString("payment_method"));
        try { b.setVenueName(rs.getString("venue_name")); } catch (SQLException ignored) {}
        try { b.setPlayerName(rs.getString("player_name")); } catch (SQLException ignored) {}
        return b;
    }
}
