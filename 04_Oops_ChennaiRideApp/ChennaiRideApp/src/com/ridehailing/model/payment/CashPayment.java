package com.ridehailing.model.payment;
import com.ridehailing.model.common.Money;
public final class CashPayment extends AbstractPayment { public PaymentStatus pay(Money amount){begin();validate(amount);return success("Cash of "+amount+" collected by captain");} public PaymentMethod method(){return PaymentMethod.CASH;} }
