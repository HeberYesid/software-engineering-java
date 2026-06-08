package co.edu.unbosque.calidad.refactored;

import co.edu.unbosque.calidad.original.CustomerRepository;
import co.edu.unbosque.calidad.original.OrderStore;

public class OrderPipeline {
    private final Stage<OrderContext> pipeline;

    public OrderPipeline(Stage<OrderContext> pipeline) {
        this.pipeline = pipeline;
    }

    public static OrderPipeline defaultPipeline(CustomerRepository customerRepository, OrderStore orderStore) {
        Stage<OrderContext> pipeline = new ValidationStage()
                .then(new SubtotalStage())
                .then(new DiscountStage(customerRepository))
                .then(new ShippingStage())
                .then(new PaymentStage())
                .then(new PersistStage(orderStore));
        return new OrderPipeline(pipeline);
    }

    public OrderContext execute(OrderContext context) {
        return pipeline.process(context);
    }
}
