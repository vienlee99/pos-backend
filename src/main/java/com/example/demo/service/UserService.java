package com.example.demo.service;

import com.example.demo.model.AppUser;
import com.example.demo.repository.AppUserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final AppUserRepository userRepo;

    @Transactional
    public AppUser register(String username, String rawPasswordHash, String fullName) {
        AppUser u = AppUser.builder()
                .username(username)
                .passwordHash(rawPasswordHash)
                .fullName(fullName)
                .role("USER")
                .build();
        return userRepo.save(u);
    }

    public Optional<AppUser> findByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    public Optional<AppUser> getCurrentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal() == null) {
            return Optional.empty();
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.User user) {
            return userRepo.findByUsername(user.getUsername());
        }
        return Optional.empty();
    }
}
