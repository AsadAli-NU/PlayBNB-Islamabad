package com.playbnb.service;

import com.playbnb.db.TimeSlotDao;
import com.playbnb.db.VenueDao;
import com.playbnb.domain.Sport;
import com.playbnb.domain.TimeSlot;
import com.playbnb.domain.Venue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/** UC-03 Search, UC-04 View, UC-07 List, UC-08 Manage Venue. */
public class VenueService {

    private final VenueDao venueDao;
    private final TimeSlotDao slotDao;

    public VenueService(VenueDao venueDao, TimeSlotDao slotDao) {
        this.venueDao = venueDao; this.slotDao = slotDao;
    }

    public List<Venue> search(Sport sport, String sector, BigDecimal min, BigDecimal max) {
        return venueDao.search(sport, sector, min, max);
    }

    public Optional<Venue> getById(int id) { return venueDao.findById(id); }
    public List<Venue> listByHost(int hostId) { return venueDao.findByHost(hostId); }

    public int listVenue(Venue v) {
        validate(v);
        return venueDao.insert(v);
    }

    public void updateVenue(Venue v) {
        validate(v);
        venueDao.update(v);
    }

    public void setStatus(Venue v, Venue.Status status) {
        v.setStatus(status);
        venueDao.update(v);
    }

    private void validate(Venue v) {
        if (v.getVenueName() == null || v.getVenueName().isBlank())
            throw new IllegalArgumentException("Venue name is required");
        if (v.getSector() == null || v.getSector().isBlank())
            throw new IllegalArgumentException("Sector is required");
        if (v.getPricePerHour() == null || v.getPricePerHour().signum() <= 0)
            throw new IllegalArgumentException("Price/hour must be > 0");
        if (v.getOperatingHoursStart() == null || v.getOperatingHoursEnd() == null
                || !v.getOperatingHoursStart().isBefore(v.getOperatingHoursEnd()))
            throw new IllegalArgumentException("Operating hours invalid");
        if (v.getSports().isEmpty())
            throw new IllegalArgumentException("Select at least one sport");
    }

    /** UC-08: host marks/unmarks an OPEN slot as BLOCKED (or vice versa). */
    public void toggleBlockSlot(TimeSlot slot) {
        if (slot.getStatus() == TimeSlot.SlotStatus.BOOKED)
            throw new IllegalStateException("Slot is booked and cannot be blocked.");
        TimeSlot.SlotStatus next = slot.getStatus() == TimeSlot.SlotStatus.BLOCKED
                ? TimeSlot.SlotStatus.OPEN : TimeSlot.SlotStatus.BLOCKED;
        slotDao.updateStatus(slot.getSlotId(), next);
        slot.setStatus(next);
    }

    /** UC-04: returns slots for a date, generating an OPEN slot grid if none persisted yet. */
    public List<TimeSlot> getSlotsForDate(Venue v, LocalDate date) {
        List<TimeSlot> existing = slotDao.findByVenueAndDate(v.getVenueId(), date);
        if (!existing.isEmpty()) return existing;

        // Lazy-generate hourly slots within operating hours.
        LocalTime t = v.getOperatingHoursStart();
        while (t.plusHours(1).compareTo(v.getOperatingHoursEnd()) <= 0) {
            TimeSlot s = new TimeSlot(v.getVenueId(), date, t, t.plusHours(1));
            slotDao.insert(s);
            t = t.plusHours(1);
        }
        return slotDao.findByVenueAndDate(v.getVenueId(), date);
    }
}
