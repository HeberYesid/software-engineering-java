package co.edu.unbosque.calidad.refactored;

import co.edu.unbosque.calidad.original.CustomerRepository;
import java.util.Objects;

public final class DiscountStrategies {
    private DiscountStrategies() {
    }

    public static DiscountStrategy fixed(double factor) {
        return (subtotal, customerId) -> factor;
    }

    public static DiscountStrategy vip(CustomerRepository repository, double vipFactor, double defaultFactor) {
        Objects.requireNonNull(repository, "repository is required");
        return (subtotal, customerId) -> repository.isVip(customerId) ? vipFactor : defaultFactor;
    }

    public static DiscountStrategy noDiscount() {
        return (subtotal, customerId) -> 0.0d;
    }

    public static DiscountStrategy fromCode(String code, CustomerRepository repository) {
        String normalizedCode = code == null ? "" : code;
        return switch (normalizedCode) {
            case "PROMO10" -> fixed(0.10d);
            case "PROMO20" -> fixed(0.20d);
            case "VIP" -> vip(repository, 0.30d, 0.05d);
            default -> noDiscount();
        };
    }
}
