package com.example.service;

import com.example.client.CartClient;
import com.example.dto.CartDTO;
import com.example.model.Order;
import com.example.model.OrderItem;
import com.example.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartClient cartClient;

    public List<Order> getAllOrders() {
        log.info("Fetching all orders");
        return orderRepository.findByDeletedFalse();
    }

    public Optional<Order> getOrderById(String id) {
        log.info("Fetching order with id: {}", id);
        return orderRepository.findById(id);
    }

    public Optional<Order> getOrderByOrderNumber(String orderNumber) {
        log.info("Fetching order with order number: {}", orderNumber);
        return orderRepository.findByOrderNumber(orderNumber);
    }

    public List<Order> getOrdersByUserId(String userId) {
        log.info("Fetching orders for user id: {}", userId);
        return orderRepository.findByUserIdAndDeletedFalse(userId);
    }

    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        log.info("Fetching orders with status: {}", status);
        return orderRepository.findByStatusAndDeletedFalse(status);
    }

    public Order createOrderFromCart(String userId) {
        log.info("Creating order from cart for user: {}", userId);

        CartDTO cartDTO = cartClient.getCartByUserId(userId);

        if(cartDTO == null){
            throw new RuntimeException("Cart not found");
        }

        if (cartDTO.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNumber(generateOrderNumber());

        // Convert cart items to order items
        List<OrderItem> orderItems = cartDTO.getItems().stream()
                .map(cartItem -> {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProductId(cartItem.getProductId());
                    orderItem.setProductName(cartItem.getProductName());
                    orderItem.setProductImage(cartItem.getProductImage());
                    orderItem.setPrice(cartItem.getPrice());
                    orderItem.setDiscountPrice(cartItem.getDiscountPrice());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.calculateSubtotal();
                    return orderItem;
                })
                .collect(Collectors.toList());

        order.setItems(orderItems);

        // Calculate totals
        order.setSubtotal(cartDTO.getTotalPrice());
        order.setDiscount(cartDTO.getTotalDiscount());
        order.setTax(calculateTax(cartDTO.getTotalPrice()));
        order.setShippingCost(calculateShippingCost());
        order.setTotalAmount(
                order.getSubtotal()
                        .subtract(order.getDiscount())
                        .add(order.getTax())
                        .add(order.getShippingCost())
        );

        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus(Order.PaymentStatus.PENDING);

        Order savedOrder = orderRepository.save(order);

        // Clear cart after order creation
        cartClient.clearCart(userId);

        return savedOrder;
    }

    public Order updateOrderStatus(String orderId, Order.OrderStatus status) {
        log.info("Updating order {} status to {}", orderId, status);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);

        if (status == Order.OrderStatus.DELIVERED) {
            order.setDeliveredDate(LocalDateTime.now());
        }

        return orderRepository.save(order);
    }

    public Order updatePaymentStatus(String orderId, Order.PaymentStatus paymentStatus) {
        log.info("Updating order {} payment status to {}", orderId, paymentStatus);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentStatus(paymentStatus);

        if (paymentStatus == Order.PaymentStatus.PAID) {
            order.setStatus(Order.OrderStatus.CONFIRMED);
        }

        return orderRepository.save(order);
    }

    public Order cancelOrder(String orderId) {
        log.info("Cancelling order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new RuntimeException("Cannot cancel delivered order");
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    public void deleteOrder(String id) {
        log.info("Soft deleting order with id: {}", id);
        orderRepository.findById(id).ifPresent(order -> {
            order.setDeleted(true);
            orderRepository.save(order);
        });
    }

    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "ORD-" + timestamp;
    }

    private BigDecimal calculateTax(BigDecimal amount) {
        // Example: 10% tax
        return amount.multiply(BigDecimal.valueOf(0.10));
    }

    private BigDecimal calculateShippingCost() {
        // Fixed shipping cost for now
        return BigDecimal.valueOf(10.00);
    }
}