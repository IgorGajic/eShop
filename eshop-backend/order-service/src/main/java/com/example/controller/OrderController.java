package com.example.controller;

import com.example.dto.response.ApiResponseDTO;
import com.example.dto.response.OrderResponseDTO;
import com.example.mapper.OrderMapper;
import com.example.model.Order;
import com.example.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<OrderResponseDTO>>> getAllOrders() {
        log.info("Getting all orders");
        List<OrderResponseDTO> orders = orderService.getAllOrders().stream()
                .map(orderMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(orders));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> getOrderById(@PathVariable String id) {
        log.info("Getting order by id: {}", id);
        Order order = orderService.getOrderById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return ResponseEntity.ok(ApiResponseDTO.success(orderMapper.toResponseDTO(order)));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> getOrderByOrderNumber(@PathVariable String orderNumber) {
        log.info("Getting order by order number: {}", orderNumber);
        Order order = orderService.getOrderByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return ResponseEntity.ok(ApiResponseDTO.success(orderMapper.toResponseDTO(order)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponseDTO<List<OrderResponseDTO>>> getOrdersByUserId(@PathVariable String userId) {
        log.info("Getting orders for user: {}", userId);
        List<OrderResponseDTO> orders = orderService.getOrdersByUserId(userId).stream()
                .map(orderMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(orders));
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> createOrderFromCart(@PathVariable String userId) {
        log.info("Creating order from cart for user: {}", userId);
        Order order = orderService.createOrderFromCart(userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Order created successfully", orderMapper.toResponseDTO(order)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> updateOrderStatus(
            @PathVariable String id,
            @RequestParam Order.OrderStatus status) {
        log.info("Updating order {} status to {}", id, status);
        Order order = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(ApiResponseDTO.success("Order status updated", orderMapper.toResponseDTO(order)));
    }

    @PutMapping("/{id}/payment-status")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> updatePaymentStatus(
            @PathVariable String id,
            @RequestParam Order.PaymentStatus paymentStatus) {
        log.info("Updating order {} payment status to {}", id, paymentStatus);
        Order order = orderService.updatePaymentStatus(id, paymentStatus);
        return ResponseEntity.ok(ApiResponseDTO.success("Payment status updated", orderMapper.toResponseDTO(order)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> cancelOrder(@PathVariable String id) {
        log.info("Cancelling order: {}", id);
        Order order = orderService.cancelOrder(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Order cancelled", orderMapper.toResponseDTO(order)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteOrder(@PathVariable String id) {
        log.info("Deleting order with id: {}", id);
        orderService.deleteOrder(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Order deleted successfully", null));
    }
}