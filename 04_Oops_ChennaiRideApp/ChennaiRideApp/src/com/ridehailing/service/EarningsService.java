package com.ridehailing.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Captain;

/** In-memory daily ledger. The input is the taxable ride/fee amount before GST. */
public final class EarningsService {
    public static final int COMMISSION_PERCENT = 20;
    public static final int GST_PERCENT = 5;

    public static final class DayEarnings {
        private Money customerPaid = Money.ZERO;
        private Money captainEarnings = Money.ZERO;
        private Money commission = Money.ZERO;
        private Money gst = Money.ZERO;
        private Money cash = Money.ZERO;
        private Money digital = Money.ZERO;
        public Money customerPaid() { return customerPaid; }
        public Money captainEarnings() { return captainEarnings; }
        public Money commission() { return commission; }
        public Money gst() { return gst; }
        public Money cash() { return cash; }
        public Money digital() { return digital; }
    }

    private final Map<String, DayEarnings> byCaptain = new LinkedHashMap<>();

    /** Records taxable fare/fees, adds GST to the customer total, and accrues cash dues. */
    public DayEarnings record(Captain captain, Money taxableAmount, boolean cash) {
        if (captain == null || taxableAmount == null || taxableAmount.isZero())
            throw new IllegalArgumentException("Captain and positive taxable amount are required");
        DayEarnings day = byCaptain.computeIfAbsent(captain.getId(), key -> new DayEarnings());
        Money commission = taxableAmount.percent(COMMISSION_PERCENT);
        Money gst = taxableAmount.percent(GST_PERCENT);
        Money customerTotal = taxableAmount.plus(gst);
        Money captainNet = taxableAmount.minus(commission);
        day.customerPaid = day.customerPaid.plus(customerTotal);
        day.commission = day.commission.plus(commission);
        day.gst = day.gst.plus(gst);
        day.captainEarnings = day.captainEarnings.plus(captainNet);
        if (cash) {
            day.cash = day.cash.plus(customerTotal);
            captain.addDues(commission.plus(gst));
        } else {
            day.digital = day.digital.plus(customerTotal);
        }
        return day;
    }

    public Map<String, DayEarnings> report() { return Collections.unmodifiableMap(byCaptain); }
    public boolean isBalanced() {
        for (DayEarnings day : byCaptain.values()) {
            if (!day.customerPaid.equals(day.captainEarnings.plus(day.commission).plus(day.gst))) return false;
        }
        return true;
    }
    public Money totalCustomerPaid() {
        Money total = Money.ZERO;
        for (DayEarnings day : byCaptain.values()) total = total.plus(day.customerPaid);
        return total;
    }
}
