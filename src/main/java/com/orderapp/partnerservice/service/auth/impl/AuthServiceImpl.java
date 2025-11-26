
package com.orderapp.partnerservice.service.auth.impl;

import com.orderapp.partnerservice.dto.auth.AuthResponse;
import com.orderapp.partnerservice.dto.auth.LoginRequest;
import com.orderapp.partnerservice.dto.partner.PartnerDto;
import com.orderapp.partnerservice.entity.partnerdb.Partner;
import com.orderapp.partnerservice.repository.partnerdb.PartnerRepository;
import com.orderapp.partnerservice.security.JwtService;
import com.orderapp.partnerservice.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final PartnerRepository partnerRepository;
    private final JwtService jwtService;

    @Override
    public AuthResponse login(LoginRequest request) {
        Partner partner = partnerRepository
                .findByPhoneAndPasswordAndDeletedAtIsNull(request.getPhone(), request.getPassword())
                .orElseThrow(() -> new RuntimeException("Sai số điện thoại hoặc mật khẩu"));

        partner.setLastLoginDate(LocalDateTime.now());
        partner.setLogin(true);

        // accessToken là JWT
        String accessToken = jwtService.generateToken(partner);

        // Nếu vẫn muốn lưu refresh_token random thì giữ lại đoạn này
        String refreshToken = UUID.randomUUID().toString();
        partner.setRefreshToken(refreshToken);

        partnerRepository.save(partner);

        PartnerDto dto = new PartnerDto();
        dto.setId(partner.getId());
        dto.setName(partner.getName());
        dto.setPhone(partner.getPhone());
        dto.setEmail(partner.getEmail());
        dto.setStatus(partner.getStatus());
        dto.setVerified(partner.getVerified());
        dto.setType(partner.getType());

        return new AuthResponse(accessToken, dto);
    }
}

