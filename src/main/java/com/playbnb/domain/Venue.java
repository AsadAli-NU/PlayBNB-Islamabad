package com.playbnb.domain;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Venue (GRASP Information Expert: knows its sports, amenities and pricing). */
public class Venue {
    public enum Status { ACTIVE, INACTIVE }

    private int venueId;
    private int hostId;
    private String venueName;
    private String description;
    private String sector;
    private String fullAddress;
    private BigDecimal pricePerHour;
    private LocalTime operatingHoursStart;
    private LocalTime operatingHoursEnd;
    private int cancellationWindowHours = 24;
    private Status status = Status.ACTIVE;
    private double overallRating;
    private String photos; // semicolon-separated paths/URLs

    private final Set<Sport> sports = EnumSet.noneOf(Sport.class);
    private final List<Amenity> amenities = new ArrayList<>();

    public Venue() {}

    public boolean supportsSport(Sport s) { return sports.contains(s); }

    /** Information Expert: cost computation belongs to the Venue. */
    public BigDecimal computeCost(int durationHours) {
        return pricePerHour.multiply(BigDecimal.valueOf(durationHours));
    }

    /** Domain rule: requested duration must fit within operating hours starting at 'start'. */
    public boolean fitsOperatingHours(LocalTime start, int durationHours) {
        LocalTime end = start.plusHours(durationHours);
        return !start.isBefore(operatingHoursStart) && !end.isAfter(operatingHoursEnd);
    }

    public int getVenueId() { return venueId; }
    public void setVenueId(int id) { this.venueId = id; }
    public int getHostId() { return hostId; }
    public void setHostId(int hostId) { this.hostId = hostId; }
    public String getVenueName() { return venueName; }
    public void setVenueName(String n) { this.venueName = n; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public String getSector() { return sector; }
    public void setSector(String s) { this.sector = s; }
    public String getFullAddress() { return fullAddress; }
    public void setFullAddress(String a) { this.fullAddress = a; }
    public BigDecimal getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(BigDecimal p) { this.pricePerHour = p; }
    public LocalTime getOperatingHoursStart() { return operatingHoursStart; }
    public void setOperatingHoursStart(LocalTime t) { this.operatingHoursStart = t; }
    public LocalTime getOperatingHoursEnd() { return operatingHoursEnd; }
    public void setOperatingHoursEnd(LocalTime t) { this.operatingHoursEnd = t; }
    public int getCancellationWindowHours() { return cancellationWindowHours; }
    public void setCancellationWindowHours(int h) { this.cancellationWindowHours = h; }
    public Status getStatus() { return status; }
    public void setStatus(Status s) { this.status = s; }
    public double getOverallRating() { return overallRating; }
    public void setOverallRating(double r) { this.overallRating = r; }
    public String getPhotos() { return photos; }
    public void setPhotos(String p) { this.photos = p; }
    public Set<Sport> getSports() { return sports; }
    public List<Amenity> getAmenities() { return amenities; }

    @Override public String toString() {
        return venueName + " - " + sector + " (PKR " + pricePerHour + "/hr) ★" + overallRating;
    }
}
