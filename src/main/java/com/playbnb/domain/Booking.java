package com.playbnb.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Booking {
    public enum Status { CONFIRMED, CANCELLED, COMPLETED }

    private int bookingId;
    private int playerId;
    private int venueId;
    private int slotId;
    private LocalDateTime bookingDate;
    private int duration; // hours
    private BigDecimal totalCost;
    private Status status = Status.CONFIRMED;
    private String paymentMethod = "PAY_AT_VENUE";

    // Cached displays (filled by DAO joins, optional)
    private String venueName;
    private String playerName;
    private String sportLabel;

    public Booking() {}

    public boolean isUpcoming() {
        return status == Status.CONFIRMED && bookingDate != null && bookingDate.isAfter(LocalDateTime.now());
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int id) { this.bookingId = id; }
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int p) { this.playerId = p; }
    public int getVenueId() { return venueId; }
    public void setVenueId(int v) { this.venueId = v; }
    public int getSlotId() { return slotId; }
    public void setSlotId(int s) { this.slotId = s; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime d) { this.bookingDate = d; }
    public int getDuration() { return duration; }
    public void setDuration(int d) { this.duration = d; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal c) { this.totalCost = c; }
    public Status getStatus() { return status; }
    public void setStatus(Status s) { this.status = s; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String p) { this.paymentMethod = p; }
    public String getVenueName() { return venueName; }
    public void setVenueName(String n) { this.venueName = n; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String n) { this.playerName = n; }
    public String getSportLabel() { return sportLabel; }
    public void setSportLabel(String s) { this.sportLabel = s; }
}
