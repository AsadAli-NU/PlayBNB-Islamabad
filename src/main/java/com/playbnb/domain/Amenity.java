package com.playbnb.domain;

public class Amenity {
    private String amenityName;
    private boolean isAvailable;

    public Amenity() {}
    public Amenity(String name, boolean available) {
        this.amenityName = name;
        this.isAvailable = available;
    }
    public String getAmenityName() { return amenityName; }
    public void setAmenityName(String n) { this.amenityName = n; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean a) { this.isAvailable = a; }

    @Override public String toString() {
        return amenityName + (isAvailable ? "" : " (N/A)");
    }
}
