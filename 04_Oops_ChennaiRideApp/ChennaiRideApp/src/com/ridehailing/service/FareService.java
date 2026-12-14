package com.ridehailing.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.ride.FareEstimate;
import com.ridehailing.model.ride.FareReceipt;
import com.ridehailing.model.vehicle.Vehicle;

/** Fare calculations use Money/BigDecimal for every rupee amount. */
public class FareService {
    public double calculateSurgeMultiplier(boolean peakHour, boolean hotspot, int openRequests, int freeCaptains) {
        if (openRequests < 0 || freeCaptains < 0) throw new IllegalArgumentException("Demand and supply cannot be negative");
        BigDecimal surge = BigDecimal.ONE;
        if (peakHour) { surge = surge.add(new BigDecimal("0.1")); if (hotspot) surge = surge.add(new BigDecimal("0.3")); }
        int demand = openRequests + 1;
        if (freeCaptains == 0) surge = surge.add(new BigDecimal("0.5"));
        else if (demand > freeCaptains) surge = surge.add(new BigDecimal("0.25").multiply(BigDecimal.valueOf(demand-freeCaptains)).divide(BigDecimal.valueOf(freeCaptains), 8, RoundingMode.HALF_UP));
        surge = surge.setScale(1, RoundingMode.HALF_UP).min(new BigDecimal("2.0"));
        return surge.doubleValue();
    }
    public FareEstimate estimateFare(Vehicle vehicle, double distanceKm, long minutes, BigDecimal surge) {
        Objects.requireNonNull(vehicle); Objects.requireNonNull(surge);
        double multiplier = surge.doubleValue();
        Money base = vehicle.calculateBaseFare(distanceKm, minutes);
        Money estimate = Money.of(base.getAmount().multiply(surge).setScale(2, RoundingMode.HALF_UP));
        return new FareEstimate(vehicle.getType(), distanceKm, minutes, multiplier, estimate);
    }
    public FareReceipt calculateReceipt(Vehicle vehicle, double distanceKm, long minutes, BigDecimal surge,
            long waitingMinutes, LocalDateTime tripStart, String couponCode, Money previousFees) {
        Objects.requireNonNull(vehicle); Objects.requireNonNull(surge); Objects.requireNonNull(tripStart); Objects.requireNonNull(previousFees);
        Money base = vehicle.calculateBaseFare(distanceKm, minutes);
        Money waiting = Money.of(Math.max(0, waitingMinutes - 3));
        Money surgeCharge = Money.of(base.getAmount().multiply(surge.subtract(BigDecimal.ONE)).setScale(2, RoundingMode.HALF_UP));
        boolean night = tripStart.getHour() >= 23 || tripStart.getHour() < 5;
        Money nightCharge = night ? base.plus(surgeCharge).percent(20) : Money.ZERO;
        Money tripFare = base.plus(waiting).plus(surgeCharge).plus(nightCharge);
        Money discount = Money.ZERO;
        if ("FIRSTRIDE".equalsIgnoreCase(couponCode) && !tripFare.isLessThan(Money.of(100))) {
            Money maxDiscount = tripFare.minus(vehicle.minimumFare());
            discount = Money.of(50).min(maxDiscount);
        }
        return new FareReceipt(base, waiting, surgeCharge, nightCharge, discount, previousFees, couponCode);
    }
}
