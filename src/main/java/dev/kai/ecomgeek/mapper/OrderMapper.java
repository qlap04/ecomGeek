package dev.kai.ecomgeek.mapper;

import dev.kai.ecomgeek.dto.response.OrderResponse;
import dev.kai.ecomgeek.model.Order;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderMapper {
    ModelMapper modelMapper;

    public OrderResponse toOrderResponse(Order order) {
        List<OrderResponse.OrderItem> itemDTOs = order.getOrderItems().stream()
                .map(item -> OrderResponse.OrderItem.builder()
                        .productName(item.getProduct().getName())
                        .size(item.getSize())
                        .color(item.getColor())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus())
                .subtotal(order.getSubtotal())
                .shippingFee(order.getShippingFee())
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .items(itemDTOs)
                .build();
    }
}
