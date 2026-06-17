package com.demo.buggyshop.service;

import com.demo.buggyshop.entity.User;
import com.demo.buggyshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User registerUser(String username, String email, String password) {
        // BUG 8: does NOT check if email already exists before saving
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password); // BUG 9: stores password in plain text (no hashing)
        user.setRole(User.Role.CUSTOMER);
        user.setWalletBalance(0.0);
        user.setCreatedAt(LocalDateTime.now());
        user.setActive(true);

        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User addToWallet(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // BUG 10: accepts negative amounts (allows draining wallet with addToWallet)
        user.setWalletBalance(user.getWalletBalance() + amount);

        return userRepository.save(user);
    }

    public User deductFromWallet(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // BUG 11: no check if balance is sufficient before deducting
        user.setWalletBalance(user.getWalletBalance() - amount);

        return userRepository.save(user);
    }

    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(false);
        userRepository.save(user);
    }

    public List<User> getAllActiveUsers() {
        // BUG 12: returns ALL users, not just active ones
        return userRepository.findAll();
    }

    public boolean authenticateUser(String email, String password) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return false;
        }
        // BUG 13: plain text password comparison (no BCrypt)
        // BUG 14: does not check if user is active
        return user.getPassword().equals(password);
    }
}
