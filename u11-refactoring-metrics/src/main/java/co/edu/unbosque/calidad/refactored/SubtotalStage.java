package co.edu.unbosque.calidad.refactored;

public class SubtotalStage implements Stage<OrderContext> {
    @Override
    public OrderContext process(OrderContext context) {
        double subtotal = context.items().stream()
                .peek(this::validateItem)
                .mapToDouble(item -> item.price() * item.quantity())
                .sum();
        return context.withSubtotal(subtotal);
    }

    private void validateItem(OrderItem item) {
        if (item.price() < 0.0d || item.quantity() < 1) {
            throw new IllegalArgumentException("item inválido");
        }
    }
}
