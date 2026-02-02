package com.example.repository;

import com.example.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends MongoRepository<Order, String> {

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByUserId(String userId);

    List<Order> findByUserIdAndDeletedFalse(String userId);

    List<Order> findByDeletedFalse();

    List<Order> findByStatusAndDeletedFalse(Order.OrderStatus status);

    List<Order> findByPaymentStatusAndDeletedFalse(Order.PaymentStatus paymentStatus);

    List<Order> findByUserIdAndStatusAndDeletedFalse(String userId, Order.OrderStatus status);

    List<Order> findByCreatedAtBetweenAndDeletedFalse(LocalDateTime startDate, LocalDateTime endDate);

    Long countByUserIdAndDeletedFalse(String userId);
}