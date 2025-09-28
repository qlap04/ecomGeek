package dev.kai.ecomgeek.service.impl;

import dev.kai.ecomgeek.enums.VoucherType;
import dev.kai.ecomgeek.model.Order;
import dev.kai.ecomgeek.model.OrderItem;
import dev.kai.ecomgeek.model.Voucher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class OrderCalculationService {

    private static final BigDecimal SHIPPING_FEE = new BigDecimal("30000");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("500000"); // 500k VND

    public void calculateOrderAmounts(Order order) {
        // Calculate subtotal
        BigDecimal subtotal = order.getOrderItems().stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setSubtotal(subtotal);

        // Calculate category discount
        BigDecimal categoryDiscount = calculateCategoryDiscount(order);
        order.setCategoryDiscount(categoryDiscount);

        // Calculate voucher discount
        BigDecimal voucherDiscount = calculateVoucherDiscount(order, subtotal);
        order.setVoucherDiscount(voucherDiscount);

        // Total discount
        BigDecimal totalDiscount = categoryDiscount.add(voucherDiscount);
        order.setDiscountAmount(totalDiscount);

        // Shipping fee
        BigDecimal shippingFee = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO : SHIPPING_FEE;
        order.setShippingFee(shippingFee);

        // Total amount
        BigDecimal totalAmount = subtotal
                .subtract(totalDiscount)
                .add(shippingFee)
                .max(BigDecimal.ZERO);
        order.setTotalAmount(totalAmount);
    }

    private BigDecimal calculateCategoryDiscount(Order order) {
        BigDecimal discount = BigDecimal.ZERO;

        for (OrderItem item : order.getOrderItems()) {
            Double categoryDiscountPercentage = item.getProduct().getCategory().getDiscountPercentage();
            if (categoryDiscountPercentage != null && categoryDiscountPercentage > 0) {
                BigDecimal itemDiscount = item.getTotalPrice()
                        .multiply(BigDecimal.valueOf(categoryDiscountPercentage))
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                discount = discount.add(itemDiscount);
            }
        }

        return discount;
    }

    private BigDecimal calculateVoucherDiscount(Order order, BigDecimal subtotal) {
        if (order.getAppliedVouchers() == null || order.getAppliedVouchers().isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalVoucherDiscount = BigDecimal.ZERO;

        for (Voucher voucher : order.getAppliedVouchers()) {
            if (voucher.getMinOrderValue() != null && subtotal.compareTo(voucher.getMinOrderValue()) < 0) {
                continue; // Skip if minimum order value not met
            }

            BigDecimal discount = BigDecimal.ZERO;

            if (voucher.getType() == VoucherType.PERCENTAGE) {
                discount = subtotal
                        .multiply(voucher.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

                if (voucher.getMaxDiscount() != null) {
                    discount = discount.min(voucher.getMaxDiscount());
                }
            } else if (voucher.getType() == VoucherType.FIXED_AMOUNT) {
                discount = voucher.getDiscountValue();
            }

            totalVoucherDiscount = totalVoucherDiscount.add(discount);
        }

        return totalVoucherDiscount;
    }
}
