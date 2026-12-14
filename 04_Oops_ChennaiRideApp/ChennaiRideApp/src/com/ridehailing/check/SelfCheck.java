package com.ridehailing.check;
import java.math.BigDecimal; import java.time.LocalDateTime; import com.ridehailing.model.common.*; import com.ridehailing.model.vehicle.*; import com.ridehailing.model.ride.*; import com.ridehailing.service.*; import com.ridehailing.model.payment.*; import com.ridehailing.model.user.*; import com.ridehailing.notification.*; import java.lang.reflect.Modifier;
/** Dependency-free repeatable checks; run with java -cp out com.ridehailing.check.SelfCheck. */
public final class SelfCheck {
 private static int pass,fail; private static void check(String n,boolean ok){if(ok){pass++;System.out.println("[PASS] "+n);}else{fail++;System.out.println("[FAIL] "+n);}}
 private static boolean throwsType(Class<? extends Throwable> type,Runnable r){try{r.run();return false;}catch(Throwable t){return type.isInstance(t);}}
 private static boolean walletFails(WalletPayment p){try{p.pay(Money.of(100));return false;}catch(com.ridehailing.model.user.InsufficientWalletBalanceException e){return true;}}
 public static void main(String[] args) throws Exception {System.out.println("CHENNAI RIDE APP SELF-CHECK");
  check("Money rounds HALF_UP",Money.of("10.005").equals(Money.of("10.01")));
  check("Money rejects negative subtraction",throwsType(IllegalArgumentException.class,()->Money.of(10).minus(Money.of(20))));
  check("Money value equality",Money.of(20).equals(Money.of("20.00")));
  check("Money zero",Money.ZERO.isZero()); check("Money plus",Money.of(2).plus(Money.of(3)).equals(Money.of(5)));
  check("Money percent",Money.of(100).percent(5).equals(Money.of(5)));
  check("Money min",Money.of(5).min(Money.of(8)).equals(Money.of(5)));
  check("Money max",Money.of(5).max(Money.of(8)).equals(Money.of(8)));
  check("Location distance symmetric",Math.abs(ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.T_NAGAR)-ChennaiPlaces.T_NAGAR.distanceTo(ChennaiPlaces.EGMORE))<0.0001);
  check("Location equals",new Location("A",13.0,80.0).equals(new Location("A",13.0,80.0)));
  check("Bike TN plate accepted",new Bike("TN-09-AB-1234","Test")!=null);
  check("Non-TN plate rejected",throwsType(IllegalArgumentException.class,()->new Bike("KA-01-AB-1234","Test")));
  check("Bike minimum fare",new Bike("TN-09-AB-1235","Test").calculateBaseFare(1,3).equals(Money.of(25)));
  check("Auto seats",VehicleType.AUTO.canCarry(3)); check("Auto rejects 4",!VehicleType.AUTO.canCarry(4));
  check("Cab AC",new CabEconomy("TN-09-AB-1236","Sedan").hasAirConditioning());
  check("Surge peak hotspot demand",new FareService().calculateSurgeMultiplier(true,true,4,2)==1.8);
  check("Surge no supply",new FareService().calculateSurgeMultiplier(false,false,0,0)==1.5);
  FareService fs=new FareService(); FareReceipt a=fs.calculateReceipt(new CabEconomy("TN-09-AB-1237","Sedan"),10,25,BigDecimal.ONE,0,LocalDateTime.of(2026,12,14,14,0),null,Money.ZERO);
  check("Worked example 1 total",a.getTotal().equals(Money.of("238.88")));
  FareReceipt b=fs.calculateReceipt(new Auto("TN-09-AB-1238","Auto"),8,20,new BigDecimal("1.2"),6,LocalDateTime.of(2026,12,14,23,30),"FIRSTRIDE",Money.of(25));
  check("Worked example 2 total",b.getTotal().equals(Money.of("178.00")));
  check("Worked example 2 GST",b.getGst().equals(Money.of("8.48")));
  check("Fare receipt fields are final",java.util.Arrays.stream(FareReceipt.class.getDeclaredFields()).filter(f->!java.lang.reflect.Modifier.isStatic(f.getModifiers())).allMatch(f->Modifier.isPrivate(f.getModifiers()) && Modifier.isFinal(f.getModifiers())));
  check("SMS ignores ride-start event",!new SmsNotifier(new NotificationLog()).handles(RideEvent.RIDE_STARTED));
  check("SMS handles payment failure",new SmsNotifier(new NotificationLog()).handles(RideEvent.PAYMENT_FAILED));
  CashPayment cash=new CashPayment(); check("Cash payment succeeds",cash.pay(Money.of(25))==PaymentStatus.SUCCESS);
  check("Payment object cannot be reused",throwsType(IllegalStateException.class,()->cash.pay(Money.of(5))));
  Customer walletCustomer=new Customer("Test Customer","+91 90000 00001",ChennaiPlaces.EGMORE,"test@upi"); walletCustomer.topUpWallet(Money.of(50));
  WalletPayment wallet=new WalletPayment(walletCustomer); check("Wallet rejects insufficient funds",walletFails(wallet));
  check("Failed wallet payment leaves balance unchanged",walletCustomer.getWalletBalance().equals(Money.of(50)));
  UpiPayment upi=new UpiPayment(42L,false); check("UPI succeeds outside outage",upi.pay(Money.of(10))==PaymentStatus.SUCCESS);
  check("Surge capped at 2",fs.calculateSurgeMultiplier(true,true,100,1)<=2.0);
  check("Surge minimum 1",fs.calculateSurgeMultiplier(false,false,0,5)>=1.0);
  check("Bike type",new Bike("TN-09-AB-1239","Bike").getType()==VehicleType.BIKE);
  check("Auto type",new Auto("TN-09-AB-1240","Auto").getType()==VehicleType.AUTO);
  check("Economy type",new CabEconomy("TN-09-AB-1241","Cab").getType()==VehicleType.CAB_ECONOMY);
  check("Premium type",new CabPremium("TN-09-AB-1242","Cab").getType()==VehicleType.CAB_PREMIUM);
  UpiPayment outage=new UpiPayment(77L,true); check("UPI outage becomes pending",outage.pay(Money.of(100))==PaymentStatus.PENDING);
  Customer routeCustomer=new Customer("Route Check","+91 90000 00002",ChennaiPlaces.EGMORE,"route@upi");
  Vehicle routeVehicle=new Auto("TN-09-AB-1243","Auto");
  Ride routeRide=new Ride("CHECK-ROUTE",routeCustomer,routeVehicle,ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,1,ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM),Money.of(100),LocalDateTime.of(2026,12,14,9,0));
  routeRide.assignCaptain(new Captain("Route Captain","+91 90000 00003",ChennaiPlaces.EGMORE,routeVehicle));
  routeRide.markCaptainArrived(LocalDateTime.of(2026,12,14,9,1)); routeRide.startRide();
  double oldDistance=routeRide.getDistanceKm(); routeRide.changeDestination(ChennaiPlaces.CHROMEPET);
  check("Ride destination change updates actual distance",routeRide.getDestination().equals(ChennaiPlaces.CHROMEPET) && routeRide.getDistanceKm()<oldDistance);
  check("Second ride destination change rejected",throwsType(IllegalStateException.class,()->routeRide.changeDestination(ChennaiPlaces.T_NAGAR)));
  check("Captain cash dues threshold is strict greater-than-500",new Captain("Debt Check","+91 90000 00004",ChennaiPlaces.EGMORE,new Auto("TN-09-AB-1244","Auto"),50,0,0,Money.of(500)).isBlockedForCashRides()==false);
  System.out.println("SELF-CHECK RESULT: "+pass+" passed, "+fail+" failed"); if(fail>0)System.exit(1);
 }
}
