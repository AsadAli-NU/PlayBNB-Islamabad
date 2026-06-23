package com.playbnb.app;

import com.playbnb.db.*;
import com.playbnb.service.*;

/** Service Locator (Singleton) – wires DAOs and services for the UI layer. */
public final class AppContext {
    private static AppContext instance;

    private final UserDao userDao = new UserDao();
    private final VenueDao venueDao = new VenueDao();
    private final TimeSlotDao timeSlotDao = new TimeSlotDao();
    private final BookingDao bookingDao = new BookingDao();
    private final ReviewDao reviewDao = new ReviewDao();
    private final NotificationDao notificationDao = new NotificationDao();

    private final NotificationService notificationService = new NotificationService(notificationDao);
    private final AuthService authService = new AuthService(userDao);
    private final VenueService venueService = new VenueService(venueDao, timeSlotDao);
    private final BookingService bookingService = new BookingService(bookingDao, timeSlotDao, venueDao, userDao, notificationService);
    private final ReviewService reviewService = new ReviewService(reviewDao, venueDao, bookingDao, notificationService);
    private final ProfileService profileService = new ProfileService(userDao);
    private final AdminService adminService = new AdminService(userDao, venueDao);

    private AppContext() {}

    public static synchronized AppContext get() {
        if (instance == null) instance = new AppContext();
        return instance;
    }

    public AuthService auth()             { return authService; }
    public VenueService venues()          { return venueService; }
    public BookingService bookings()      { return bookingService; }
    public ReviewService reviews()        { return reviewService; }
    public ProfileService profiles()      { return profileService; }
    public NotificationService notify_()  { return notificationService; }
    public AdminService admin()           { return adminService; }
}
