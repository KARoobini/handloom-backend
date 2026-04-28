package com.backend.service;



import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.backend.entity.User;
import com.backend.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private EmailService emailService;

    public User register(User user) {
        user.setVerified(false);
        user.setToken(UUID.randomUUID().toString());
        repo.save(user);

        emailService.sendVerificationEmail(user.getEmail(), user.getToken());
        return user;
    }

    public User verify(String token) {
        User user = repo.findByToken(token);
        if (user != null) {
            user.setVerified(true);
            repo.save(user);
        }
        return user;
    }

    public User login(String email, String password) {
        User user = repo.findByEmail(email);
        if (user != null && user.getPassword().equals(password) && user.isVerified()) {
            return user;
        }
        return null;
    }
}