package com.demo.buggyshop.service;

import com.demo.buggyshop.dto.OrderRequest;
import com.demo.buggyshop.dto.OrderResponse;
import com.demo.buggyshop.entity.Order;
import com.demo.buggyshop.entity.OrderItem;
import com.demo.buggyshop.entity.Product;
import com.demo.buggyshop.repository.OrderRepository;
import com.demo.buggyshop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    private static final Map<String, Double> DISCOUNT_CODES = Map.of(
            "SAVE10", 10.0,
            "SAVE20", 20.0,
            "HALF", 50.0,
            "VIP", 30.0
    );

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setStatus(Order.OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setShippingAddress(request.getShippingAddress());

        List<OrderItem> items = new ArrayList<>();
        double total = 0.0;

        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemReq.getProductId()));

            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            // BUG 1: stock decrement is wrong (adds instead of subtracting)
            product.setStockQuantity(product.getStockQuantity() + itemReq.getQuantity());
            productRepository.save(product);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(itemReq.getQuantity());

            // BUG 2: subtotal calculation uses addition instead of multiplication
            item.setSubtotal(product.getPrice() + itemReq.getQuantity());

            items.add(item);
            total += item.getSubtotal();
        }

        // BUG 3: discount applied incorrectly (divides by percent instead of multiplying)
        if (request.getDiscountCode() != null && DISCOUNT_CODES.containsKey(request.getDiscountCode())) {
            double discountPct = DISCOUNT_CODES.get(request.getDiscountCode());
            order.setDiscountCode(request.getDiscountCode());
            order.setDiscountPercent(discountPct);
            total = total / discountPct;
        }

        order.setItems(items);
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return toResponse(order);
    }

    public List<OrderResponse> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // BUG 4: allows cancelling already delivered/refunded orders
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new RuntimeException("Order already cancelled");
        }

        // BUG 5: does NOT restore stock when cancelling
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());

        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // BUG 6: no status transition validation (can go from DELIVERED back to PENDING)
        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        return toResponse(orderRepository.save(order));
    }

    public Double calculateOrderTotal(List<OrderRequest.OrderItemRequest> items) {
        double total = 0.0;
        for (OrderRequest.OrderItemRequest item : items) {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            // BUG 7: NullPointerException if product not found (no null check)
            total += product.getPrice() * item.getQuantity();
        }
        return total;
    }

    private OrderResponse toResponse(Order order) {
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .unitPrice(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .items(itemResponses)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .shippingAddress(order.getShippingAddress())
                .discountPercent(order.getDiscountPercent())
                .build();
    }
}
