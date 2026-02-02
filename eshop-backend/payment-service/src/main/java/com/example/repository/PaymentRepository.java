package com.example.repository;

import com.example.model.Payment;
import com.example.model.PaymentMethod;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {

    Optional<Payment> findByOrderId(String orderId);

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByUserId(String userId);

    List<Payment> findByUserIdAndDeletedFalse(String userId);

    List<Payment> findByDeletedFalse();

    List<Payment> findByStatusAndDeletedFalse(Payment.PaymentStatus status);

    List<Payment> findByPaymentMethodAndDeletedFalse(PaymentMethod paymentMethod);

    List<Payment> findByPaidAtBetweenAndDeletedFalse(LocalDateTime startDate, LocalDateTime endDate);

    Long countByUserIdAndStatusAndDeletedFalse(String userId, Payment.PaymentStatus status);
}