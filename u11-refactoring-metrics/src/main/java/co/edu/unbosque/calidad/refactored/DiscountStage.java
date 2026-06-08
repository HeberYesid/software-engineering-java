package co.edu.unbosque.calidad.refactored;

import co.edu.unbosque.calidad.original.CustomerRepository;
import java.util.Objects;

public class DiscountStage implements Stage<OrderContext> {
    private final CustomerRepository customerRepository;

    public DiscountStage(CustomerRepository customerRepository) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository is required");
    }

    @Override
    public OrderContext process(OrderContext context) {
        DiscountStrategy strategy = DiscountStrategies.fromCode(context.discountCode(), customerRepository);
        return context.withDiscountFactor(strategy.discountFactor(context.subtotal(), context.customerId()));
    }
}
