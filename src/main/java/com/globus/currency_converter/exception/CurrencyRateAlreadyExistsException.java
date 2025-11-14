package com.globus.currency_converter.exception;

public class CurrencyRateAlreadyExistsException extends RuntimeException {
    public CurrencyRateAlreadyExistsException(String message) {
        super(message);
    }
}