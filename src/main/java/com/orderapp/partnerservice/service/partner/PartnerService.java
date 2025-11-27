package com.orderapp.partnerservice.service.partner;

import com.orderapp.partnerservice.dto.partner.*;

public interface PartnerService {
    PartnerProfileResponse getProfile();

    PartnerProfileResponse updateProfile(UpdateProfileRequest request);

    void changePassword(ChangePasswordRequest request);

    void changePhone(ChangePhoneRequest request);

    String getPresignedUrl(String fileName);

}