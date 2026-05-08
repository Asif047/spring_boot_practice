package com.asif047.Practice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    @GetMapping("/profile")
    public ResponseEntity<Map<String, String>> getProfile(Authentication auth) {
        return ResponseEntity.ok(Map.of(
                "username", auth.getName(),
                "message", "You are authenticated!"
        ));
    }
}