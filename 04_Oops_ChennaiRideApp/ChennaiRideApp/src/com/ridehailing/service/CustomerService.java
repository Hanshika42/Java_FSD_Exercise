package com.ridehailing.service;
import java.util.*; import com.ridehailing.model.user.Customer;
public final class CustomerService { private final Map<String,Customer> customers=new LinkedHashMap<>(); public void register(Customer c){customers.put(c.getId(),Objects.requireNonNull(c));} public List<Customer> all(){return List.copyOf(customers.values());} }
