package com.yash.shopapp.service;

import com.yash.shopapp.dto.AdminOrderUpdateRequest;
import com.yash.shopapp.dto.CheckoutRequest;
import com.yash.shopapp.dto.OrderResponse;

import java.util.List;

public interface OrderService {
    OrderResponse checkout(String userEmail, CheckoutRequest request);
    List<OrderResponse> getOrdersForUser(String userEmail);
    List<OrderResponse> getAllOrders(); // admin
    OrderResponse getOrderById(Long id);
    OrderResponse adminUpdateOrder(Long id, AdminOrderUpdateRequest req); // requires approval flow
    OrderResponse adminApproveModification(Long id); // approve pending modification
}
