package co.edu.unbosque.calidad.refactored;

import co.edu.unbosque.calidad.original.OrderRecord;
import co.edu.unbosque.calidad.original.OrderStore;
import java.util.Objects;

public class PersistStage implements Stage<OrderContext> {
    private final OrderStore orderStore;

    public PersistStage(OrderStore orderStore) {
        this.orderStore = Objects.requireNonNull(orderStore, "orderStore is required");
    }

    @Override
    public OrderContext process(OrderContext context) {
        orderStore.save(new OrderRecord(context.customerId(), context.total(), context.shippingAddress()));
        return context;
    }
}
