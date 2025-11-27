package com.orderapp.partnerservice.controller.partner;

import com.orderapp.partnerservice.dto.partner.*;
import com.orderapp.partnerservice.service.partner.PartnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final PartnerService partnerService;

    // 1. Lấy thông tin hồ sơ
    // GET: /v1/profile
    @GetMapping
    public ResponseEntity<PartnerProfileResponse> getProfile() {
        return ResponseEntity.ok(partnerService.getProfile());
    }

    // 2. Cập nhật thông tin hồ sơ
    // PATCH: /v1/profile
    @PatchMapping
    public ResponseEntity<PartnerProfileResponse> updateProfile(@RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(partnerService.updateProfile(request));
    }

    // 3. Đổi số điện thoại
    // PATCH: /v1/profile/change-phone
    @PatchMapping("/change-phone")
    public ResponseEntity<String> changePhone(@RequestBody ChangePhoneRequest request) {
        partnerService.changePhone(request);
        return ResponseEntity.ok("Đổi số điện thoại thành công");
    }

    // 4. Đổi mật khẩu
    // PATCH: /v1/profile/change-password
    @PatchMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request) {
        partnerService.changePassword(request);
        return ResponseEntity.ok("Đổi mật khẩu thành công");
    }

    // 5. Lấy signed URL upload ảnh
    // GET: /v1/profile/signed-url?fileName=abc.jpg
    @GetMapping("/signed-url")
    public ResponseEntity<String> getSignedUrl(@RequestParam String fileName) {
        return ResponseEntity.ok(partnerService.getPresignedUrl(fileName));
    }
}