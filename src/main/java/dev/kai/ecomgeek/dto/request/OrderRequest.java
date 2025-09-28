package dev.kai.ecomgeek.dto.request;

import dev.kai.ecomgeek.enums.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Order creation request")
public class OrderRequest {

    @Schema(description = "List of order items", example = "[{\"productId\": 1, \"quantity\": 2, \"size\": \"M\", \"color\": \"blue\"}]")
    @NotEmpty(message = "INVALID_ORDER_ITEMS_EMPTY")
    @Valid
    private List<OrderItemRequest> items;

    @Schema(description = "Payment method for the order", example = "CREDIT_CARD")
    @NotNull(message = "INVALID_PAYMENT_METHOD_REQUIRED")
    private PaymentMethod paymentMethod;

    @Schema(description = "Shipping address ID", example = "1")
    @NotNull(message = "INVALID_SHIPPING_ADDRESS_REQUIRED")
    @Positive(message = "INVALID_SHIPPING_ADDRESS_ID")
    private Long shippingAddressId;

    @Schema(description = "Voucher codes to apply (optional)", example = "[\"SUMMER2024\", \"NEWCUSTOMER\"]")
    private List<String> voucherCodes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Order item details")
    public static class OrderItemRequest {

        @Schema(description = "Product ID", example = "1")
        @NotNull(message = "INVALID_PRODUCT_ID_REQUIRED")
        @Positive(message = "INVALID_PRODUCT_ID")
        private Long productId;

        @Schema(description = "Quantity of the product", example = "2")
        @NotNull(message = "INVALID_QUANTITY_REQUIRED")
        @Positive(message = "INVALID_QUANTITY_POSITIVE")
        @Max(value = 999, message = "INVALID_QUANTITY_TOO_LARGE")
        private Integer quantity;

        @Schema(description = "Product size (optional)", example = "M")
        @Size(max = 10, message = "INVALID_SIZE_TOO_LONG")
        private String size;

        @Schema(description = "Product color (optional)", example = "blue")
        @Size(max = 30, message = "INVALID_COLOR_TOO_LONG")
        private String color;
    }
}