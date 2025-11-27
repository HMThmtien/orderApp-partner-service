package com.orderapp.partnerservice.controller.auth;

import com.orderapp.partnerservice.dto.auth.*;
import com.orderapp.partnerservice.entity.partnerdb.Partner;
import com.orderapp.partnerservice.entity.partnerdb.TokenBlacklist;
import com.orderapp.partnerservice.dto.partner.PartnerDto;
import com.orderapp.partnerservice.repository.partnerdb.TokenBlacklistRepository;
import com.orderapp.partnerservice.security.JwtService;
import com.orderapp.partnerservice.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.ZoneId;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final TokenBlacklistRepository tokenBlacklistRepository;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            LocalDateTime expiredAt;
            try {
                expiredAt = jwtService.extractExpiration(token)
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();
            } catch (Exception e) {
                expiredAt = LocalDateTime.now().plusMinutes(15);
            }

            TokenBlacklist item = TokenBlacklist.builder()
                    .token(token)
                    .createdAt(LocalDateTime.now())
                    .expiredAt(expiredAt)
                    .build();

            tokenBlacklistRepository.save(item);
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/infor")
    public PartnerDto me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Partner partner)) {
            throw new RuntimeException("Không tìm thấy thông tin partner trong context");
        }

        PartnerDto dto = new PartnerDto();
        dto.setId(partner.getId());
        dto.setName(partner.getName());
        dto.setPhone(partner.getPhone());
        dto.setEmail(partner.getEmail());
        if (partner.getStatus() != null) {
            dto.setStatus(partner.getStatus().name());
        }
        dto.setVerified(partner.getVerified());

        if (partner.getType() != null) {
            dto.setType(partner.getType().name());
        }
        return dto;
    }


    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestBody SendOtpRequest request) {
        // Gọi service và hứng lấy code
        String otpCode = authService.sendOtpLogin(request);
        return ResponseEntity.ok("Mã OTP của bạn là: " + otpCode);
    }

    @PostMapping("/login-otp")
    public ResponseEntity<AuthResponse> loginWithOtp(@RequestBody VerifyOtpLoginRequest request) {
        return ResponseEntity.ok(authService.loginWithOtp(request));
    }
}
