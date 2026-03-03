package com.authService.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.authService.model.Admin;
import com.authService.repository.AdminRepository;

@Service
public class AuthService {

    @Autowired
    private AdminRepository repo;

    public String login(String username, String password) {

        Admin admin = repo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid username"));

        if (!admin.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }

        return JwtUtil.generateToken(username);
    }
}
