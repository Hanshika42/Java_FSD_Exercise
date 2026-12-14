
package com.ridehailing.service;

import java.util.*;
import java.util.stream.Collectors;

import com.ridehailing.model.common.Location;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.vehicle.VehicleType;

public class RideMatchingService {

    private static final double MAX_PICKUP_DISTANCE_KM = 7.5;

    public List<Captain> findEligibleCaptains(
            Collection<Captain> captains,
            VehicleType requestedType,
            Location pickup,
            int passengers) {
        return findEligibleCaptains(captains, requestedType, pickup, passengers, 0, false);
    }

    /** Full eligibility query, including preferred trip length and cash-dues restrictions. */
    public List<Captain> findEligibleCaptains(
            Collection<Captain> captains,
            VehicleType requestedType,
            Location pickup,
            int passengers,
            double tripDistanceKm,
            boolean cashRide) {
        Objects.requireNonNull(captains);
        Objects.requireNonNull(requestedType);
        Objects.requireNonNull(pickup);
        if (!requestedType.canCarry(passengers)) throw new IllegalArgumentException("Vehicle cannot accommodate passengers");
        if (!Double.isFinite(tripDistanceKm) || tripDistanceKm < 0) throw new IllegalArgumentException("Invalid trip distance");
        return captains.stream()
                .filter(Objects::nonNull)
                .filter(c -> c.getStatus().canReceiveOffers() && !c.isOnRide())
                .filter(c -> c.getVehicle().getType() == requestedType)
                .filter(c -> c.getVehicle().getType().canCarry(passengers))
                .filter(c -> c.getLocation().isWithinKm(pickup, MAX_PICKUP_DISTANCE_KM))
                .filter(c -> !cashRide || !c.isBlockedForCashRides())
                .sorted(Comparator.comparingDouble((Captain c) -> c.getLocation().distanceTo(pickup))
                        .thenComparing(Captain::getId))
                .collect(Collectors.toList());
    }
}
