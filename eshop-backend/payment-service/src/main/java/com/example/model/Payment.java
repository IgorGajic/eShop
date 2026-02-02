package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "payments")
public class Payment extends BaseEntity {

    @Indexed
    private String orderId;

    @Indexed
    private String userId;

    @Indexed(unique = true)
    private String transactionId; // From payment gateway

    private BigDecimal amount;
    private String currency = "USD";

    private PaymentMethod paymentMethod;
    private PaymentStatus status = PaymentStatus.PENDING;

    private String paymentGateway; // e.g., "Stripe", "PayPal"
    private String gatewayResponse; // Raw response from gateway

    private LocalDateTime paidAt;
    private String failureReason;

    public enum PaymentStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED,
        REFUNDED,
        CANCELLED
    }
}