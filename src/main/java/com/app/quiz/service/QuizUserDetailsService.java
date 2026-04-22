package com.app.quiz.service;

import com.app.quiz.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class QuizUserDetailsService  implements UserDetailsService {
    private Map<String, User> users = new HashMap<>();
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public QuizUserDetailsService() {
        // Add sample users for testing
        registerUser("admin", "admin@example.com", "password123", "ROLE_ADMIN");
        registerUser("user", "user@example.com", "password123", "ROLE_USER");
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = users.get(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().replace("ROLE_", ""))
                .build();
    }

    public void registerUser(String username, String email, String password, String role) {
        if (users.containsKey(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        User user = new User(username, email, passwordEncoder.encode(password), role);
        users.put(username, user);
    }

    public User getUserByUsername(String username) {
        return users.get(username);
    }

    public Map<String, User> getAllUsers() {
        return new HashMap<>(users);
    }
}
