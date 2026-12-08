package com.shop.shipping.application;

import com.shop.shipping.domain.ShippingMethod;
import com.shop.shipping.domain.ShippingQuote;

public interface ShippingPort {
    ShippingQuote quote(String address, ShippingMethod method);
}
