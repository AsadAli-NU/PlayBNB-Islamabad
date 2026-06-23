package com.playbnb.domain;

import java.time.LocalDateTime;

public class Review {
    private int reviewId;
    private int bookingId;
    private int venueId;
    private int playerId;
    private int rating;     // 1..5
    private String comment;
    private LocalDateTime dateWritten;
    private boolean isVerified = true;

    private String playerName; // join

    public Review() {}

    public int getReviewId() { return reviewId; }
    public void setReviewId(int id) { this.reviewId = id; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int b) { this.bookingId = b; }
    public int getVenueId() { return venueId; }
    public void setVenueId(int v) { this.venueId = v; }
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int p) { this.playerId = p; }
    public int getRating() { return rating; }
    public void setRating(int r) { this.rating = r; }
    public String getComment() { return comment; }
    public void setComment(String c) { this.comment = c; }
    public LocalDateTime getDateWritten() { return dateWritten; }
    public void setDateWritten(LocalDateTime d) { this.dateWritten = d; }
    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean v) { this.isVerified = v; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String n) { this.playerName = n; }
}
