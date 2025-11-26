package com.example.musicservice.service;

import com.example.musicservice.model.User;
import com.example.musicservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class UserRegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$");

    @Transactional
    public User registerUser(String username, String email, String password, List<String> roles) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }

        if (!isPasswordStrong(password)) {
            throw new IllegalArgumentException("Password does not meet security requirements");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRoles(roles != null ? roles : List.of("USER"));
        user.setEnabled(true);

        return userRepository.save(user);
    }

    public boolean isPasswordStrong(String password) {
        return password != null &&
                password.length() >= 8 &&
                PASSWORD_PATTERN.matcher(password).matches();
    }

    public List<String> getPasswordRequirements() {
        return List.of(
                "Minimum 8 characters",
                "At least one digit",
                "At least one special character"
        );
    }
}