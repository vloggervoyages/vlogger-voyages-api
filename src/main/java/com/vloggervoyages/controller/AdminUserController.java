package com.vloggervoyages.controller;

import com.vloggervoyages.dto.CreateStaffUserRequest;
import com.vloggervoyages.dto.StaffProfile;
import com.vloggervoyages.entity.StaffUser;
import com.vloggervoyages.repository.StaffUserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final StaffUserRepository staffUserRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffProfile create(@Valid @RequestBody CreateStaffUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (staffUserRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A staff account with this email already exists");
        }

        StaffUser staff = new StaffUser();
        staff.setFullName(request.fullName().trim());
        staff.setEmail(email);
        staff.setPasswordHash(passwordEncoder.encode(request.temporaryPassword()));
        staff.setRole(request.role());
        staff.setEnabled(true);
        staff = staffUserRepository.save(staff);

        return new StaffProfile(staff.getId(), staff.getFullName(), staff.getEmail(), staff.getRole());
    }
}
