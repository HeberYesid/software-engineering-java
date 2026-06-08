package co.edu.unbosque.calidad.refactored;

public class ShippingStage implements Stage<OrderContext> {
    @Override
    public OrderContext process(OrderContext context) {
        double shippingCost;
        if (context.express()) {
            shippingCost = 15.0d;
        } else if (context.subtotal() >= 100.0d) {
            shippingCost = 0.0d;
        } else {
            shippingCost = 5.99d;
        }
        return context.withShippingCost(shippingCost);
    }
}
