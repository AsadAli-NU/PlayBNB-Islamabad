package com.playbnb.domain;

import java.time.LocalDate;
import java.time.LocalTime;

public class TimeSlot {
    public enum SlotStatus { OPEN, BOOKED, BLOCKED }

    private int slotId;
    private int venueId;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private SlotStatus status = SlotStatus.OPEN;

    public TimeSlot() {}
    public TimeSlot(int venueId, LocalDate date, LocalTime start, LocalTime end) {
        this.venueId = venueId; this.slotDate = date; this.startTime = start; this.endTime = end;
    }

    public boolean isOpen() { return status == SlotStatus.OPEN; }

    public int getSlotId() { return slotId; }
    public void setSlotId(int id) { this.slotId = id; }
    public int getVenueId() { return venueId; }
    public void setVenueId(int v) { this.venueId = v; }
    public LocalDate getSlotDate() { return slotDate; }
    public void setSlotDate(LocalDate d) { this.slotDate = d; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime t) { this.startTime = t; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime t) { this.endTime = t; }
    public SlotStatus getStatus() { return status; }
    public void setStatus(SlotStatus s) { this.status = s; }

    @Override public String toString() {
        return slotDate + "  " + startTime + " - " + endTime + "  [" + status + "]";
    }
}
