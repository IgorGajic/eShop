package com.example.mapper;

import com.example.dto.request.OrderRequestDTO;
import com.example.dto.response.OrderResponseDTO;
import com.example.model.Order;
import com.example.model.OrderItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper for Order entity and DTOs
 */
@Component
public class OrderMapper {

    public Order toEntity(OrderRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Order order = new Order();
        order.setShippingAddress(dto.getShippingAddress());
        order.setBillingAddress(dto.getBillingAddress());
        order.setPaymentMethod(dto.getPaymentMethod());

        return order;
    }

    public OrderResponseDTO toResponseDTO(Order entity) {
        if (entity == null) {
            return null;
        }

        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(entity.getId());
        dto.setOrderNumber(entity.getOrderNumber());
        dto.setUserId(entity.getUserId());
        dto.setStatus(entity.getStatus());
        dto.setPaymentStatus(entity.getPaymentStatus());
        dto.setPaymentMethod(entity.getPaymentMethod());
        dto.setSubtotal(entity.getSubtotal());
        dto.setTax(entity.getTax());
        dto.setShippingCost(entity.getShippingCost());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setShippingAddress(entity.getShippingAddress());
        dto.setBillingAddress(entity.getBillingAddress());
        dto.setEstimatedDeliveryDate(entity.getEstimatedDeliveryDate());
        dto.setEstimatedDeliveryDate(entity.getEstimatedDeliveryDate());
        dto.setDeliveredDate(entity.getDeliveredDate());
        dto.setTrackingNumber(entity.getTrackingNumber());
        dto.setNotes(entity.getNotes());

        // Map order items
        if (entity.getItems() != null) {
            dto.setItems(entity.getItems().stream()
                    .map(this::mapOrderItemToDTO)
                    .collect(Collectors.toList()));
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    private OrderResponseDTO.OrderItemDTO mapOrderItemToDTO(OrderItem item) {
        if (item == null) {
            return null;
        }

        OrderResponseDTO.OrderItemDTO dto = new OrderResponseDTO.OrderItemDTO();
        dto.setProductId(item.getProductId());
        dto.setProductName(item.getProductName());
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice());
        dto.setSubtotal(item.getSubtotal());

        return dto;
    }
}
