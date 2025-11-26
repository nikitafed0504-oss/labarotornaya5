package com.example.musicservice.config;

import com.example.musicservice.model.User;
import com.example.musicservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        log.info("=== Проверка данных в базе ===");

        List<User> users = userRepository.findAll();
        log.info("Найдено пользователей: {}", users.size());

        for (User user : users) {
            log.info("Пользователь: {} ({}), роли: {}, пароль: {}",
                    user.getUsername(), user.getEmail(), user.getRoles(), user.getPassword());

            // Проверка пароля
            boolean passwordMatches = passwordEncoder.matches("password123", user.getPassword());
            log.info("Пароль 'password123' совпадает: {}", passwordMatches);
        }

        log.info("=== Проверка завершена ===");
    }
}