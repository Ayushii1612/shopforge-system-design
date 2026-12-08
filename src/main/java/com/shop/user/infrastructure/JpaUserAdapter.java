package com.shop.user.infrastructure;

import com.shop.shared.domain.UserId;
import com.shop.user.application.UserPort;
import com.shop.user.domain.User;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class JpaUserAdapter implements UserPort {
    private final UserRepository repository;

    public JpaUserAdapter(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        UserEntity entity = repository.findById(user.getId().value())
                .orElseGet(() -> new UserEntity(
                        user.getId().value(),
                        user.getEmail(),
                        user.getPasswordHash(),
                        user.getRole(),
                        user.isActive()
                ))
                ;
        repository.save(entity);
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(UserId id) {
        return repository.findById(id.value()).map(this::toDomain);
    }

    private User toDomain(UserEntity entity) {
        User user = new User(
                new UserId(entity.getId()),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getRole()
        );
        if (!entity.isActive()) {
            user.deactivate();
        }
        return user;
    }
}
