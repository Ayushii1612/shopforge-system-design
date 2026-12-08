package com.shop.cart.infrastructure;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.shop.cart.application.CartPort;
import com.shop.cart.domain.Cart;
import com.shop.cart.domain.CartItem;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CartControllerTest {

    private final UUID userUuid = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void getsUserCart() throws Exception {
        CartPort cartPort = Mockito.mock(CartPort.class);
        Cart cart = new Cart(new UserId(userUuid), List.of(new CartItem(
                Sku.of("MOUSE-01"),
                2,
                Money.of("49.99", Currency.getInstance("USD"))
        )));
        when(cartPort.loadActiveCart(any())).thenReturn(cart);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new CartController(cartPort))
                .build();

        mockMvc.perform(get("/api/v1/cart")
                        .header("X-User-Id", userUuid.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].sku").value("MOUSE-01"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void addsItemToCart() throws Exception {
        CartPort cartPort = Mockito.mock(CartPort.class);
        when(cartPort.loadActiveCart(any())).thenReturn(new Cart(new UserId(userUuid), List.of()));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new CartController(cartPort))
                .build();

        mockMvc.perform(post("/api/v1/cart/items")
                        .header("X-User-Id", userUuid.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"MOUSE-01\",\"quantity\":2,\"unitPrice\":49.99,\"currency\":\"USD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].sku").value("MOUSE-01"));
    }
}
