package com.example.service;

import com.example.client.OrderClient;
import com.example.model.Payment;
import com.example.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;

    public List<Payment> getAllPayments() {
        log.info("Fetching all payments");
        return paymentRepository.findByDeletedFalse();
    }

    public Optional<Payment> getPaymentById(String id) {
        log.info("Fetching payment with id: {}", id);
        return paymentRepository.findById(id);
    }

    public Optional<Payment> getPaymentByOrderId(String orderId) {
        log.info("Fetching payment for order id: {}", orderId);
        return paymentRepository.findByOrderId(orderId);
    }

    public Optional<Payment> getPaymentByTransactionId(String transactionId) {
        log.info("Fetching payment by transaction id: {}", transactionId);
        return paymentRepository.findByTransactionId(transactionId);
    }

    public List<Payment> getPaymentsByUserId(String userId) {
        log.info("Fetching payments for user id: {}", userId);
        return paymentRepository.findByUserIdAndDeletedFalse(userId);
    }

    public List<Payment> getPaymentsByStatus(Payment.PaymentStatus status) {
        log.info("Fetching payments with status: {}", status);
        return paymentRepository.findByStatusAndDeletedFalse(status);
    }

    public Payment createPayment(Payment payment) {
        log.info("Creating new payment for order: {}", payment.getOrderId());

        // Generate unique transaction ID if not provided
        if (payment.getTransactionId() == null || payment.getTransactionId().isEmpty()) {
            payment.setTransactionId(generateTransactionId());
        }

        payment.setStatus(Payment.PaymentStatus.PENDING);
        return paymentRepository.save(payment);
    }

    public Payment processPayment(String paymentId) {
        log.info("Processing payment with id: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(Payment.PaymentStatus.PROCESSING);

        paymentRepository.save(payment);

        // Simulate payment processing
        // In real scenario, this would integrate with Stripe, PayPal, etc.
        boolean paymentSuccess = simulatePaymentGateway(payment);

        if (paymentSuccess) {
            return completePayment(paymentId);
        } else {
            return failPayment(paymentId, "Payment declined by gateway");
        }
    }

    public Payment completePayment(String paymentId) {
        log.info("Completing payment with id: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Update order payment status
        orderClient.updatePaymentStatus(payment.getOrderId(), Payment.PaymentStatus.COMPLETED.toString());

        return savedPayment;
    }

    public Payment failPayment(String paymentId, String reason) {
        log.info("Payment failed with id: {}, reason: {}", paymentId, reason);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(Payment.PaymentStatus.FAILED);
        payment.setFailureReason(reason);

        Payment savedPayment = paymentRepository.save(payment);

        // Update order payment status
        orderClient.updatePaymentStatus(payment.getOrderId(), Payment.PaymentStatus.FAILED.toString());

        return savedPayment;
    }

    public Payment refundPayment(String paymentId) {
        log.info("Refunding payment with id: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Can only refund completed payments");
        }

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        Payment savedPayment = paymentRepository.save(payment);

        // Update order payment status
        orderClient.updatePaymentStatus(payment.getOrderId(), Payment.PaymentStatus.REFUNDED.toString());

        return savedPayment;
    }

    public Payment cancelPayment(String paymentId) {
        log.info("Cancelling payment with id: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() == Payment.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel completed payment. Use refund instead.");
        }

        payment.setStatus(Payment.PaymentStatus.CANCELLED);
        return paymentRepository.save(payment);
    }

    public void deletePayment(String id) {
        log.info("Soft deleting payment with id: {}", id);
        paymentRepository.findById(id).ifPresent(payment -> {
            payment.setDeleted(true);
            paymentRepository.save(payment);
        });
    }

    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 18).toUpperCase();
    }

    private boolean simulatePaymentGateway(Payment payment) {
        // Simulate payment gateway processing
        // In real scenario, integrate with Stripe, PayPal, etc.
        log.info("Simulating payment gateway for payment: {}", payment.getId());

        try {
            Thread.sleep(1000); // Simulate network delay
            return true; // Simulate successful payment
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}