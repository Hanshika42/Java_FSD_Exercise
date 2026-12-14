package com.ridehailing.app;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.ridehailing.exception.InvalidOtpException;
import com.ridehailing.model.common.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.service.*;

/** Executes deterministic, stateful demonstrations of the assignment's twelve day-in-the-life cases. */
public final class ScenarioRunner {
    private final LocalDateTime start = LocalDateTime.of(2026, 12, 14, 8, 30);
    private final FareService fares = new FareService();
    private final RideCancellationService cancellations = new RideCancellationService();
    private final List<String> results = new ArrayList<>();
    private int passed;

    private Customer customer(String name, int suffix) {
        return new Customer(name, "+91 90000 " + String.format("%05d", suffix), ChennaiPlaces.EGMORE, "user"+suffix+"@upi");
    }
    private Captain captain(String name, Vehicle vehicle, Location at, double maxKm, Money dues) throws Exception {
        Captain c = new Captain(name, "+91 98888 " + String.format("%05d", (int)(Math.abs(name.hashCode())%99999)), at, vehicle, maxKm, 0, 0, dues);
        c.verifyKyc(); c.goOnline(at, start); return c;
    }
    private Ride ride(String id, Customer customer, Vehicle vehicle, Location from, Location to, LocalDateTime time) {
        return new Ride(id, customer, vehicle, from, to, 1, from.distanceTo(to), Money.of(250), time);
    }
    private void assertCase(int n, String label, boolean condition, String detail) {
        if (!condition) throw new IllegalStateException("Scenario " + n + " failed: " + label);
        passed++; String line = "[PASS] Scenario " + n + ": " + label + " — " + detail; results.add(line); System.out.println(line);
    }
    private void assign(Ride r, Captain c, LocalDateTime at) throws Exception {
        c.acceptRide(r.getRideId(), at); r.assignCaptain(c); c.reachPickup(r.getPickup()); r.markCaptainArrived(at.plusMinutes(1));
    }
    private void start(Ride r) { r.startRide(); }

    public void run() throws Exception {
        System.out.println("\n================ 12 INTEGRATED DAY SCENARIOS ================");
        Vehicle cab1 = new CabEconomy("TN-09-AA-2001", "Sedan");
        Customer c1 = customer("Arun", 1); c1.topUpWallet(Money.of(1000));
        Captain cap1 = new Captain("Captain One", "+91 98888 00001", ChennaiPlaces.EGMORE, cab1, 50, 5, 15, Money.ZERO);
        cap1.verifyKyc(); cap1.goOnline(ChennaiPlaces.EGMORE, start);
        Ride r1 = ride("R-001", c1, cab1, ChennaiPlaces.EGMORE, ChennaiPlaces.TAMBARAM, start.plusMinutes(40));
        assign(r1, cap1, r1.getRequestedAt()); start(r1); r1.markPaymentPending();
        Money paid1 = Money.of("238.88"); new WalletPayment(c1).pay(paid1); r1.completeRide(paid1, r1.getRequestedAt().plusMinutes(80));
        cap1.finishRide(ChennaiPlaces.TAMBARAM, r1.getCompletedAt()); c1.addRideToHistory(r1);
        assertCase(1,"Happy path and wallet payment",r1.isCompleted() && c1.getWalletBalance().equals(Money.of("761.12")),"wallet debited and ride completed");

        Vehicle auto2 = new Auto("TN-09-AA-2002","Auto");
        Captain shortTrip = captain("Short Trip Captain", auto2, ChennaiPlaces.EGMORE, 5, Money.ZERO);
        Captain next = captain("Next Captain", new Auto("TN-09-AA-2003","Auto"), ChennaiPlaces.T_NAGAR, 40, Money.ZERO);
        Captain dispatched = new CaptainDispatchService(new RideMatchingService(),3).dispatch(List.of(shortTrip,next),VehicleType.AUTO,ChennaiPlaces.EGMORE,1,ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM),false,"R-002",start);
        boolean skipped = dispatched.equals(next) && shortTrip.getOffersRejected()==1;
        assertCase(2,"Long-trip rejection and next-captain acceptance",skipped && next.isOnRide(),"nearest short-trip captain rejected; next captain accepted within three-rejection limit");

        Customer c3=customer("Bala",3); Ride r3=ride("R-003",c3,new Auto("TN-09-AA-2004","Auto"),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,start);
        Captain cap3=captain("Captain Three",new Auto("TN-09-AA-2005","Auto"),ChennaiPlaces.EGMORE,50,Money.ZERO); assign(r3,cap3,start);
        cancellations.cancelRide(r3,CancellationReason.CUSTOMER_CHANGED_PLANS,start.plusMinutes(4));
        OutstandingFeeService feeService=new OutstandingFeeService();
        Money carried=feeService.amountToCarryForward(c3);
        boolean includedInNextReceipt=fares.calculateReceipt(r3.getVehicle(),8,20,BigDecimal.ONE,0,start.plusHours(2),null,carried).getPreviousFees().equals(carried);
        OutstandingFeeService.Settlement feeSettlement=feeService.settleAfterSuccessfulPayment(c3,java.util.Map.of(cap3.getId(),cap3));
        assertCase(3,"Late cancellation fee carried to next paid ride",r3.isCancelled() && carried.equals(VehicleType.AUTO.getLateCancelFee()) && includedInNextReceipt && feeSettlement.total().equals(carried) && feeSettlement.beneficiaryAmounts().containsKey(cap3.getId()) && c3.getOutstandingFeeTotal().isZero(),"fee included in next receipt, settled to original captain, then cleared");

