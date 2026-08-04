package com.retailer.app.rewards.exception;

public class DuplicateCustomerException extends RuntimeException {

    public DuplicateCustomerException(String name) {
        super("Customer already exists with name: " + name);
    }
}
