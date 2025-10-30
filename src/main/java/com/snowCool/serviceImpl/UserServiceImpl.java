package com.snowCool.serviceImpl;

import com.snowCool.dto.LoginRequestDTO;
import com.snowCool.dto.LoginResponseDTO;
import com.snowCool.config.JwtUtil;
import com.snowCool.exception.CustomException;
import com.snowCool.model.User;
import com.snowCool.repositories.UserRepository;
import com.snowCool.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.snowCool.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;

@Service
public class UserServiceImpl implements UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
        logger.info("Login attempt for username: {}", loginRequestDTO.getUsername());
        // Validate input
        if (loginRequestDTO.getUsername() == null || loginRequestDTO.getUsername().isEmpty() ||
            loginRequestDTO.getPassword() == null || loginRequestDTO.getPassword().isEmpty()) {
            throw new CustomException("Username and password must not be empty");
        }

        // Fetch user by username using repository method
        User user = userRepository.findByUsername(loginRequestDTO.getUsername());
        logger.info("User found: {}", user != null ? user.getUsername() : "null");
        if (user == null) {
            throw new CustomException("Invalid username or password");
        }

        // Validate password
        if (!user.getPassword().equals(loginRequestDTO.getPassword())) {
            throw new CustomException("Invalid username or password");
        }

        // Enforce active status
        if (user.getActive() != null && !user.getActive()) {
            throw new CustomException("Account disabled. Contact administrator.");
        }

        // Fetch role internally
        String role = user.getRole(); // "ADMIN" or "Employee"

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), role);
        LoginResponseDTO response = new LoginResponseDTO();
        response.setToken(token);
        response.setRole(role);
        return response;
    }

    @Override
    public User login(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            throw new CustomException("Username and password must not be empty");
        }
        User user = userRepository.findByUsername(username);
        if (user == null || !password.equals(user.getPassword())) {
            throw new CustomException("Invalid username or password");
        }
        return user;
    }

    @Override
    public User saveUser(User user) {
        if (userRepository.findByUsername(user.getUsername()) != null) {
            throw new CustomException("User already exists");
        }
        return userRepository.save(user);
    }

    @PostConstruct
    public void printAllUsers() {
        logger.info("Printing all users in the database:");
        for (User u : userRepository.findAll()) {
            logger.info("Username: {}, Password: {}, Role: {}", u.getUsername(), u.getPassword(), u.getRole());
        }
    }
}
