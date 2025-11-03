package com.snowCool.controller;

import com.snowCool.model.User;
import com.snowCool.repositories.UserRepository;
import com.snowCool.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.snowCool.config.JwtUtil;

import java.util.List;

@RestController
@RequestMapping("/api/v1/settings/users")
public class UserSettingsController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    private void requireAdmin(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String username;
        try {
            username = jwtUtil.getUsernameFromToken(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
        User caller = userRepository.findByUsername(username);
        if (caller == null || (caller.getActive() != null && !caller.getActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account disabled");
        }
        if (!"ADMIN".equalsIgnoreCase(caller.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: only ADMIN");
        }
    }

    @GetMapping
    public List<User> listUsers(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        requireAdmin(authHeader);
        return userRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user,
                                        @RequestHeader(value = "Authorization", required = false) String authHeader) {
        requireAdmin(authHeader);
        User saved = userService.saveUser(user);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{username}/status")
    public ResponseEntity<?> updateStatus(@PathVariable String username,
                                          @RequestParam boolean active,
                                          @RequestHeader(value = "Authorization", required = false) String authHeader) {
        requireAdmin(authHeader);
        User user = userRepository.findByUsername(username);
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        user.setActive(active);
        return ResponseEntity.ok(userRepository.save(user));
    }

    @PutMapping("/{username}/permissions")
    public ResponseEntity<?> updatePermissions(@PathVariable String username,
                                               @RequestBody User permissions,
                                               @RequestHeader(value = "Authorization", required = false) String authHeader) {
        requireAdmin(authHeader);
        User user = userRepository.findByUsername(username);
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        if (permissions.getCanCreateCustomer() != null) user.setCanCreateCustomer(permissions.getCanCreateCustomer());
        if (permissions.getCanManageGoodsItems() != null) user.setCanManageGoodsItems(permissions.getCanManageGoodsItems());
        if (permissions.getCanManageChallans() != null) user.setCanManageChallans(permissions.getCanManageChallans());
        if (permissions.getCanManageProfiles() != null) user.setCanManageProfiles(permissions.getCanManageProfiles());
        if (permissions.getCanManageSettings() != null) user.setCanManageSettings(permissions.getCanManageSettings());
        return ResponseEntity.ok(userRepository.save(user));
    }
}