        Customer c4=customer("Charu",4); Ride r4=ride("R-004",c4,new Auto("TN-09-AA-2006","Auto"),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,start);
        Captain cap4=captain("Captain Four",new Auto("TN-09-AA-2007","Auto"),ChennaiPlaces.EGMORE,50,Money.ZERO); assign(r4,cap4,start);
        cancellations.cancelRide(r4,CancellationReason.CUSTOMER_NO_SHOW,start.plusMinutes(6));
        assertCase(4,"Five-minute customer no-show",r4.isCancelled() && c4.getOutstandingFeeTotal().equals(VehicleType.AUTO.getNoShowFee()),"no-show fee recorded after waiting window");

        Customer c5=customer("Deepa",5); Ride r5=ride("R-005",c5,new Auto("TN-09-AA-2008","Auto"),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,start);
        Captain cap5=captain("Captain Five",new Auto("TN-09-AA-2009","Auto"),ChennaiPlaces.EGMORE,50,Money.ZERO); assign(r5,cap5,start); RideOtpService otp5=new RideOtpService(5,cancellations); String code5=otp5.issueToCustomer(r5);
        int attempts=0; for(int i=0;i<2;i++){try{otp5.verify(r5,"000000",start.plusMinutes(i));}catch(InvalidOtpException e){attempts++;}}
        otp5.verify(r5,code5,start.plusMinutes(3)); assertCase(5,"Two wrong OTP attempts then success",attempts==2 && r5.getStatus()==RideStatus.IN_PROGRESS,"third entry matched customer OTP");

        Customer c6=customer("Ezhil",6); Ride r6=ride("R-006",c6,new Auto("TN-09-AA-2010","Auto"),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,start);
        Captain cap6=captain("Captain Six",new Auto("TN-09-AA-2011","Auto"),ChennaiPlaces.EGMORE,50,Money.ZERO); assign(r6,cap6,start); RideOtpService otp6=new RideOtpService(6,cancellations); otp6.issueToCustomer(r6);
        for(int i=0;i<3;i++){try{otp6.verify(r6,"999999",start.plusMinutes(i));}catch(InvalidOtpException ignored){}}
        assertCase(6,"Three wrong OTP attempts auto-cancel",r6.isCancelled() && c6.getOutstandingFeeTotal().isZero(),"ride cancelled without customer fee");

        Customer c7=customer("Farah",7); Ride r7=ride("R-007",c7,new CabEconomy("TN-09-AA-2012","Sedan"),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,start);
        Captain cap7=captain("Captain Seven",new CabEconomy("TN-09-AA-2013","Sedan"),ChennaiPlaces.EGMORE,50,Money.ZERO); assign(r7,cap7,start); start(r7);
        TripRouteService route7=new TripRouteService(); route7.begin(r7); route7.changeDestination(r7,ChennaiPlaces.CHROMEPET);
        boolean twiceRejected=false; try{route7.changeDestination(r7,ChennaiPlaces.T_NAGAR);}catch(IllegalStateException e){twiceRejected=true;}
        assertCase(7,"One destination change",twiceRejected && route7.destination(r7).equals(ChennaiPlaces.CHROMEPET),"second destination change rejected");

        Customer c8=customer("Gokul",8); Ride r8=ride("R-008",c8,new CabEconomy("TN-09-AA-2014","Sedan"),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,start);
        Captain cap8=captain("Captain Eight",new CabEconomy("TN-09-AA-2015","Sedan"),ChennaiPlaces.EGMORE,50,Money.ZERO); assign(r8,cap8,start); start(r8);
        double planned8=r8.getDistanceKm(); TripRouteService route8=new TripRouteService(); route8.begin(r8); Location halfway=ChennaiPlaces.EGMORE.pointTowards(ChennaiPlaces.TAMBARAM,0.5,"Mid-route"); double actual=route8.endEarly(r8,halfway);
        assertCase(8,"End trip early",actual>0 && actual<planned8,String.format("actual route %.2f km replaces planned %.2f km",actual,planned8));

