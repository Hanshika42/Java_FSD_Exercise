package com.ridehailing.app;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.ridehailing.model.common.ChennaiPlaces;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;
import com.ridehailing.model.vehicle.*;

/** Required deterministic in-memory seed world: four customers and two captains per vehicle type. */
public final class ChennaiSeedData {
    private final List<Customer> customers;
    private final List<Captain> captains;

    public ChennaiSeedData(LocalDateTime now) throws Exception {
        customers = List.of(
                new Customer("Arun", "+91 90000 01001", ChennaiPlaces.EGMORE, "arun@upi"),
                new Customer("Bala", "+91 90000 01002", ChennaiPlaces.T_NAGAR, "bala@upi"),
                new Customer("Charu", "+91 90000 01003", ChennaiPlaces.KOYAMBEDU, "charu@upi"),
                new Customer("Deepa", "+91 90000 01004", ChennaiPlaces.CHROMEPET, "deepa@upi"));
        List<Captain> list = new ArrayList<>();
        Vehicle[] vehicles = {
                new Bike("TN-09-BA-3001", "Bike 1"), new Bike("TN-09-BA-3002", "Bike 2"),
                new Auto("TN-09-BA-3003", "Auto 1"), new Auto("TN-09-BA-3004", "Auto 2"),
                new CabEconomy("TN-09-BA-3005", "Economy 1"), new CabEconomy("TN-09-BA-3006", "Economy 2"),
                new CabPremium("TN-09-BA-3007", "Premium 1"), new CabPremium("TN-09-BA-3008", "Premium 2")};
        Location[] locations = {ChennaiPlaces.EGMORE, ChennaiPlaces.T_NAGAR, ChennaiPlaces.KOYAMBEDU,
                ChennaiPlaces.CHENNAI_CENTRAL, ChennaiPlaces.CHROMEPET, ChennaiPlaces.CHENNAI_AIRPORT,
                ChennaiPlaces.PERUNGUDI, ChennaiPlaces.SHOLINGANALLUR};
        for (int i = 0; i < vehicles.length; i++) {
            double preferred = i == 2 ? 4.0 : 60.0;
            Money dues = i == 5 ? Money.of(750) : Money.ZERO;
            Captain captain = new Captain("Seed Captain " + (i + 1), "+91 98888 " + String.format("%05d", i + 1),
                    locations[i], vehicles[i], preferred, 0, 0, dues);
            if (i != 7) {
                captain.verifyKyc();
                captain.goOnline(locations[i], now);
            }
            list.add(captain);
        }
        captains = List.copyOf(list);
    }

    public List<Customer> customers() { return customers; }
    public List<Captain> captains() { return captains; }
}
