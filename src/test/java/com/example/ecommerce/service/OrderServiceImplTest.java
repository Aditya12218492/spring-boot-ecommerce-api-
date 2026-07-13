package com.example.ecommerce.service;

import com.example.ecommerce.dto.request.OrderItemRequest;
import com.example.ecommerce.dto.request.OrderRequest;
import com.example.ecommerce.dto.response.OrderResponse;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.exception.InsufficientStockException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User customer;
    private Product product;

    @BeforeEach
    void setUp() {
        customer = User.builder().id(1L).email("jane@example.com").fullName("Jane Doe").build();
        product = Product.builder()
                .id(100L).name("Bluetooth Speaker").price(new BigDecimal("59.99")).stockQuantity(10)
                .sku("SPK-001").build();
    }

    @Test
    void placeOrder_shouldCalculateTotalAndDecrementStock() {
        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setProductId(100L);
        itemRequest.setQuantity(3);

        OrderRequest request = new OrderRequest();
        request.setShippingAddress("221B Baker Street");
        request.setItems(List.of(itemRequest));

        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(customer));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any())).thenAnswer(invocation -> {
            var order = invocation.getArgument(0, com.example.ecommerce.entity.Order.class);
            order.setId(500L);
            return order;
        });

        OrderResponse response = orderService.placeOrder("jane@example.com", request);

        assertThat(response.getTotalAmount()).isEqualByComparingTo(new BigDecimal("179.97"));
        assertThat(product.getStockQuantity()).isEqualTo(7); // 10 - 3
        verify(productRepository).save(product);
    }

    @Test
    void placeOrder_shouldThrowInsufficientStock_whenQuantityExceedsAvailable() {
        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setProductId(100L);
        itemRequest.setQuantity(50); // more than the 10 in stock

        OrderRequest request = new OrderRequest();
        request.setShippingAddress("221B Baker Street");
        request.setItems(List.of(itemRequest));

        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(customer));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> orderService.placeOrder("jane@example.com", request))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Bluetooth Speaker");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void placeOrder_shouldThrow_whenProductDoesNotExist() {
        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setProductId(999L);
        itemRequest.setQuantity(1);

        OrderRequest request = new OrderRequest();
        request.setShippingAddress("221B Baker Street");
        request.setItems(List.of(itemRequest));

        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(customer));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.placeOrder("jane@example.com", request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_shouldThrowAccessDenied_whenRequesterIsNotOwnerOrAdmin() {
        var order = com.example.ecommerce.entity.Order.builder()
                .id(1L).user(customer).status(com.example.ecommerce.entity.OrderStatus.PENDING)
                .totalAmount(BigDecimal.TEN).shippingAddress("Somewhere")
                .items(List.of())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.getById(1L, "someone-else@example.com", false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getById_shouldSucceed_whenRequesterIsAdmin() {
        var order = com.example.ecommerce.entity.Order.builder()
                .id(1L).user(customer).status(com.example.ecommerce.entity.OrderStatus.PENDING)
                .totalAmount(BigDecimal.TEN).shippingAddress("Somewhere")
                .items(List.of())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getById(1L, "someone-else@example.com", true);

        assertThat(response.getId()).isEqualTo(1L);
    }
}
