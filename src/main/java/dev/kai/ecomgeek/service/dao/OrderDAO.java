package dev.kai.ecomgeek.service.dao;

import dev.kai.ecomgeek.dto.request.OrderRequest;
import dev.kai.ecomgeek.dto.response.OrderResponse;
import dev.kai.ecomgeek.model.Order;
import dev.kai.ecomgeek.model.OrderItem;

import java.util.List;

public interface OrderDAO {
    OrderResponse createOrder(Long userId, OrderRequest request);
    List<OrderItem> createOrderItems(Order order, List<OrderRequest.OrderItemRequest> itemRequests);
}
