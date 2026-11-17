package com.shop.user.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.shared.domain.UserId;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void registersActiveCustomer() {
        User user = new User(
                UserId.random(),
                "customer@example.com",
                "hashed-password",
                UserRole.CUSTOMER
        );

        assertThat(user.getEmail()).isEqualTo("customer@example.com");
        assertThat(user.isActive()).isTrue();
        assertThat(user.getRole()).isEqualTo(UserRole.CUSTOMER);
    }

    @Test
    void rejectsInvalidEmailAndBlankPasswordHash() {
        assertThatThrownBy(() -> new User(
                UserId.random(),
                "not-an-email",
                "hashed-password",
                UserRole.CUSTOMER
        )).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new User(
                UserId.random(),
                "customer@example.com",
                " ",
                UserRole.CUSTOMER
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
