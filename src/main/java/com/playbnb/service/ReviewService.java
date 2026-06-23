package com.playbnb.service;

import com.playbnb.db.BookingDao;
import com.playbnb.db.ReviewDao;
import com.playbnb.db.VenueDao;
import com.playbnb.domain.Booking;
import com.playbnb.domain.Review;
import com.playbnb.domain.Venue;

import java.time.LocalDateTime;
import java.util.List;

/** UC-10 Write a Review. */
public class ReviewService {

    public static class ReviewException extends RuntimeException {
        public ReviewException(String m) { super(m); }
    }

    private final ReviewDao reviewDao;
    private final VenueDao venueDao;
    private final BookingDao bookingDao;
    private final NotificationService notifier;

    public ReviewService(ReviewDao r, VenueDao v, BookingDao b, NotificationService n) {
        this.reviewDao = r; this.venueDao = v; this.bookingDao = b; this.notifier = n;
    }

    public Review submit(Booking booking, int rating, String comment) {
        if (booking.getStatus() != Booking.Status.COMPLETED)
            throw new ReviewException("You can only review completed bookings.");
        if (rating < 1 || rating > 5)
            throw new ReviewException("Rating must be between 1 and 5.");
        if (reviewDao.findByBooking(booking.getBookingId()).isPresent())
            throw new ReviewException("You have already reviewed this booking.");

        Review r = new Review();
        r.setBookingId(booking.getBookingId());
        r.setVenueId(booking.getVenueId());
        r.setPlayerId(booking.getPlayerId());
        r.setRating(rating);
        r.setComment(comment);
        r.setDateWritten(LocalDateTime.now());
        r.setVerified(true);
        reviewDao.insert(r);

        // Recalculate aggregate venue rating (Information Expert: ReviewService owns aggregation).
        double avg = reviewDao.averageRating(booking.getVenueId());
        venueDao.updateRating(booking.getVenueId(), avg);

        Venue v = venueDao.findById(booking.getVenueId()).orElse(null);
        if (v != null) notifier.notify(v.getHostId(), "HOST",
                "New " + rating + "★ review for " + v.getVenueName());
        return r;
    }

    public List<Review> reviewsFor(int venueId) { return reviewDao.findByVenue(venueId); }
    public boolean hasReviewed(int bookingId) { return reviewDao.findByBooking(bookingId).isPresent(); }
}
