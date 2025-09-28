package dev.kai.ecomgeek.controller;

import dev.kai.ecomgeek.dto.request.OrderRequest;
import dev.kai.ecomgeek.dto.response.ApiResponse;
import dev.kai.ecomgeek.dto.response.OrderResponse;
import dev.kai.ecomgeek.service.impl.OrderServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Validated
@Tag(name = "Order", description = "Order management")
public class OrderController {

    private final OrderServiceImpl orderService;

    @Operation(
            summary = "Create new order",
            description = "Create a new order with specified items and payment method")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAuthority('PRIVILEGE_CREATE_ORDER')")
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderRequest request) {

        OrderResponse order = orderService.createOrder(request);

        ApiResponse<OrderResponse> response = ApiResponse.success(order, "Order created successfully");

        return ResponseEntity.ok(response);
    }
}