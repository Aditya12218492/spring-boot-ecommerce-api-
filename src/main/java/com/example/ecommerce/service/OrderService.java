package com.example.ecommerce.service;

import com.example.ecommerce.dto.request.OrderRequest;
import com.example.ecommerce.dto.request.OrderStatusUpdateRequest;
import com.example.ecommerce.dto.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponse placeOrder(String userEmail, OrderRequest request);
    OrderResponse getById(Long orderId, String requesterEmail, boolean isAdmin);
    Page<OrderResponse> getOrdersForUser(String userEmail, Pageable pageable);
    Page<OrderResponse> getAllOrders(Pageable pageable);
    OrderResponse updateStatus(Long orderId, OrderStatusUpdateRequest request);
    void cancelOrder(Long orderId, String requesterEmail, boolean isAdmin);
}
