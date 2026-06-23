package com.playbnb.service;

import com.playbnb.db.BookingDao;
import com.playbnb.db.TimeSlotDao;
import com.playbnb.db.UserDao;
import com.playbnb.db.VenueDao;
import com.playbnb.domain.Admin;
import com.playbnb.domain.Booking;
import com.playbnb.domain.TimeSlot;
import com.playbnb.domain.User;
import com.playbnb.domain.Venue;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** UC-05 Book, UC-06 Cancel, UC-09 Manage requests, UC-12 Booking history. */
public class BookingService {

    public static class BookingException extends RuntimeException {
        public BookingException(String m) { super(m); }
    }

    private final BookingDao bookingDao;
    private final TimeSlotDao slotDao;
    private final VenueDao venueDao;
    private final UserDao userDao;
    private final NotificationService notifier;

    public BookingService(BookingDao b, TimeSlotDao s, VenueDao v, UserDao u, NotificationService n) {
        this.bookingDao = b; this.slotDao = s; this.venueDao = v; this.userDao = u; this.notifier = n;
    }

    /** UC-05 main flow including conflict check (step 6 of SSD). */
    public synchronized Booking book(int playerId, Venue venue, TimeSlot slot, int durationHours) {
        if (durationHours < 1) throw new BookingException("Duration must be at least 1 hour");
        if (!venue.fitsOperatingHours(slot.getStartTime(), durationHours))
            throw new BookingException("Duration exceeds venue operating hours");

        // Re-fetch slot to verify still OPEN (race condition / extension 6a)
        TimeSlot fresh = slotDao.findById(slot.getSlotId())
                .orElseThrow(() -> new BookingException("Slot no longer exists"));
        if (!fresh.isOpen())
            throw new BookingException("Sorry, that slot was just booked by someone else.");

        // Multi-slot conflict check: ALL hours in [start, start+duration) must be OPEN.
        List<TimeSlot> consumed = slotDao.findConsecutive(
                venue.getVenueId(), fresh.getSlotDate(), fresh.getStartTime(), durationHours);
        if (consumed.size() < durationHours)
            throw new BookingException("Not enough consecutive slots available for that duration.");
        for (TimeSlot s : consumed) {
            if (!s.isOpen())
                throw new BookingException("Slot " + s.getStartTime() + " is unavailable. Pick a different time or shorter duration.");
        }

        Booking b = new Booking();
        b.setPlayerId(playerId);
        b.setVenueId(venue.getVenueId());
        b.setSlotId(fresh.getSlotId());
        b.setBookingDate(LocalDateTime.of(fresh.getSlotDate(), fresh.getStartTime()));
        b.setDuration(durationHours);
        b.setTotalCost(venue.computeCost(durationHours));
        b.setStatus(Booking.Status.CONFIRMED);
        b.setPaymentMethod("PAY_AT_VENUE");
        bookingDao.insert(b);

        // Mark every consumed hour BOOKED.
        slotDao.updateStatusForRange(venue.getVenueId(), fresh.getSlotDate(),
                fresh.getStartTime(), durationHours, TimeSlot.SlotStatus.BOOKED);

        notifier.notify(playerId, "PLAYER",
                "Booking confirmed at " + venue.getVenueName() + " on " + b.getBookingDate());
        notifier.notify(venue.getHostId(), "HOST",
                "New booking received for " + venue.getVenueName() + " on " + b.getBookingDate());
        notifyAdmins("New booking #" + b.getBookingId() + " at " + venue.getVenueName()
                + " by player #" + playerId + " on " + b.getBookingDate());
        return b;
    }

    /** UC-06 Cancel a Booking. */
    public void cancel(Booking b) {
        if (b.getStatus() != Booking.Status.CONFIRMED)
            throw new BookingException("Only confirmed bookings can be cancelled");

        Venue v = venueDao.findById(b.getVenueId())
                .orElseThrow(() -> new BookingException("Venue missing"));
        long hoursUntil = Duration.between(LocalDateTime.now(), b.getBookingDate()).toHours();
        if (hoursUntil < v.getCancellationWindowHours())
            throw new BookingException("Cancellation window closed (" + v.getCancellationWindowHours() + "h prior)");

        bookingDao.updateStatus(b.getBookingId(), Booking.Status.CANCELLED);
        // Reopen all consumed slots, not just the starting one.
        slotDao.updateStatusForRange(b.getVenueId(),
                b.getBookingDate().toLocalDate(), b.getBookingDate().toLocalTime(),
                b.getDuration(), TimeSlot.SlotStatus.OPEN);

        notifier.notify(b.getPlayerId(), "PLAYER", "Your booking #" + b.getBookingId() + " was cancelled.");
        notifier.notify(v.getHostId(), "HOST", "Booking #" + b.getBookingId() + " was cancelled by the player.");
        notifyAdmins("Booking #" + b.getBookingId() + " at " + v.getVenueName() + " was cancelled.");
    }

    /** UC-09: host marks completed. */
    public void markCompleted(Booking b) {
        if (b.getStatus() != Booking.Status.CONFIRMED)
            throw new BookingException("Only confirmed bookings can be completed");
        bookingDao.updateStatus(b.getBookingId(), Booking.Status.COMPLETED);
        notifier.notify(b.getPlayerId(), "PLAYER",
                "Your booking #" + b.getBookingId() + " is marked completed. Leave a review!");
    }

    public List<Booking> historyForPlayer(int playerId) { return bookingDao.findByPlayer(playerId); }
    public List<Booking> requestsForHost(int hostId)    { return bookingDao.findByHost(hostId); }

    private void notifyAdmins(String message) {
        for (User u : userDao.findAll()) {
            if (u instanceof Admin) notifier.notify(u.getUserId(), "ADMIN", message);
        }
    }
}
