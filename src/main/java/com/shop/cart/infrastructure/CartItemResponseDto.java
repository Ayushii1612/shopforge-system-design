package com.shop.cart.infrastructure;

import java.math.BigDecimal;

public record CartItemResponseDto(String sku, int quantity, BigDecimal unitPrice, String currency, BigDecimal lineTotal) {
}
