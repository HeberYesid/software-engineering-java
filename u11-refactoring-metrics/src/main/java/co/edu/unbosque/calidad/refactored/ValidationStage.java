package co.edu.unbosque.calidad.refactored;

import java.util.Objects;

public class ValidationStage implements Stage<OrderContext> {
    @Override
    public OrderContext process(OrderContext context) {
        Objects.requireNonNull(context.customerId(), "customerId requerido");
        Objects.requireNonNull(context.shippingAddress(), "shippingAddress requerido");
        if (context.customerId().isBlank()) {
            throw new IllegalArgumentException("customerId requerido");
        }
        if (context.shippingAddress().isBlank()) {
            throw new IllegalArgumentException("shippingAddress requerido");
        }
        if (context.items() == null || context.items().isEmpty()) {
            throw new IllegalArgumentException("items vacíos");
        }
        return context;
    }
}
