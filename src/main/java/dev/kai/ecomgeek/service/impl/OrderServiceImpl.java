package dev.kai.ecomgeek.service.impl;

import dev.kai.ecomgeek.dto.request.OrderRequest;
import dev.kai.ecomgeek.dto.response.OrderNotificationMessage;
import dev.kai.ecomgeek.dto.response.OrderResponse;
import dev.kai.ecomgeek.enums.OrderStatus;
import dev.kai.ecomgeek.enums.PaymentMethod;
import dev.kai.ecomgeek.exception.BusinessException;
import dev.kai.ecomgeek.exception.ErrorCode;
import dev.kai.ecomgeek.mapper.OrderMapper;
import dev.kai.ecomgeek.model.*;
import dev.kai.ecomgeek.repository.*;
import dev.kai.ecomgeek.util.OrderNumberGenerator;
import dev.kai.ecomgeek.util.SecurityContextUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl {
    OrderRepository orderRepository;
    ProductRepository productRepository;
    AddressRepository addressRepository;
    VoucherRepository voucherRepository;
    UserRepository userRepository;
    OrderCalculationService calculationService;
    NotificationService notificationService;
    OrderMapper orderMapper;
    SecurityContextUtil securityContextUtil;
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Long userId = securityContextUtil.getCurrentUserId();

        User user = userRepository.findByIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, userId));

        Address shippingAddress = addressRepository.findByIdAndIsDeletedFalse(request.getShippingAddressId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ADDRESS_NOT_FOUND, request.getShippingAddressId()));


        if (!shippingAddress.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.ADDRESS_INVALID);
        }

        // Create order with COD payment method
        Order order = Order.builder()
                .orderNumber(OrderNumberGenerator.generate())
                .user(user)
                .shippingAddress(shippingAddress)
                .paymentMethod(PaymentMethod.CASH_ON_DELIVERY)
                .status(OrderStatus.CONFIRMED)
                .orderItems(new ArrayList<>())
                .build();

        // Process order items
        List<OrderItem> orderItems = createOrderItems(order, request.getItems());
        order.setOrderItems(orderItems);

        // Apply vouchers
        if (request.getVoucherCodes() != null && !request.getVoucherCodes().isEmpty()) {
            List<Voucher> vouchers = voucherRepository.findByCodeIn(request.getVoucherCodes());
            order.setAppliedVouchers(vouchers);
        }

        // Calculate order amounts
        calculationService.calculateOrderAmounts(order);

        // Update product stock
        for (OrderItem item : orderItems) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully: {}", savedOrder.getOrderNumber());

        // Send notification via RabbitMQ
        OrderNotificationMessage notification = OrderNotificationMessage.builder()
                .orderId(savedOrder.getId())
                .orderNumber(savedOrder.getOrderNumber())
                .userId(savedOrder.getUser().getId())
                .userEmail(savedOrder.getUser().getEmail())
                .userName(savedOrder.getUser().getName())
                .totalAmount(savedOrder.getTotalAmount())
                .status(savedOrder.getStatus().toString())
                .createdAt(savedOrder.getCreatedAt())
                .build();

        notificationService.sendOrderNotification(notification);
        return orderMapper.toOrderResponse(savedOrder);
    }

    private List<OrderItem> createOrderItems(Order order, List<OrderRequest.OrderItemRequest> itemRequests) {
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderRequest.OrderItemRequest itemRequest : itemRequests) {
            Product product = productRepository.findByIdAndIsDeletedFalse(itemRequest.getProductId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, itemRequest.getProductId()));

            // Validate stock
            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new BusinessException(ErrorCode.PRODUCT_OUT_OF_STOCK, product.getName());
            }

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .size(itemRequest.getSize())
                    .color(itemRequest.getColor())
                    .unitPrice(product.getPrice())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())))
                    .build();

            orderItems.add(orderItem);
        }

        return orderItems;
    }
}