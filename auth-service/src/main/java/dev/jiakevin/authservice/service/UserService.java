package dev.jiakevin.authservice.service;

import dev.jiakevin.authservice.model.User;
import dev.jiakevin.authservice.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * user service
 *
 * @author jiakevin
 * @since 2025-12-23 23:07
 */
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(String email) {
        return this.userRepository.findByEmail(email);
    }
}
