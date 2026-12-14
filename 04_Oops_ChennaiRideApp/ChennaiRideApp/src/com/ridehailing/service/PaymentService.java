package com.ridehailing.service;

import java.util.Objects;
import com.ridehailing.exception.RideHailingException;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.user.Customer;

/** Payment orchestration uses interface dispatch: payable.pay(amount). */
public final class PaymentService {
    public PaymentStatus process(Payable payable, Money amount) throws RideHailingException {
        Objects.requireNonNull(payable); Objects.requireNonNull(amount);
        return payable.pay(amount);
    }
    /** Compatibility adapter for the starter project's PaymentService API. */
    public Payment processPayment(Customer customer, String rideId, Money amount, PaymentMethod method)
            throws RideHailingException {
        Objects.requireNonNull(customer); Objects.requireNonNull(method);
        Payable payable = switch (method) {
            case WALLET -> new WalletPayment(customer);
            case CASH -> new CashPayment();
            case UPI -> new UpiPayment(20261214L, false);
        };
        Payment payment = new Payment(rideId, amount, method);
        try { payable.pay(amount); payment.markSuccessful(); }
        catch (RideHailingException | RuntimeException ex) { payment.markFailed(); throw ex; }
        return payment;
    }
}
