
package com.ridehailing.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

import com.ridehailing.model.common.Money;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.ride.CancellationReason;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;

public class RideCancellationService {

    private static final int FREE_CANCELLATION_MINUTES = 2;

    public Money calculateCancellationFee(
            Ride ride,
            LocalDateTime cancellationTime,
            CancellationReason reason) {

        Objects.requireNonNull(ride);
        Objects.requireNonNull(cancellationTime);
        Objects.requireNonNull(reason);

        if (!ride.getStatus().canBeCancelled()) {
            throw new IllegalStateException(
                    "Ride cannot be cancelled");
        }

        LocalDateTime reference = reason == CancellationReason.CUSTOMER_NO_SHOW
                ? ride.getCaptainArrivedAt() : ride.getAssignedAt();
        if (reference == null) reference = ride.getRequestedAt();
        long elapsed = Duration.between(reference, cancellationTime).toMinutes();

        if (elapsed < 0) {
            throw new IllegalArgumentException(
                    "Invalid cancellation time");
        }

        if (reason == CancellationReason.NO_CAPTAIN_AVAILABLE
                || reason == CancellationReason.OTP_FAILED) {
            return Money.ZERO;
        }

        if (reason == CancellationReason.CUSTOMER_NO_SHOW) {
            if (elapsed < 5) throw new IllegalStateException("No-show fee applies only after five minutes of waiting");
            return ride.getVehicle().getType().getNoShowFee();
        }
        if (elapsed <= FREE_CANCELLATION_MINUTES) return Money.ZERO;

        return ride.getVehicle().getType().getLateCancelFee();
    }

    public void cancelRide(
            Ride ride,
            CancellationReason reason,
            LocalDateTime time) {

        Objects.requireNonNull(ride);
        Objects.requireNonNull(reason);
        Objects.requireNonNull(time);

        Money fee = calculateCancellationFee(
                ride, time, reason);

        ride.cancelRide(
                reason.name(),
                time);

        Customer customer = ride.getCustomer();
        Captain captain = ride.getCaptain();

        if (!fee.isZero()) {

            customer.addOutstandingFee(
                    new com.ridehailing.model.ride.OutstandingFee(
                            "Cancellation fee",
                            fee,
                            ride.getRideId(),
                            captain == null
                                    ? "SYSTEM"
                                    : captain.getId()));
        }
    }
}
