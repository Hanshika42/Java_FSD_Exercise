package com.ridehailing.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.ride.OutstandingFee;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.user.Customer;

/** Carries unpaid cancellation/no-show fees to the next successful customer payment. */
public final class OutstandingFeeService {
    public static final class Settlement {
        private final Money total;
        private final Map<String, Money> beneficiaryAmounts;
        private Settlement(Money total, Map<String, Money> beneficiaryAmounts) {
            this.total = total;
            this.beneficiaryAmounts = Map.copyOf(beneficiaryAmounts);
        }
        public Money total() { return total; }
        public Map<String, Money> beneficiaryAmounts() { return beneficiaryAmounts; }
    }

    public Money amountToCarryForward(Customer customer) {
        return customer.getOutstandingFeeTotal();
    }

    /** Call only after the next ride's payment succeeds; failed payments must not clear the fees. */
    public Settlement settleAfterSuccessfulPayment(Customer customer, Map<String, Captain> captains) {
        if (customer == null || captains == null) throw new IllegalArgumentException("Customer and captain map are required");
        List<OutstandingFee> fees = customer.getOutstandingFees();
        Money total = Money.ZERO;
        Map<String, Money> byBeneficiary = new LinkedHashMap<>();
        for (OutstandingFee fee : fees) {
            String beneficiary = fee.getBeneficiaryCaptainId();
            if (!"SYSTEM".equals(beneficiary) && !captains.containsKey(beneficiary))
                throw new IllegalStateException("Original fee beneficiary is unavailable: " + beneficiary);
            total = total.plus(fee.getAmount());
            byBeneficiary.merge(beneficiary, fee.getAmount(), Money::plus);
        }
        customer.collectOutstandingFees();
        return new Settlement(total, byBeneficiary);
    }
}
