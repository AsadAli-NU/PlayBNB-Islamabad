package com.playbnb.service;

import com.playbnb.db.UserDao;
import com.playbnb.db.VenueDao;
import com.playbnb.domain.User;
import com.playbnb.domain.Venue;

import java.util.List;

/** Admin-side controller (UC: manage users & venues, beyond the 12 player/host UCs). */
public class AdminService {
    private final UserDao userDao;
    private final VenueDao venueDao;

    public AdminService(UserDao u, VenueDao v) { this.userDao = u; this.venueDao = v; }

    public List<User>  allUsers()  { return userDao.findAll(); }
    public List<Venue> allVenues() { return venueDao.findAll(); }

    public void setUserLocked(User u, boolean locked) { userDao.setLocked(u.getUserId(), locked); }

    public void setVenueStatus(Venue v, Venue.Status s) {
        v.setStatus(s);
        venueDao.update(v);
    }
}
