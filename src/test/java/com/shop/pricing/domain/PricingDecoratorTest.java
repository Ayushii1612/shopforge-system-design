package com.shop.pricing.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.shop.shared.domain.CouponId;
import com.shop.shared.domain.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class PricingDecoratorTest {

    @Test
    void appliesDiscountsThenTaxThenDelivery() {
        PriceComponent base = new BasePrice(Money.of("100.00", Currency.getInstance("USD")));
        PriceComponent withDiscount = new PercentageDiscount(base, new BigDecimal("10"), "10% off");
        PriceComponent withTax = new TaxDecorator(withDiscount, new BigDecimal("0.10"), "GST");
        PriceComponent withDelivery = new DeliveryFeeDecorator(withTax, Money.of("5.00", Currency.getInstance("USD")), "Delivery");

        assertThat(withDelivery.getPrice()).isEqualTo(Money.of("104.00", Currency.getInstance("USD")));
        assertThat(withDelivery.getBreakdown()).hasSize(4);
    }

    @Test
    void couponValidationRejectsExpiredOrBelowMinimum() {
        CouponValidator validator = new CouponValidator();
        Coupon valid = new Coupon(CouponId.random(), "SAVE10", Money.of("50.00", Currency.getInstance("USD")), Instant.now().plusSeconds(3600), false);
        Coupon expired = new Coupon(CouponId.random(), "SAVE10", Money.of("50.00", Currency.getInstance("USD")), Instant.now().minusSeconds(10), false);

        assertThat(validator.isValid(valid, Money.of("60.00", Currency.getInstance("USD")), Instant.now())).isTrue();
        assertThat(validator.isValid(expired, Money.of("60.00", Currency.getInstance("USD")), Instant.now())).isFalse();
        assertThat(validator.isValid(valid, Money.of("40.00", Currency.getInstance("USD")), Instant.now())).isFalse();
    }
}
