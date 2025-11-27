package com.orderapp.partnerservice.service.partner.impl;

import com.orderapp.partnerservice.dto.partner.*;
import com.orderapp.partnerservice.entity.partnerdb.OtpCode;
import com.orderapp.partnerservice.entity.partnerdb.Partner;
import com.orderapp.partnerservice.entity.partnerdb.Wallet;
import com.orderapp.partnerservice.repository.partnerdb.OtpCodeRepository;
import com.orderapp.partnerservice.repository.partnerdb.PartnerRepository;
import com.orderapp.partnerservice.repository.partnerdb.WalletRepository;
import com.orderapp.partnerservice.service.partner.PartnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class PartnerServiceImpl implements PartnerService {

    private final PartnerRepository partnerRepository;
    private final WalletRepository walletRepository;
    private final OtpCodeRepository otpCodeRepository;

    // Helper: Lấy Partner hiện tại từ SecurityContext
    private Partner getCurrentPartner() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Partner)) {
            throw new RuntimeException("Không tìm thấy thông tin người dùng");
        }
        Partner principal = (Partner) authentication.getPrincipal();
        // Fetch lại từ DB để đảm bảo data mới nhất
        return partnerRepository.findById(principal.getId())
                .orElseThrow(() -> new RuntimeException("Partner không tồn tại"));
    }

    @Override
    public PartnerProfileResponse getProfile() {
        Partner partner = getCurrentPartner();

        // Lấy ví (nếu chưa có thì tạo ví ảo số dư 0 để trả về)
        Wallet wallet = walletRepository.findByPartnerId(partner.getId())
                .orElse(Wallet.builder().balance(BigDecimal.ZERO).build());

        PartnerProfileResponse response = new PartnerProfileResponse();
        response.setId(partner.getId());
        response.setName(partner.getName());
        response.setPhone(partner.getPhone());
        response.setEmail(partner.getEmail());
        response.setAvatar(partner.getAvatar());
        response.setDateOfBirth(partner.getDateOfBirth());
        response.setStatus(partner.getStatus() != null ? partner.getStatus().name() : null);
        response.setIsVerified(partner.getVerified());
        response.setType(partner.getType() != null ? partner.getType().name() : null);
        response.setReferralCode(partner.getReferralCode());
        response.setOperatingHours(partner.getOperatingHours());

        // Set Wallet Balance
        response.setWalletBalance(wallet.getBalance());

        return response;
    }

    @Override
    public PartnerProfileResponse updateProfile(UpdateProfileRequest request) {
        Partner partner = getCurrentPartner();

        if (request.getName() != null) partner.setName(request.getName());
        if (request.getEmail() != null) partner.setEmail(request.getEmail());
        if (request.getAvatar() != null) partner.setAvatar(request.getAvatar());
        if (request.getDateOfBirth() != null) partner.setDateOfBirth(request.getDateOfBirth());
        if (request.getOperatingHours() != null) partner.setOperatingHours(request.getOperatingHours());

        partnerRepository.save(partner);
        return getProfile(); // Trả về profile mới
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        Partner partner = getCurrentPartner();

        // Kiểm tra mật khẩu cũ (Lưu ý: Nếu bạn dùng BCrypt thì phải dùng passwordEncoder.matches)
        // Hiện tại code cũ bạn đang dùng plain text nên so sánh equals
        if (!partner.getPassword().equals(request.getOldPassword())) {
            throw new RuntimeException("Mật khẩu cũ không chính xác");
        }

        partner.setPassword(request.getNewPassword());
        partnerRepository.save(partner);
    }

    @Override
    public void changePhone(ChangePhoneRequest request) {
        Partner partner = getCurrentPartner();
        String newPhone = request.getNewPhone();

        // 1. Check số điện thoại mới đã tồn tại chưa
        if (partnerRepository.findByPhoneAndDeletedAtIsNull(newPhone).isPresent()) {
            throw new RuntimeException("Số điện thoại này đã được sử dụng");
        }

        // 2. Verify OTP (Logic giống login OTP nhưng type là CHANGE_PHONE)
        // Lưu ý: Client phải gọi API gửi OTP với type CHANGE_PHONE trước khi gọi API này
        // Ở đây mình tạm dùng type LOGIN nếu bạn chưa làm type CHANGE_PHONE,
        // nhưng đúng chuẩn là phải check type = CHANGE_PHONE

        OtpCode otpEntity = otpCodeRepository.findFirstByPhoneAndTypeAndIsUsedFalseOrderByCreatedAtDesc(
                newPhone, // Check OTP của số điện thoại MỚI
                OtpCode.OtpType.LOGIN // Tạm dùng LOGIN, bạn nên thêm enum CHANGE_PHONE vào OtpCode
        ).orElseThrow(() -> new RuntimeException("OTP không hợp lệ hoặc hết hạn"));

        if (!otpEntity.getCode().equals(request.getOtpCode())) {
            otpEntity.setAttempts(otpEntity.getAttempts() + 1);
            otpCodeRepository.save(otpEntity);
            throw new RuntimeException("Mã OTP không chính xác");
        }

        if (otpEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã OTP đã hết hạn");
        }

        // 3. Đánh dấu OTP đã dùng
        otpEntity.setIsUsed(true);
        otpCodeRepository.save(otpEntity);

        // 4. Update Phone
        partner.setPhone(newPhone);
        partnerRepository.save(partner);
    }

    @Override
    public String getPresignedUrl(String fileName) {
        // TODO: Tích hợp AWS S3 hoặc MinIO SDK vào đây
        // Đây là code giả lập trả về URL dummy
        return "https://s3.amazonaws.com/your-bucket/" + fileName + "?signed=true&token=xyz";
    }
}