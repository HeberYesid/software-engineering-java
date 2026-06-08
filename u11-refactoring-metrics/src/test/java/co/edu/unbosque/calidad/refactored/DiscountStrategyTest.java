package co.edu.unbosque.calidad.refactored;

import static org.assertj.core.api.Assertions.assertThat;

import co.edu.unbosque.calidad.original.CustomerRepository;
import org.junit.jupiter.api.Test;

class DiscountStrategyTest {

    private final CustomerRepository vipRepository = customerId -> true;
    private final CustomerRepository regularRepository = customerId -> false;

    @Test
    void fromCode_returnsPromo10Strategy() {
        assertThat(DiscountStrategies.fromCode("PROMO10", regularRepository).discountFactor(100.0d, "A-1"))
                .isEqualTo(0.10d);
    }

    @Test
    void fromCode_returnsPromo20Strategy() {
        assertThat(DiscountStrategies.fromCode("PROMO20", regularRepository).discountFactor(100.0d, "A-1"))
                .isEqualTo(0.20d);
    }

    @Test
    void fromCode_returnsVipStrategyForVipCustomer() {
        assertThat(DiscountStrategies.fromCode("VIP", vipRepository).discountFactor(100.0d, "VIP-1"))
                .isEqualTo(0.30d);
    }

    @Test
    void fromCode_returnsDefaultVipStrategyForRegularCustomer() {
        assertThat(DiscountStrategies.fromCode("VIP", regularRepository).discountFactor(100.0d, "REG-1"))
                .isEqualTo(0.05d);
    }

    @Test
    void fromCode_returnsNoDiscountWhenUnknown() {
        assertThat(DiscountStrategies.fromCode("UNKNOWN", regularRepository).discountFactor(100.0d, "REG-1"))
                .isZero();
    }
}
