
package com.ridehailing.service;

import java.time.LocalDateTime;
import java.util.*;

import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;
import com.ridehailing.exception.CaptainBusyException;
import com.ridehailing.model.vehicle.VehicleType;

public class RideService {

    private static int nextRideId = 10001;

    private final Map<String, Ride> rides =
            new LinkedHashMap<>();

    private final FareCalculator fareCalculator;
    private final RideMatchingService matchingService;
    private final CaptainDispatchService dispatchService;

    public RideService(
            FareCalculator fareCalculator,
            RideMatchingService matchingService) {

        this.fareCalculator =
                Objects.requireNonNull(fareCalculator);

        this.matchingService = Objects.requireNonNull(matchingService);
        this.dispatchService = new CaptainDispatchService(matchingService, 3);
    }

    // Request a new ride
    public Ride requestRide(
            Customer customer, Location pickup, Location destination,
            VehicleType vehicleType, int passengers, Collection<Captain> captains)
            throws CaptainBusyException {
        return requestRide(customer, pickup, destination, vehicleType, passengers,
                captains, false, LocalDateTime.now());
    }

    /** Deterministic booking entry point with payment type and simulated request time. */
    public Ride requestRide(
            Customer customer, Location pickup, Location destination,
            VehicleType vehicleType, int passengers, Collection<Captain> captains,
            boolean cashRide, LocalDateTime requestTime)
            throws CaptainBusyException {

        Objects.requireNonNull(customer);
        Objects.requireNonNull(pickup);
        Objects.requireNonNull(destination);
        Objects.requireNonNull(vehicleType);
        Objects.requireNonNull(captains);
        Objects.requireNonNull(requestTime);
        if (!com.ridehailing.model.common.ServiceArea.isValidTrip(pickup, destination))
            throw new IllegalArgumentException("Pickup and destination must be inside Chennai service area");
        if (customer.hasPendingPayment()) throw new IllegalStateException("Complete or retry the pending payment before booking another ride");

        if (!vehicleType.canCarry(passengers)) {
            throw new IllegalArgumentException(
                    "Invalid passenger count");
        }

        double distance =
                pickup.distanceTo(destination);

        if (distance <= 0) {
            throw new IllegalArgumentException(
                    "Pickup and destination must differ");
        }

        // Dispatch nearest-first; captains may reject trips beyond their preferred distance.
        Captain captain;
        try {
            captain = dispatchService.dispatch(captains, vehicleType, pickup, passengers,
                    distance, cashRide, "PENDING-RIDE", requestTime);
        } catch (com.ridehailing.exception.NoCaptainAvailableException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }

        // Generate ride ID
        String rideId =
                "RIDE-" + nextRideId++;

        // Calculate estimated fare
        Money estimatedFare =
                fareCalculator.calculateFare(
                        captain.getVehicle(),
                        pickup,
                        destination,
                        false,
                        false);

        // Create ride
        Ride ride = new Ride(
                rideId,
                customer,
                captain.getVehicle(),
                pickup,
                destination,
                passengers,
                distance,
                estimatedFare,
                requestTime);

        // Captain was accepted by the dispatch service; assign the ride now.
        // Assign captain to ride
        ride.assignCaptain(captain);

        // Store ride
        rides.put(rideId, ride);

        // Add ride to customer history
        customer.addRideToHistory(ride);

        return ride;
    }

    // Find ride by ID
    public Ride getRide(String rideId) {

        Ride ride = rides.get(rideId);

        if (ride == null) {
            throw new IllegalArgumentException(
                    "Ride not found: " + rideId);
        }

        return ride;
    }

    // Get all rides
    public Collection<Ride> getAllRides() {

        return Collections.unmodifiableCollection(
                rides.values());
    }

    // Get active rides
    public List<Ride> getActiveRides() {

        return rides.values()
                .stream()
                .filter(Ride::isActive)
                .toList();
    }

    // Get rides belonging to a customer
    public List<Ride> getCustomerRides(
            Customer customer) {

        Objects.requireNonNull(customer);

        return rides.values()
                .stream()
                .filter(ride ->
                        ride.getCustomer().equals(customer))
                .toList();
    }

    // Get rides assigned to a captain
    public List<Ride> getCaptainRides(
            Captain captain) {

        Objects.requireNonNull(captain);

        return rides.values()
                .stream()
                .filter(ride ->
                        captain.equals(ride.getCaptain()))
                .toList();
    }

    // Get total number of rides
    public int getRideCount() {
        return rides.size();
    }
}
