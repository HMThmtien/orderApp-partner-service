package com.orderapp.partnerservice.service.vehicle.impl;

import com.orderapp.partnerservice.dto.vehicle.VehicleRequest;
import com.orderapp.partnerservice.dto.vehicle.VehicleResponse;
import com.orderapp.partnerservice.entity.partnerdb.Partner;
import com.orderapp.partnerservice.entity.partnerdb.Vehicle;
import com.orderapp.partnerservice.repository.partnerdb.PartnerRepository;
import com.orderapp.partnerservice.repository.partnerdb.VehicleRepository;
import com.orderapp.partnerservice.service.vehicle.VehicleService;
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
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final PartnerRepository partnerRepository;

    private Partner getCurrentPartner() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        Partner principal = (Partner) auth.getPrincipal();
        return partnerRepository.findById(principal.getId()).orElseThrow();
    }

    private VehicleResponse mapToResponse(Vehicle v) {
        VehicleResponse res = new VehicleResponse();
        res.setId(v.getId());
        res.setLicensePlate(v.getLicensePlate());
        res.setBrand(v.getBrand());
        res.setModel(v.getModel());
        res.setYear(v.getYear());
        res.setColor(v.getColor());
        res.setSeat(v.getSeat());
        res.setType(v.getType().name());
        res.setStatus(v.getStatus().name());
        res.setLicenseImage(v.getLicenseImage());
        res.setLicenseImageBack(v.getLicenseImageBack());
        res.setImage(v.getImage());
        return res;
    }

    @Override
    public List<VehicleResponse> getMyVehicles() {
        Partner partner = getCurrentPartner();
        return vehicleRepository.findByPartnerIdAndDeletedAtIsNullOrderByCreatedAtDesc(partner.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public VehicleResponse createVehicle(VehicleRequest request) {
        Partner partner = getCurrentPartner();

        Vehicle vehicle = Vehicle.builder()
                .partner(partner)
                .licensePlate(request.getLicensePlate())
                .brand(request.getBrand())
                .model(request.getModel())
                .year(request.getYear())
                .color(request.getColor())
                .seat(request.getSeat())
                .type(Vehicle.VehicleType.valueOf(request.getType())) // Convert String -> Enum
                .licenseImage(request.getLicenseImage())
                .licenseImageBack(request.getLicenseImageBack())
                .image(request.getImage())
                .status(Vehicle.VehicleStatus.PENDING) // Mặc định chờ duyệt
                .build();

        return mapToResponse(vehicleRepository.save(vehicle));
    }

    @Override
    public VehicleResponse updateVehicle(String id, VehicleRequest request) {
        Partner partner = getCurrentPartner();
        Vehicle vehicle = vehicleRepository.findByIdAndPartnerIdAndDeletedAtIsNull(id, partner.getId())
                .orElseThrow(() -> new RuntimeException("Phương tiện không tồn tại"));

        if (request.getLicensePlate() != null) vehicle.setLicensePlate(request.getLicensePlate());
        if (request.getBrand() != null) vehicle.setBrand(request.getBrand());
        if (request.getModel() != null) vehicle.setModel(request.getModel());
        if (request.getYear() != null) vehicle.setYear(request.getYear());
        if (request.getColor() != null) vehicle.setColor(request.getColor());
        if (request.getSeat() != null) vehicle.setSeat(request.getSeat());
        if (request.getLicenseImage() != null) vehicle.setLicenseImage(request.getLicenseImage());
        if (request.getLicenseImageBack() != null) vehicle.setLicenseImageBack(request.getLicenseImageBack());
        if (request.getImage() != null) vehicle.setImage(request.getImage());

        // Lưu ý: Không cho phép update Status ở đây (Phải là Admin duyệt)

        return mapToResponse(vehicleRepository.save(vehicle));
    }

    @Override
    public void deleteVehicle(String id) {
        Partner partner = getCurrentPartner();
        Vehicle vehicle = vehicleRepository.findByIdAndPartnerIdAndDeletedAtIsNull(id, partner.getId())
                .orElseThrow(() -> new RuntimeException("Phương tiện không tồn tại"));

        vehicle.setDeletedAt(LocalDateTime.now());
        vehicleRepository.save(vehicle);
    }
}