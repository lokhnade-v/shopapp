package com.yash.shopapp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when product inventory is insufficient for an operation.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientInventoryException extends RuntimeException {

    public InsufficientInventoryException(String message) {
        super(message);
    }

    public InsufficientInventoryException(String productName, Integer requested, Integer available) {
        super(String.format("Insufficient inventory for product '%s'. Requested: %d, Available: %d",
                productName, requested, available));
    }
}