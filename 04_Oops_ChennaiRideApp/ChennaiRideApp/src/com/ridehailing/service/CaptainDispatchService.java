package com.ridehailing.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import com.ridehailing.exception.CaptainBusyException;
import com.ridehailing.exception.NoCaptainAvailableException;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.vehicle.VehicleType;

/** Nearest-first offer dispatch with preferred-distance rejection and a hard rejection limit. */
public final class CaptainDispatchService {
    private final RideMatchingService matching;
    private final int maxRejections;
    public CaptainDispatchService(RideMatchingService matching, int maxRejections) {
        if (matching == null || maxRejections < 0) throw new IllegalArgumentException("Invalid dispatch configuration");
        this.matching = matching; this.maxRejections = maxRejections;
    }
    public Captain dispatch(Collection<Captain> captains, VehicleType type, Location pickup,
                            int passengers, double tripDistanceKm, boolean cashRide,
                            String rideId, LocalDateTime at) throws NoCaptainAvailableException, CaptainBusyException {
        List<Captain> candidates = matching.findEligibleCaptains(captains, type, pickup, passengers, tripDistanceKm, cashRide);
        int rejected = 0;
        for (Captain captain : candidates) {
            captain.recordOffer();
            if (tripDistanceKm > captain.getMaxPreferredTripKm()) {
                captain.rejectOffer();
                if (++rejected >= maxRejections) break;
                continue;
            }
            captain.acceptRide(rideId, at);
            return captain;
        }
        throw new NoCaptainAvailableException("No captain accepted the ride");
    }
}
