package com.ridehailing.app;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.ridehailing.model.common.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.ride.FareReceipt;
import com.ridehailing.service.FareService;
import com.ridehailing.time.SimulatedClock;

/** Application entry point: fare estimates, worked receipt, and all twelve scenarios. */
public final class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("====================================================");
        System.out.println("             CHENNAI RIDE APP - SIMULATED DAY");
        System.out.println("====================================================");
        SimulatedClock clock = new SimulatedClock(LocalDateTime.of(2026, 12, 14, 8, 30));
        FareService fares = new FareService();
        Location pickup = ChennaiPlaces.EGMORE, drop = ChennaiPlaces.TAMBARAM;
        double distance = pickup.distanceTo(drop);
        System.out.println("Clock starts: " + clock.now());
        ChennaiSeedData seed = new ChennaiSeedData(clock.now());
        System.out.println("Seed data: " + seed.customers().size() + " customers, " + seed.captains().size() + " captains (2 per vehicle type)");
        System.out.printf("Route: %s -> %s (%.2f km)%n", pickup.getName(), drop.getName(), distance);
        clock.advanceMinutes(40);
        System.out.println("\n1. FARE ESTIMATES - " + clock.now().toLocalTime());
        Vehicle[] vehicles = {
            new Bike("TN-09-AA-1001", "Commuter"), new Auto("TN-09-AA-1002", "Auto Rickshaw"),
            new CabEconomy("TN-09-AA-1003", "Sedan"), new CabPremium("TN-09-AA-1004", "Premium SUV")
        };
        for (Vehicle v : vehicles) {
            long mins = v.travelMinutes(distance, true, true);
            double surge = fares.calculateSurgeMultiplier(true, false, 2, 3);
            System.out.println(fares.estimateFare(v, distance, mins, BigDecimal.valueOf(surge)));
        }
        System.out.println("\n2. FARE RECEIPT WORKED EXAMPLE 1");
        FareReceipt receipt = fares.calculateReceipt(vehicles[2], 10, 25, BigDecimal.ONE, 0,
                LocalDateTime.of(2026,12,14,14,0), null, Money.ZERO);
        System.out.println(receipt);
        new ScenarioRunner().run();
        System.out.println("\nALL 12 SCENARIOS PASSED.");
        System.out.println("====================================================");
    }
}
