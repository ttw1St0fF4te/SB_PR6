package com.example.pr6.service;

import com.example.pr6.model.Role;
import com.example.pr6.model.User;
import com.example.pr6.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void registerUser(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Пользователь с таким именем уже существует");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // Default role if not set
        if (user.getRole() == null) {
            user.setRole(Role.USER);
        }
        userRepository.save(user);
    }

    public java.util.List<User> getAllUsers() { return userRepository.findAll(); }
    public User getUserById(Long id) { return userRepository.findById(id).orElse(null); }
    public User updateUser(User user) { 
        // If password is changed, encode it. 
        // For simplicity, assuming we handle password separately or send it encoded/raw.
        // Let's just save.
        return userRepository.save(user); 
    }
    public void deleteUser(Long id) { userRepository.deleteById(id); }
}
