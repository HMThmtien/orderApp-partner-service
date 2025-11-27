package com.orderapp.partnerservice.service.address.impl;

import com.orderapp.partnerservice.dto.address.AddressRequest;
import com.orderapp.partnerservice.dto.address.AddressResponse;
import com.orderapp.partnerservice.entity.partnerdb.Address;
import com.orderapp.partnerservice.entity.partnerdb.Partner;
import com.orderapp.partnerservice.repository.partnerdb.AddressRepository;
import com.orderapp.partnerservice.repository.partnerdb.PartnerRepository;
import com.orderapp.partnerservice.service.address.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final PartnerRepository partnerRepository;

    // Helper: Lấy Partner hiện tại
    private Partner getCurrentPartner() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        Partner principal = (Partner) auth.getPrincipal();
        return partnerRepository.findById(principal.getId()).orElseThrow();
    }

    private AddressResponse mapToResponse(Address addr) {
        AddressResponse res = new AddressResponse();
        res.setId(addr.getId());
        res.setAddress(addr.getAddress());
        res.setLocation(addr.getLocation());
        res.setLatitude(addr.getLatitude());
        res.setLongitude(addr.getLongitude());
        res.setIsDefault(addr.getIsDefault());
        res.setIsBranchAddress(addr.getIsBranchAddress());
        res.setLabel(addr.getLabel());
        res.setFullName(addr.getFullName());
        res.setPhone(addr.getPhone());
        return res;
    }

    @Override
    public List<AddressResponse> getMyAddresses() {
        Partner partner = getCurrentPartner();
        // Lấy list địa chỉ (Default xếp trên cùng)
        return addressRepository.findByPartnerIdAndDeletedAtIsNullOrderByIsDefaultDescCreatedAtDesc(partner.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public AddressResponse createAddress(AddressRequest request) {
        Partner partner = getCurrentPartner();

        // Logic: Nếu set địa chỉ này là Default -> Bỏ Default các địa chỉ cũ
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.unsetDefaultAddress(partner.getId());
        }

        Address address = Address.builder()
                .partner(partner)
                .address(request.getAddress())
                .location(request.getLocation())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .isBranchAddress(request.getIsBranchAddress())
                .isPickupAddress(request.getIsPickupAddress())
                .isReturnAddress(request.getIsReturnAddress())
                .label(request.getLabel())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .createdAt(LocalDateTime.now())
                .build();

        return mapToResponse(addressRepository.save(address));
    }

    @Override
    public AddressResponse updateAddress(String id, AddressRequest request) {
        Partner partner = getCurrentPartner();

        Address address = addressRepository.findByIdAndPartnerIdAndDeletedAtIsNull(id, partner.getId())
                .orElseThrow(() -> new RuntimeException("Địa chỉ không tồn tại hoặc không thuộc quyền sở hữu"));

        // Logic: Nếu chuyển thành Default -> Bỏ Default các cái khác
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.unsetDefaultAddress(partner.getId());
            address.setIsDefault(true);
        }

        // Cập nhật thông tin nếu có gửi lên
        if (request.getAddress() != null) address.setAddress(request.getAddress());
        if (request.getLocation() != null) address.setLocation(request.getLocation());
        if (request.getLatitude() != null) address.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) address.setLongitude(request.getLongitude());
        if (request.getLabel() != null) address.setLabel(request.getLabel());
        if (request.getFullName() != null) address.setFullName(request.getFullName());
        if (request.getPhone() != null) address.setPhone(request.getPhone());

        // Update các cờ khác
        if (request.getIsBranchAddress() != null) address.setIsBranchAddress(request.getIsBranchAddress());

        address.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(addressRepository.save(address));
    }

    @Override
    public void deleteAddress(String id) {
        Partner partner = getCurrentPartner();
        Address address = addressRepository.findByIdAndPartnerIdAndDeletedAtIsNull(id, partner.getId())
                .orElseThrow(() -> new RuntimeException("Địa chỉ không tồn tại"));

        address.setDeletedAt(LocalDateTime.now());
        addressRepository.save(address);
    }
}