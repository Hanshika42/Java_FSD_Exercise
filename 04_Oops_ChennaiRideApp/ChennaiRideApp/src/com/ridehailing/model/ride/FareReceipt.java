package com.ridehailing.model.ride;

import java.util.Objects;
import com.ridehailing.model.common.Money;

/** Immutable, itemised fare receipt. */
public final class FareReceipt {
    private final Money fareBeforeSurge, waitingCharge, surgeCharge, nightCharge;
    private final Money tripFare, couponDiscount, previousFees, subtotal, gst, total;
    private final String couponCode;

    public FareReceipt(Money fareBeforeSurge, Money waitingCharge, Money surgeCharge,
                       Money nightCharge, Money couponDiscount, Money previousFees,
                       String couponCode) {
        this.fareBeforeSurge = Objects.requireNonNull(fareBeforeSurge);
        this.waitingCharge = Objects.requireNonNull(waitingCharge);
        this.surgeCharge = Objects.requireNonNull(surgeCharge);
        this.nightCharge = Objects.requireNonNull(nightCharge);
        this.couponDiscount = Objects.requireNonNull(couponDiscount);
        this.previousFees = Objects.requireNonNull(previousFees);
        this.couponCode = couponCode;
        this.tripFare = fareBeforeSurge.plus(waitingCharge).plus(surgeCharge).plus(nightCharge);
        if (couponDiscount.isGreaterThan(tripFare)) throw new IllegalArgumentException("Discount exceeds trip fare");
        this.subtotal = tripFare.minus(couponDiscount).plus(previousFees);
        this.gst = subtotal.percent(5);
        this.total = subtotal.plus(gst);
    }
    public Money getFareBeforeSurge(){return fareBeforeSurge;} public Money getWaitingCharge(){return waitingCharge;}
    public Money getSurgeCharge(){return surgeCharge;} public Money getNightCharge(){return nightCharge;}
    public Money getTripFare(){return tripFare;} public Money getCouponDiscount(){return couponDiscount;}
    public Money getPreviousFees(){return previousFees;} public Money getSubtotal(){return subtotal;}
    public Money getGst(){return gst;} public Money getTotal(){return total;} public String getCouponCode(){return couponCode;}
    @Override public String toString(){return "========== FARE RECEIPT ==========\nFare before surge: "+fareBeforeSurge+"\nWaiting charge:    "+waitingCharge+"\nSurge charge:      "+surgeCharge+"\nNight charge:      "+nightCharge+"\n----------------------------------\nTrip fare:         "+tripFare+"\nCoupon discount:   -"+couponDiscount+"\nPrevious fees:     "+previousFees+"\n----------------------------------\nSubtotal:          "+subtotal+"\nGST (5%):          "+gst+"\nTOTAL:             "+total+"\n==================================";}
}
