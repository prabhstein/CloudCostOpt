package com.example.modernauth.service;

import com.example.modernauth.model.AppUser;
import com.example.modernauth.model.AuthProvider;
import com.example.modernauth.repository.UserRepository;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerLocalUser(RegistrationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        AppUser user = new AppUser();
        user.setName(request.getName());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setProvider(AuthProvider.LOCAL);
        userRepository.save(user);
    }

    @Transactional
    public void ensureGoogleUserExists(String email, String fullName) {
        userRepository.findByUsername(email).orElseGet(() -> {
            AppUser user = new AppUser();
            user.setName(fullName == null || fullName.isBlank() ? email : fullName);
            user.setUsername(email);
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setProvider(AuthProvider.GOOGLE);
            return userRepository.save(user);
        });
    }

    @Transactional(readOnly = true)
    public String resolveDisplayName(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof OAuth2User oAuth2User) {
            String email = oAuth2User.getAttribute("email");
            String googleName = oAuth2User.getAttribute("name");

            if (email != null && !email.isBlank()) {
                return userRepository.findByUsername(email)
                        .map(AppUser::getName)
                        .orElse(googleName != null && !googleName.isBlank() ? googleName : email);
            }

            if (googleName != null && !googleName.isBlank()) {
                return googleName;
            }
        }

        return userRepository.findByUsername(authentication.getName())
                .map(AppUser::getName)
                .orElse(authentication.getName());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles("USER")
                .build();
    }
}
