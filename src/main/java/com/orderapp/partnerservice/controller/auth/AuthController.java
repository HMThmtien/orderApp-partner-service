package com.orderapp.partnerservice.controller.auth;

import com.orderapp.partnerservice.dto.auth.AuthResponse;
import com.orderapp.partnerservice.dto.auth.LoginRequest;
import com.orderapp.partnerservice.dto.partner.PartnerDto;
import com.orderapp.partnerservice.entity.partnerdb.Partner;
import com.orderapp.partnerservice.service.auth.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/infor")
    public PartnerDto infor() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof Partner partner)) {
            throw new RuntimeException("Không tìm thấy thông tin partner trong context");
        }

        PartnerDto dto = new PartnerDto();
        dto.setId(partner.getId());
        dto.setName(partner.getName());
        dto.setPhone(partner.getPhone());
        dto.setEmail(partner.getEmail());
        dto.setStatus(partner.getStatus());
        dto.setVerified(partner.getVerified());
        dto.setType(partner.getType());
        return dto;
    }
}
