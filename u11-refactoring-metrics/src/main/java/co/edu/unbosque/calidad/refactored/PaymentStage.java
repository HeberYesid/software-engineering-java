package co.edu.unbosque.calidad.refactored;

public class PaymentStage implements Stage<OrderContext> {
    @Override
    public OrderContext process(OrderContext context) {
        double discountedTotal = context.subtotal() * (1 - context.discountFactor()) + context.shippingCost();
        double finalTotal = switch (context.paymentType()) {
            case DEBIT -> discountedTotal;
            case CREDIT -> discountedTotal * 1.03d;
            case CRYPTO -> discountedTotal * 0.98d;
        };
        return context.withTotal(finalTotal);
    }
}
