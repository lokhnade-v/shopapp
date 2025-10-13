package com.yash.shopapp.dto;

import lombok.*;

/**
 * Checkout request - triggers order creation from cart.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckoutRequest {
    // for simplicity, no payment fields; in real app you'd include payment info
    private String shippingAddress;
}
