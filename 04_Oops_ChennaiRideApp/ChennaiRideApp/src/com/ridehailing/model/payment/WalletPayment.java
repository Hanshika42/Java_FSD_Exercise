package com.ridehailing.model.payment;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Customer;
import com.ridehailing.model.user.InsufficientWalletBalanceException;
public final class WalletPayment extends AbstractPayment {
 private final Customer customer; public WalletPayment(Customer customer){this.customer=java.util.Objects.requireNonNull(customer);}
 public PaymentStatus pay(Money amount) throws InsufficientWalletBalanceException {begin();validate(amount);try{customer.debitWallet(amount);return success("Wallet debited: "+amount);}catch(InsufficientWalletBalanceException e){fail(e.getMessage());throw e;}}
 public PaymentMethod method(){return PaymentMethod.WALLET;}
}
