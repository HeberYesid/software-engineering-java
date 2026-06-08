package co.edu.unbosque.calidad.original;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OrderProcessorTest {

    @Test
    void processOrder_appliesDiscountShippingAndCreditFee() {
        CustomerRepository customerRepository = customerId -> false;
        InMemoryOrderStore orderStore = new InMemoryOrderStore();
        OrderProcessor processor = new OrderProcessor(customerRepository, orderStore);

        double total = processor.processOrder(
                "C-1",
                List.of(
                        Map.of("price", 20.0d, "quantity", 2),
                        Map.of("price", 10.0d, "quantity", 1)
                ),
                "PROMO10",
                "CREDIT",
                "Cra 1 # 2-3",
                false
        );

        assertThat(total).isEqualTo(52.5197d);
        assertThat(orderStore.savedOrders()).hasSize(1);
        assertThat(orderStore.savedOrders().get(0).total()).isEqualTo(52.5197d);
    }

    @Test
    void processOrder_throwsWhenCustomerIdIsBlank() {
        OrderProcessor processor = new OrderProcessor(customerId -> false, new InMemoryOrderStore());

        assertThatThrownBy(() -> processor.processOrder(" ", List.of(Map.of("price", 10.0d, "quantity", 1)), null, "DEBIT", "X", false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("customerId");
    }

    @Test
    void processOrder_usesVipPathWhenCodeIsVip() {
        CustomerRepository customerRepository = customerId -> true;
        OrderProcessor processor = new OrderProcessor(customerRepository, new InMemoryOrderStore());

        double total = processor.processOrder(
                "VIP-9",
                List.of(Map.of("price", 100.0d, "quantity", 1)),
                "VIP",
                "CRYPTO",
                "Av 10",
                false
        );

        assertThat(total).isEqualTo(68.6d);
    }
}
