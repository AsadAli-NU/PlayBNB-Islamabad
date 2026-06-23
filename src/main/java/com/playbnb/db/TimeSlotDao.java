package com.playbnb.db;

import com.playbnb.domain.TimeSlot;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TimeSlotDao {

    public List<TimeSlot> findByVenueAndDate(int venueId, LocalDate date) {
        List<TimeSlot> list = new ArrayList<>();
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM time_slots WHERE venue_id=? AND slot_date=? ORDER BY start_time")) {
            ps.setInt(1, venueId);
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Optional<TimeSlot> findOpenSlot(int venueId, LocalDate date, LocalTime start) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM time_slots WHERE venue_id=? AND slot_date=? AND start_time=CONVERT(time,?)")) {
            ps.setInt(1, venueId);
            ps.setString(2, date.toString());
            ps.setString(3, start.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public int insert(TimeSlot s) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO time_slots(venue_id,slot_date,start_time,end_time,status) VALUES (?,CONVERT(date,?),CONVERT(time,?),CONVERT(time,?),?)",
                 Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getVenueId());
            ps.setString(2, s.getSlotDate().toString());
            ps.setString(3, s.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.setString(4, s.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.setString(5, s.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { s.setSlotId(rs.getInt(1)); return s.getSlotId(); }
            }
        } catch (SQLException e) { 
            // 2627 and 2601 are MS SQL Server error codes for Unique Key Violations
            // This safely ignores slots that already exist so the calendar loads cleanly
            if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
                return -1;
            }
            throw new RuntimeException(e); 
        }
        return -1;
    }

    public void updateStatus(int slotId, TimeSlot.SlotStatus status) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("UPDATE time_slots SET status=? WHERE slot_id=?")) {
            ps.setString(1, status.name());
            ps.setInt(2, slotId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    /** Returns up to {@code hours} contiguous slots starting at {@code start}. */
    public List<TimeSlot> findConsecutive(int venueId, LocalDate date, LocalTime start, int hours) {
        List<TimeSlot> out = new ArrayList<>();
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM time_slots WHERE venue_id=? AND slot_date=? AND start_time>=CONVERT(time,?) AND start_time<CONVERT(time,?) ORDER BY start_time")) {
            ps.setInt(1, venueId);
            ps.setString(2, date.toString());
            ps.setString(3, start.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.setString(4, start.plusHours(hours).format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }

    public void updateStatusForRange(int venueId, LocalDate date, LocalTime start, int hours, TimeSlot.SlotStatus status) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE time_slots SET status=? WHERE venue_id=? AND slot_date=? AND start_time>=CONVERT(time,?) AND start_time<CONVERT(time,?)")) {
            ps.setString(1, status.name());
            ps.setInt(2, venueId);
            ps.setString(3, date.toString());
            ps.setString(4, start.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.setString(5, start.plusHours(hours).format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<TimeSlot> findById(int slotId) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM time_slots WHERE slot_id=?")) {
            ps.setInt(1, slotId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    static TimeSlot map(ResultSet rs) throws SQLException {
        TimeSlot s = new TimeSlot();
        s.setSlotId(rs.getInt("slot_id"));
        s.setVenueId(rs.getInt("venue_id"));
        s.setSlotDate(rs.getDate("slot_date").toLocalDate());
        s.setStartTime(rs.getTime("start_time").toLocalTime());
        s.setEndTime(rs.getTime("end_time").toLocalTime());
        s.setStatus(TimeSlot.SlotStatus.valueOf(rs.getString("status")));
        return s;
    }
}