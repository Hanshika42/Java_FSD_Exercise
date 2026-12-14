package com.ridehailing.model.payment;
import java.util.Random;
import com.ridehailing.model.common.Money;
public final class UpiPayment extends AbstractPayment {
 private final Random random; private final boolean outage;
 public UpiPayment(long seed, boolean outage){this.random=new Random(seed);this.outage=outage;}
 public PaymentStatus pay(Money amount){begin();validate(amount);if(outage)return pending("Bank network outage; payment pending; retry with another method");long ref=100000000000L+Math.floorMod(random.nextLong(),900000000000L);return success("UPI successful. Reference: "+ref);}
 public PaymentMethod method(){return PaymentMethod.UPI;}
}
