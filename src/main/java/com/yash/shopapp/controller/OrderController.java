package com.yash.shopapp.controller;

import com.yash.shopapp.dto.AdminOrderUpdateRequest;
import com.yash.shopapp.dto.CheckoutRequest;
import com.yash.shopapp.dto.OrderResponse;
import com.yash.shopapp.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Order endpoints for users and admin.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal UserDetails userDetails, @RequestBody CheckoutRequest req) {
        return ResponseEntity.ok(orderService.checkout(userDetails.getUsername(), req));
    }

    @GetMapping("/me")
    public ResponseEntity<List<OrderResponse>> myOrders(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(orderService.getOrdersForUser(userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<OrderResponse>> all() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PutMapping("/{id}/propose")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<OrderResponse> proposeUpdate(@PathVariable Long id, @RequestBody AdminOrderUpdateRequest req) {
        return ResponseEntity.ok(orderService.adminUpdateOrder(id, req));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<OrderResponse> approve(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.adminApproveModification(id));
    }
}
