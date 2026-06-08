package co.edu.unbosque.calidad.refactored;

@FunctionalInterface
public interface DiscountStrategy {
    double discountFactor(double subtotal, String customerId);
}
