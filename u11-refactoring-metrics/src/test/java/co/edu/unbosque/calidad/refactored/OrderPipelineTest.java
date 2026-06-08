package co.edu.unbosque.calidad.refactored;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.edu.unbosque.calidad.original.CustomerRepository;
import co.edu.unbosque.calidad.original.InMemoryOrderStore;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderPipelineTest {

    @Test
    void execute_processesOrderEndToEnd() {
        CustomerRepository repository = customerId -> false;
        InMemoryOrderStore orderStore = new InMemoryOrderStore();
        OrderPipeline pipeline = OrderPipeline.defaultPipeline(repository, orderStore);
        OrderContext context = OrderContext.of(
                "C-55",
                List.of(new OrderItem("Keyboard", 25.0d, 2), new OrderItem("Mouse", 10.0d, 1)),
                "PROMO20",
                PaymentType.CREDIT,
                "Calle 8",
                false
        );

        OrderContext result = pipeline.execute(context);

        assertThat(result.subtotal()).isEqualTo(60.0d);
        assertThat(result.discountFactor()).isEqualTo(0.20d);
        assertThat(result.shippingCost()).isEqualTo(5.99d);
        assertThat(result.total()).isCloseTo(55.6097d, org.assertj.core.data.Offset.offset(0.0001d));
        assertThat(orderStore.savedOrders()).hasSize(1);
    }

    @Test
    void execute_throwsWhenItemsAreMissing() {
        OrderPipeline pipeline = OrderPipeline.defaultPipeline(customerId -> false, new InMemoryOrderStore());
        OrderContext context = OrderContext.of("C-1", List.of(), null, PaymentType.DEBIT, "Addr", false);

        assertThatThrownBy(() -> pipeline.execute(context))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("items");
    }

    @Test
    void execute_appliesExpressShippingAndCryptoDiscount() {
        OrderPipeline pipeline = OrderPipeline.defaultPipeline(customerId -> false, new InMemoryOrderStore());
        OrderContext context = OrderContext.of(
                "C-2",
                List.of(new OrderItem("Laptop", 100.0d, 1)),
                null,
                PaymentType.CRYPTO,
                "Addr",
                true
        );

        OrderContext result = pipeline.execute(context);

        assertThat(result.shippingCost()).isEqualTo(15.0d);
        assertThat(result.total()).isEqualTo(112.7d);
    }
}
