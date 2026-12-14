package com.ridehailing.model.payment;
import com.ridehailing.model.common.Money;
abstract class AbstractPayment implements Payable {
 private PaymentStatus status=PaymentStatus.INITIATED; private String message="Not attempted";
 protected void begin(){if(status!=PaymentStatus.INITIATED)throw new IllegalStateException("A payment object can only be used once");}
 protected PaymentStatus success(String message){status=PaymentStatus.SUCCESS;this.message=message;return status;}
 protected PaymentStatus fail(String message){status=PaymentStatus.FAILED;this.message=message;return status;}
 protected PaymentStatus pending(String message){status=PaymentStatus.PENDING;this.message=message;return status;}
 public PaymentStatus status(){return status;} public String resultMessage(){return message;}
 protected void validate(Money amount){if(amount==null)throw new IllegalArgumentException("Amount is required");if(amount.isZero())throw new IllegalArgumentException("Amount must be positive");}
}
