package com.shop.cart.infrastructure;

import java.util.List;

public record CartResponseDto(List<CartItemResponseDto> items) {
}
