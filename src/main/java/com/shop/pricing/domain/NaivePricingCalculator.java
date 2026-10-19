package com.shop.pricing.domain;

public class NaivePricingCalculator {

    public double applyDiscount(double price, String couponCode) {
        if (couponCode == null) {
            return price;
        }

        if (couponCode.equals("SAVE10")) {
            return price * 0.90;
        }

        if (couponCode.equals("FLAT50")) {
            return price - 50.0;
        }

        if (couponCode.equals("VIP15")) {
            return price * 0.85;
        }

        return price;
    }
}
