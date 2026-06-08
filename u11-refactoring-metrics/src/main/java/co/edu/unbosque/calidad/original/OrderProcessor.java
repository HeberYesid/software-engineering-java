package co.edu.unbosque.calidad.original;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class OrderProcessor {
    private final CustomerRepository customerRepository;
    private final OrderStore orderStore;

    public OrderProcessor(CustomerRepository customerRepository, OrderStore orderStore) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository is required");
        this.orderStore = Objects.requireNonNull(orderStore, "orderStore is required");
    }

    @SuppressWarnings("unchecked")
    public double processOrder(String customerId,
                               List<Map<String, Object>> items,
                               String discountCode,
                               String paymentType,
                               String shippingAddress,
                               boolean express) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customerId requerido");
        }
        if (shippingAddress == null || shippingAddress.isBlank()) {
            throw new IllegalArgumentException("shippingAddress requerido");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("items vacíos");
        }

        double discount = 0.0;
        if ("PROMO10".equals(discountCode)) {
            discount = 0.10;
        } else if ("PROMO20".equals(discountCode)) {
            discount = 0.20;
        } else if ("VIP".equals(discountCode)) {
            if (customerRepository.isVip(customerId)) {
                discount = 0.30;
            } else {
                discount = 0.05;
            }
        }

        double subtotal = 0.0;
        for (Map<String, Object> item : items) {
            Object priceObject = item.get("price");
            Object quantityObject = item.get("quantity");
            if (!(priceObject instanceof Double price)) {
                throw new IllegalArgumentException("price debe ser Double");
            }
            if (!(quantityObject instanceof Integer quantity)) {
                throw new IllegalArgumentException("quantity debe ser Integer");
            }
            if (price < 0.0 || quantity < 1) {
                throw new IllegalArgumentException("item inválido");
            }
            subtotal += price * quantity;
        }

        double shipping = 0.0;
        if (express) {
            shipping = 15.0;
        } else if (subtotal >= 100.0) {
            shipping = 0.0;
        } else {
            shipping = 5.99;
        }

        double total = subtotal * (1 - discount) + shipping;
        if ("CREDIT".equals(paymentType)) {
            total *= 1.03;
        } else if ("CRYPTO".equals(paymentType)) {
            total *= 0.98;
        } else if (!"DEBIT".equals(paymentType)) {
            throw new IllegalArgumentException("paymentType inválido");
        }

        orderStore.save(new OrderRecord(customerId, total, shippingAddress));
        return total;
    }
}
