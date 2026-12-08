package com.shop.user.application;

import com.shop.user.domain.User;
import com.shop.shared.domain.UserId;
import java.util.Optional;

public interface UserPort {
    User save(User user);

    Optional<User> findByEmail(String email);

    Optional<User> findById(UserId id);
}
