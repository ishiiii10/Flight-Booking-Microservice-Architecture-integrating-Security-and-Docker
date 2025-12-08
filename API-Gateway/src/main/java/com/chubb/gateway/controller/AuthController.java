package com.chubb.gateway.controller;

import com.chubb.gateway.dto.LoginRequest;
import com.chubb.gateway.dto.SignupRequest;
import com.chubb.gateway.security.JwtService;
import com.chubb.gateway.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtService jwtService;
    private final UserService userService;

    public AuthController(JwtService jwtService, UserService userService) {
        this.jwtService = jwtService;
        this.userService = userService;
    }

    // ---------- SIGNUP ----------
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {

        if (userService.userExists(request.getUsername())) {
            return ResponseEntity.status(409).body("Username already exists");
        }

        userService.registerUser(request.getUsername(), request.getPassword());

        return ResponseEntity.ok(
                java.util.Map.of(
                        "message", "Signup successful, you can now login"
                )
        );
    }

    // ---------- LOGIN ----------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        if (!userService.validateCredentials(request.getUsername(), request.getPassword())) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        String token = jwtService.generateToken(request.getUsername());

        return ResponseEntity.ok(
                java.util.Map.of(
                        "token", token,
                        "message", "Login successful"
                )
        );
    }
}