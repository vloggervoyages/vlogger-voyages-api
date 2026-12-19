package com.vloggervoyages.dto;

import com.vloggervoyages.entity.StaffRole;

public record StaffProfile(Long id, String fullName, String email, StaffRole role) {}