        Customer c9=customer("Hari",9); Ride r9=ride("R-009",c9,new Auto("TN-09-AA-2016","Auto"),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,start);
        Captain cap9=captain("Captain Nine",new Auto("TN-09-AA-2017","Auto"),ChennaiPlaces.EGMORE,50,Money.ZERO); assign(r9,cap9,start); start(r9); r9.markPaymentPending();
        PaymentStatus failed=new UpiPayment(9,true).pay(Money.of(180)); boolean bookingBlocked=false;
        try { new RideService(new FareCalculator(),new RideMatchingService()).requestRide(c9,ChennaiPlaces.EGMORE,ChennaiPlaces.T_NAGAR,VehicleType.AUTO,1,List.of()); }
        catch (IllegalStateException expected) { bookingBlocked=true; }
        PaymentStatus retry=new CashPayment().pay(Money.of(180));
        if(retry==PaymentStatus.SUCCESS) r9.completeRide(Money.of(180),start.plusMinutes(70));
        assertCase(9,"UPI outage and cash retry",failed==PaymentStatus.PENDING && bookingBlocked && !c9.hasPendingPayment() && retry==PaymentStatus.SUCCESS && r9.isCompleted(),"pending payment blocks new booking; cash retry clears lock and completes ride");

        Captain debtCaptain=captain("Captain Debt",new Auto("TN-09-AA-2018","Auto"),ChennaiPlaces.EGMORE,50,Money.of(650));
        RideMatchingService duesMatching=new RideMatchingService();
        boolean blocked=debtCaptain.isBlockedForCashRides() && duesMatching.findEligibleCaptains(List.of(debtCaptain),VehicleType.AUTO,ChennaiPlaces.EGMORE,1,2.0,true).isEmpty();
        debtCaptain.settleDues();
        boolean restored=!debtCaptain.isBlockedForCashRides() && duesMatching.findEligibleCaptains(List.of(debtCaptain),VehicleType.AUTO,ChennaiPlaces.EGMORE,1,2.0,true).size()==1;
        assertCase(10,"Cash dues threshold",blocked && restored,"₹650 dues excludes captain from cash matching; settlement restores eligibility");

        Customer c11=customer("Indu",11);
        CouponService couponService=new CouponService();
        couponService.addCoupon(new com.ridehailing.model.discount.Coupon("FIRSTRIDE",com.ridehailing.model.discount.DiscountType.FLAT,Money.of(50),Money.of(50),Money.of(100),start.plusDays(1)));
        Money couponDiscount=couponService.applyCoupon(c11,"FIRSTRIDE",Money.of("194.52"),start.withHour(23).withMinute(30));
        FareReceipt night=fares.calculateReceipt(new Auto("TN-09-AA-2019","Auto"),8,20,new BigDecimal("1.2"),6,start.withHour(23).withMinute(30),"FIRSTRIDE",Money.of(25));
        assertCase(11,"Night ride and FIRSTRIDE coupon",night.getNightCharge().isGreaterThan(Money.ZERO) && night.getCouponDiscount().equals(Money.of(50)) && couponDiscount.equals(Money.of(50)) && c11.hasUsedCoupon("FIRSTRIDE"),"night surcharge, ₹50 discount and one-time coupon usage applied");

        RatingService ratings=new RatingService();
        ratings.rateCompletedRide(r1,cap1,c1,3,"Service feedback");
        ratings.rateCompletedRide(r9,cap9,c9,4,"Service feedback");
        boolean duplicateRejected=false; try { ratings.rateCompletedRide(r1,cap1,c1,3,"Duplicate"); } catch (IllegalStateException expected) { duplicateRejected=true; }
        EarningsService ledger=new EarningsService(); ledger.record(cap1,Money.of("227.50"),false); ledger.record(cap9,Money.of(180),true);
        assertCase(12,"Ratings and balanced earnings report",cap1.isFlagged() && ledger.isBalanced() && ratings.getRatingCount()==2 && duplicateRejected && ratings.flaggedCaptains(List.of(cap1,cap9)).contains(cap1),"completed-ride rating, duplicate prevention, flagging and ledger reconciliation");
        System.out.println("\nEND-OF-DAY EARNINGS");
        System.out.println("Customer payments: " + ledger.totalCustomerPaid());
        for (var entry : ledger.report().entrySet()) {
            EarningsService.DayEarnings day = entry.getValue();
            System.out.println(entry.getKey() + " | customer paid=" + day.customerPaid()
                    + " | captain net=" + day.captainEarnings() + " | commission=" + day.commission()
                    + " | GST=" + day.gst() + " | cash=" + day.cash() + " | digital=" + day.digital());
        }
        System.out.println("Leaderboard: " + ratings.leaderboard(List.of(cap1,cap9)).stream()
                .map(c -> c.getName() + " (" + String.format("%.2f",c.getAverageRating()) + ")").toList());
        System.out.println("Flagged captains: " + ratings.flaggedCaptains(List.of(cap1,cap9)).stream().map(Captain::getName).toList());
        System.out.println("Books balanced: " + (ledger.isBalanced() ? "YES" : "NO"));

        System.out.println("--------------------------------------------------------------");
        System.out.println("SCENARIOS PASSED: " + passed + "/12");
        if (passed != 12) throw new IllegalStateException("Not all scenarios passed");
    }
}
