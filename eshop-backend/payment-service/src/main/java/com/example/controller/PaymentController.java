package com.example.controller;

import com.example.dto.request.PaymentRequestDTO;
import com.example.dto.response.ApiResponseDTO;
import com.example.dto.response.PaymentResponseDTO;
import com.example.mapper.PaymentMapper;
import com.example.model.Payment;
import com.example.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentMapper paymentMapper;

    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<PaymentResponseDTO>>> getAllPayments() {
        log.info("Getting all payments");
        List<PaymentResponseDTO> payments = paymentService.getAllPayments().stream()
                .map(paymentMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(payments));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> getPaymentById(@PathVariable String id) {
        log.info("Getting payment by id: {}", id);
        Payment payment = paymentService.getPaymentById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return ResponseEntity.ok(ApiResponseDTO.success(paymentMapper.toResponseDTO(payment)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> getPaymentByOrderId(@PathVariable String orderId) {
        log.info("Getting payment for order: {}", orderId);
        Payment payment = paymentService.getPaymentByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for this order"));
        return ResponseEntity.ok(ApiResponseDTO.success(paymentMapper.toResponseDTO(payment)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponseDTO<List<PaymentResponseDTO>>> getPaymentsByUserId(@PathVariable String userId) {
        log.info("Getting payments for user: {}", userId);
        List<PaymentResponseDTO> payments = paymentService.getPaymentsByUserId(userId).stream()
                .map(paymentMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(payments));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> createPayment(@Valid @RequestBody PaymentRequestDTO request) {
        log.info("Creating payment for order: {}", request.getOrderId());

        Payment payment = paymentMapper.toEntity(request);
        Payment savedPayment = paymentService.createPayment(payment);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Payment created successfully", paymentMapper.toResponseDTO(savedPayment)));
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> processPayment(@PathVariable String id) {
        log.info("Processing payment: {}", id);
        Payment payment = paymentService.processPayment(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Payment processed", paymentMapper.toResponseDTO(payment)));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> completePayment(@PathVariable String id) {
        log.info("Completing payment: {}", id);
        Payment payment = paymentService.completePayment(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Payment completed", paymentMapper.toResponseDTO(payment)));
    }

    @PutMapping("/{id}/fail")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> failPayment(
            @PathVariable String id,
            @RequestParam String reason) {
        log.info("Failing payment: {}", id);
        Payment payment = paymentService.failPayment(id, reason);
        return ResponseEntity.ok(ApiResponseDTO.success("Payment marked as failed", paymentMapper.toResponseDTO(payment)));
    }

    @PutMapping("/{id}/refund")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> refundPayment(@PathVariable String id) {
        log.info("Refunding payment: {}", id);
        Payment payment = paymentService.refundPayment(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Payment refunded", paymentMapper.toResponseDTO(payment)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> cancelPayment(@PathVariable String id) {
        log.info("Cancelling payment: {}", id);
        Payment payment = paymentService.cancelPayment(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Payment cancelled", paymentMapper.toResponseDTO(payment)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deletePayment(@PathVariable String id) {
        log.info("Deleting payment with id: {}", id);
        paymentService.deletePayment(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Payment deleted successfully", null));
    }
}