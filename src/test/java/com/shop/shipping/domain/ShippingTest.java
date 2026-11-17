package com.shop.shipping.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.shared.domain.Money;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class ShippingTest {

    @Test
    void quotesStandardShippingForDomesticAddress() {
        ShippingQuote quote = new ShippingQuote(
                ShippingMethod.STANDARD,
                Money.of("7.99", Currency.getInstance("USD")),
                3
        );

        assertThat(quote.method()).isEqualTo(ShippingMethod.STANDARD);
        assertThat(quote.cost()).isEqualTo(Money.of("7.99", Currency.getInstance("USD")));
        assertThat(quote.etaDays()).isEqualTo(3);
    }

    @Test
    void rejectsShippingWithNegativeCosts() {
        assertThatThrownBy(() -> new ShippingQuote(
                ShippingMethod.EXPRESS,
                Money.of("-1.00", Currency.getInstance("USD")),
                1
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
