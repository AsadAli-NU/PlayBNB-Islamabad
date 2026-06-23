package com.playbnb.db;

import com.playbnb.domain.Amenity;
import com.playbnb.domain.Sport;
import com.playbnb.domain.Venue;

import java.math.BigDecimal;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VenueDao {

    public int insert(Venue v) {
        String sql = "INSERT INTO venues(host_id,venue_name,description,sector,full_address," +
                "price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours," +
                "status,overall_rating,photos) VALUES (?,?,?,?,?,?,CONVERT(time,?),CONVERT(time,?),?,?,?,?)";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"venue_id"})) {
            ps.setInt(1, v.getHostId());
            ps.setString(2, v.getVenueName());
            ps.setString(3, v.getDescription());
            ps.setString(4, v.getSector());
            ps.setString(5, v.getFullAddress());
            ps.setBigDecimal(6, v.getPricePerHour());
            ps.setString(7, v.getOperatingHoursStart().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.setString(8, v.getOperatingHoursEnd().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.setInt(9, v.getCancellationWindowHours());
            ps.setString(10, v.getStatus().name());
            ps.setDouble(11, v.getOverallRating());
            ps.setString(12, v.getPhotos());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) v.setVenueId(rs.getInt(1));
            }
            saveSports(c, v);
            saveAmenities(c, v);
            return v.getVenueId();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void update(Venue v) {
        String sql = "UPDATE venues SET venue_name=?, description=?, sector=?, full_address=?, " +
                "price_per_hour=?, operating_hours_start=CONVERT(time,?), operating_hours_end=CONVERT(time,?), " +
                "cancellation_window_hours=?, status=?, photos=? WHERE venue_id=?";
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getVenueName());
            ps.setString(2, v.getDescription());
            ps.setString(3, v.getSector());
            ps.setString(4, v.getFullAddress());
            ps.setBigDecimal(5, v.getPricePerHour());
            ps.setString(6, v.getOperatingHoursStart().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.setString(7, v.getOperatingHoursEnd().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            ps.setInt(8, v.getCancellationWindowHours());
            ps.setString(9, v.getStatus().name());
            ps.setString(10, v.getPhotos());
            ps.setInt(11, v.getVenueId());
            ps.executeUpdate();

            try (PreparedStatement d1 = c.prepareStatement("DELETE FROM venue_sports WHERE venue_id=?")) {
                d1.setInt(1, v.getVenueId()); d1.executeUpdate();
            }
            try (PreparedStatement d2 = c.prepareStatement("DELETE FROM venue_amenities WHERE venue_id=?")) {
                d2.setInt(1, v.getVenueId()); d2.executeUpdate();
            }
            saveSports(c, v);
            saveAmenities(c, v);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void updateRating(int venueId, double rating) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("UPDATE venues SET overall_rating=? WHERE venue_id=?")) {
            ps.setDouble(1, rating); ps.setInt(2, venueId); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private void saveSports(Connection c, Venue v) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO venue_sports(venue_id,sport_name) VALUES (?,?)")) {
            for (Sport s : v.getSports()) {
                ps.setInt(1, v.getVenueId());
                ps.setString(2, s.name());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void saveAmenities(Connection c, Venue v) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO venue_amenities(venue_id,amenity_name,is_available) VALUES (?,?,?)")) {
            for (Amenity a : v.getAmenities()) {
                ps.setInt(1, v.getVenueId());
                ps.setString(2, a.getAmenityName());
                ps.setInt(3, a.isAvailable() ? 1 : 0);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public Optional<Venue> findById(int id) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM venues WHERE venue_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Venue v = mapBasic(rs);
                    loadSports(c, v); loadAmenities(c, v);
                    return Optional.of(v);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    public List<Venue> findAll() {
        List<Venue> list = new ArrayList<>();
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM venues ORDER BY venue_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapBasic(rs));
            for (Venue v : list) { loadSports(c, v); loadAmenities(c, v); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public List<Venue> findByHost(int hostId) {
        List<Venue> list = new ArrayList<>();
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM venues WHERE host_id=? ORDER BY venue_name")) {
            ps.setInt(1, hostId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venue v = mapBasic(rs);
                    loadSports(c, v); loadAmenities(c, v);
                    list.add(v);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    /** Filtered search for UC-03. Any null/blank filter means "any". */
    public List<Venue> search(Sport sport, String sector, BigDecimal minPrice, BigDecimal maxPrice) {
        StringBuilder sql = new StringBuilder(
            "SELECT DISTINCT v.* FROM venues v " +
            "LEFT JOIN venue_sports vs ON v.venue_id = vs.venue_id " +
            "WHERE v.status='ACTIVE'");
        List<Object> params = new ArrayList<>();
        if (sport != null) { sql.append(" AND vs.sport_name=?"); params.add(sport.name()); }
        if (sector != null && !sector.isBlank()) { sql.append(" AND v.sector=?"); params.add(sector); }
        if (minPrice != null) { sql.append(" AND v.price_per_hour>=?"); params.add(minPrice); }
        if (maxPrice != null) { sql.append(" AND v.price_per_hour<=?"); params.add(maxPrice); }
        sql.append(" ORDER BY v.overall_rating DESC, v.venue_name ASC");

        List<Venue> list = new ArrayList<>();
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venue v = mapBasic(rs);
                    loadSports(c, v); loadAmenities(c, v);
                    list.add(v);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    private void loadSports(Connection c, Venue v) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT sport_name FROM venue_sports WHERE venue_id=?")) {
            ps.setInt(1, v.getVenueId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try { v.getSports().add(Sport.valueOf(rs.getString(1))); }
                    catch (IllegalArgumentException ignored) {}
                }
            }
        }
    }

    private void loadAmenities(Connection c, Venue v) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT amenity_name,is_available FROM venue_amenities WHERE venue_id=?")) {
            ps.setInt(1, v.getVenueId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    v.getAmenities().add(new Amenity(rs.getString(1), rs.getBoolean(2)));
                }
            }
        }
    }

    private Venue mapBasic(ResultSet rs) throws SQLException {
        Venue v = new Venue();
        v.setVenueId(rs.getInt("venue_id"));
        v.setHostId(rs.getInt("host_id"));
        v.setVenueName(rs.getString("venue_name"));
        v.setDescription(rs.getString("description"));
        v.setSector(rs.getString("sector"));
        v.setFullAddress(rs.getString("full_address"));
        v.setPricePerHour(rs.getBigDecimal("price_per_hour"));
        v.setOperatingHoursStart(rs.getTime("operating_hours_start").toLocalTime());
        v.setOperatingHoursEnd(rs.getTime("operating_hours_end").toLocalTime());
        v.setCancellationWindowHours(rs.getInt("cancellation_window_hours"));
        v.setStatus(Venue.Status.valueOf(rs.getString("status")));
        v.setOverallRating(rs.getDouble("overall_rating"));
        v.setPhotos(rs.getString("photos"));
        return v;
    }
}