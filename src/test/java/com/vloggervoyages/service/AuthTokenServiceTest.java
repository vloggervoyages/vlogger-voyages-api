package com.vloggervoyages.service;

import com.vloggervoyages.entity.StaffRole;
import com.vloggervoyages.entity.StaffUser;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthTokenServiceTest {

    private AuthTokenService tokenService;
    private JwtDecoder decoder;

    @BeforeEach
    void setUp() {
        SecretKey key = new SecretKeySpec(new byte[32], "HmacSHA256");
        tokenService = new AuthTokenService(new NimbusJwtEncoder(new ImmutableSecret<>(key)));
        ReflectionTestUtils.setField(tokenService, "expirationSeconds", 900L);
        decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Test
    void issuesShortLivedTokenWithStaffIdentityAndRole() {
        StaffUser staff = new StaffUser();
        staff.setEmail("sales@example.com");
        staff.setFullName("Sales User");
        staff.setRole(StaffRole.SALES);

        var decoded = decoder.decode(tokenService.issueAccessToken(staff));

        assertEquals("vlogger-voyages-api", decoded.getClaimAsString("iss"));
        assertEquals("sales@example.com", decoded.getSubject());
        assertEquals("Sales User", decoded.getClaimAsString("name"));
        assertEquals(List.of("SALES"), decoded.getClaimAsStringList("roles"));
        assertTrue(decoded.getExpiresAt().isAfter(decoded.getIssuedAt()));
        assertEquals(900L, decoded.getExpiresAt().getEpochSecond() - decoded.getIssuedAt().getEpochSecond());
    }
}
