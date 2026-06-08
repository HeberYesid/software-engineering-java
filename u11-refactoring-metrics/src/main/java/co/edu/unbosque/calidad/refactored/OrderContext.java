package co.edu.unbosque.calidad.refactored;

import java.util.List;

public record OrderContext(
        String customerId,
        List<OrderItem> items,
        String discountCode,
        PaymentType paymentType,
        String shippingAddress,
        boolean express,
        double subtotal,
        double discountFactor,
        double shippingCost,
        double total) {

    public static OrderContext of(String customerId,
                                  List<OrderItem> items,
                                  String discountCode,
                                  PaymentType paymentType,
                                  String shippingAddress,
                                  boolean express) {
        return new OrderContext(customerId, items, discountCode, paymentType, shippingAddress, express, 0.0d, 0.0d, 0.0d, 0.0d);
    }

    public OrderContext withSubtotal(double subtotalValue) {
        return new OrderContext(customerId, items, discountCode, paymentType, shippingAddress, express, subtotalValue, discountFactor, shippingCost, total);
    }

    public OrderContext withDiscountFactor(double discountFactorValue) {
        return new OrderContext(customerId, items, discountCode, paymentType, shippingAddress, express, subtotal, discountFactorValue, shippingCost, total);
    }

    public OrderContext withShippingCost(double shippingCostValue) {
        return new OrderContext(customerId, items, discountCode, paymentType, shippingAddress, express, subtotal, discountFactor, shippingCostValue, total);
    }

    public OrderContext withTotal(double totalValue) {
        return new OrderContext(customerId, items, discountCode, paymentType, shippingAddress, express, subtotal, discountFactor, shippingCost, totalValue);
    }
}
