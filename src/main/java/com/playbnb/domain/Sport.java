package com.playbnb.domain;

/** Sport types supported by PlayBnB Islamabad. */
public enum Sport {
    FUTSAL("Futsal","Team","Indoor"),
    CRICKET("Cricket","Team","Outdoor"),
    BADMINTON("Badminton","Racquet","Indoor"),
    TENNIS("Lawn Tennis","Racquet","Outdoor"),
    PADEL("Padel","Racquet","Outdoor"),
    BASKETBALL("Basketball","Team","Outdoor");

    private final String sportName;
    private final String category;
    private final String courtType;

    Sport(String n, String c, String t) { this.sportName = n; this.category = c; this.courtType = t; }
    public String getSportName() { return sportName; }
    public String getCategory()  { return category;  }
    public String getCourtType() { return courtType; }

    @Override public String toString() { return sportName; }
}
