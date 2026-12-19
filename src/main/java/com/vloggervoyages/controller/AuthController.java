package com.vloggervoyages.controller;

import com.vloggervoyages.dto.LoginRequest;
import com.vloggervoyages.dto.LoginResponse;
import com.vloggervoyages.dto.StaffProfile;
import com.vloggervoyages.entity.StaffUser;
import com.vloggervoyages.repository.StaffUserRepository;
import com.vloggervoyages.service.AuthTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final StaffUserRepository staffUserRepository;
    private final AuthTokenService authTokenService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (AuthenticationException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        StaffUser staff = staffUserRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        return new LoginResponse(
                authTokenService.issueAccessToken(staff),
                "Bearer",
                authTokenService.getExpirationSeconds(),
                new StaffProfile(staff.getId(), staff.getFullName(), staff.getEmail(), staff.getRole())
        );
    }

    @GetMapping("/me")
    public StaffProfile currentUser(@AuthenticationPrincipal Jwt jwt) {
        StaffUser staff = staffUserRepository.findByEmailIgnoreCase(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return new StaffProfile(staff.getId(), staff.getFullName(), staff.getEmail(), staff.getRole());
    }
}
