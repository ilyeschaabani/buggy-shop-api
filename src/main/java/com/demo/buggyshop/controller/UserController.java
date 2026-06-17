package com.demo.buggyshop.controller;

import com.demo.buggyshop.entity.User;
import com.demo.buggyshop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestParam String username,
                                          @RequestParam String email,
                                          @RequestParam String password) {
        return ResponseEntity.ok(userService.registerUser(username, email, password));
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllActiveUsers() {
        return ResponseEntity.ok(userService.getAllActiveUsers());
    }

    @PostMapping("/{id}/wallet/add")
    public ResponseEntity<User> addToWallet(@PathVariable Long id, @RequestParam Double amount) {
        return ResponseEntity.ok(userService.addToWallet(id, amount));
    }

    @PostMapping("/{id}/wallet/deduct")
    public ResponseEntity<User> deductFromWallet(@PathVariable Long id, @RequestParam Double amount) {
        return ResponseEntity.ok(userService.deductFromWallet(id, amount));
    }
}
