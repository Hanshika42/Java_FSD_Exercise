package com.ridehailing.service;

import java.util.HashMap;
import java.util.Map;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.ride.RideStatus;

/** Tracks a ride's one permitted destination change and its actual travelled route. */
public final class TripRouteService {
    private final Map<String, Location> destinations = new HashMap<>();
    private final Map<String, Integer> changes = new HashMap<>();
    private final Map<String, Double> travelled = new HashMap<>();

    public void begin(Ride ride) {
        if (ride.getStatus() != RideStatus.IN_PROGRESS) throw new IllegalStateException("Ride must be in progress");
        destinations.put(ride.getRideId(), ride.getDestination());
        travelled.put(ride.getRideId(), ride.getDistanceKm());
        changes.put(ride.getRideId(), 0);
    }

    public void changeDestination(Ride ride, Location newDestination) {
        requireActive(ride);
        if (changes.getOrDefault(ride.getRideId(), 0) >= 1) throw new IllegalStateException("Destination can only be changed once");
        if (newDestination == null) throw new IllegalArgumentException("Destination required");
        ride.changeDestination(newDestination);
        destinations.put(ride.getRideId(), newDestination);
        travelled.put(ride.getRideId(), ride.getDistanceKm());
        changes.put(ride.getRideId(), 1);
    }

    public double endEarly(Ride ride, Location currentLocation) {
        requireActive(ride);
        if (currentLocation == null) throw new IllegalArgumentException("Current location required");
        double actual = ride.getPickup().distanceTo(currentLocation);
        if (actual <= 0 || actual > ride.getPickup().distanceTo(destinations.get(ride.getRideId())) + 0.5)
            throw new IllegalArgumentException("Current location is outside the active route");
        ride.endTripEarly(currentLocation);
        actual = ride.getDistanceKm();
        travelled.put(ride.getRideId(), actual);
        destinations.put(ride.getRideId(), currentLocation);
        return actual;
    }

    public double actualDistanceKm(Ride ride) { return travelled.getOrDefault(ride.getRideId(), ride.getDistanceKm()); }
    public Location destination(Ride ride) { return destinations.getOrDefault(ride.getRideId(), ride.getDestination()); }
    private void requireActive(Ride ride) { if (ride == null || ride.getStatus() != RideStatus.IN_PROGRESS || !destinations.containsKey(ride.getRideId())) throw new IllegalStateException("No active tracked trip"); }
}
