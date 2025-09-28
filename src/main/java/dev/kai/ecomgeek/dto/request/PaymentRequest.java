package dev.kai.ecomgeek.dto.request;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {
    @NotNull(message = "Order ID is required")
    private Long orderId;

    private String transactionId;
}
