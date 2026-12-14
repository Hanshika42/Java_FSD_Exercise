package com.ridehailing.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import com.ridehailing.exception.InvalidOtpException;
import com.ridehailing.model.ride.CancellationReason;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.ride.RideStatus;

/** Deterministic OTP verification. Three incorrect attempts cancel the ride without a fee. */
public final class RideOtpService {
    private final Random random;
    private final Map<String, String> codes = new HashMap<>();
    private final Map<String, Integer> attempts = new HashMap<>();
    private final RideCancellationService cancellations;

    public RideOtpService(long seed, RideCancellationService cancellations) {
        this.random = new Random(seed);
        this.cancellations = java.util.Objects.requireNonNull(cancellations);
    }

    /** The code is returned to the caller representing the customer's private SMS. */
    public String issueToCustomer(Ride ride) {
        if (ride == null || ride.getStatus() != RideStatus.CAPTAIN_ARRIVED)
            throw new IllegalStateException("OTP is issued after captain arrival");
        String code = String.format("%06d", random.nextInt(1_000_000));
        codes.put(ride.getRideId(), code);
        attempts.put(ride.getRideId(), 0);
        return code;
    }

    public void verify(Ride ride, String entered, java.time.LocalDateTime time) throws InvalidOtpException {
        String expected = codes.get(ride.getRideId());
        if (expected == null) throw new IllegalStateException("No OTP issued for this ride");
        if (expected.equals(entered)) {
            ride.startRide();
            codes.remove(ride.getRideId());
            return;
        }
        int used = attempts.merge(ride.getRideId(), 1, Integer::sum);
        int left = 3 - used;
        if (left == 0) {
            cancellations.cancelRide(ride, CancellationReason.OTP_FAILED, time);
            codes.remove(ride.getRideId());
            throw new InvalidOtpException(0);
        }
        throw new InvalidOtpException(left);
    }
}
