package com.example.myproject.Service;

import com.example.myproject.Model.User;
import com.example.myproject.Repostiory.UserRepository;
import com.example.myproject.dto.RegisterRequest;
import com.example.myproject.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

//    // ✅ Returns JWT token on success, null on failure
//    public String login(String username, String password) {
//        return userRepository.findByUsername(username)
//                .filter(user -> passwordEncoder.matches(password, user.getPassword()))
//                .map(user -> jwtUtil.generateToken(user.getUsername()))
//                .orElse(null);
//    }
    public Map<String, String> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> passwordEncoder.matches(password, user.getPassword()))
                .map(user -> {
                    Map<String, String> response = new HashMap<>();
                    response.put("token", jwtUtil.generateToken(user.getUsername()));
                    response.put("role", user.getRole() != null ? user.getRole() : "USER");
                    return response;
                })
                .orElse(null);
    }

    // ✅ Hashes password before saving
    public String register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return "USERNAME_TAKEN";
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // BCrypt
        userRepository.save(user);
        return "SUCCESS";
    }
}