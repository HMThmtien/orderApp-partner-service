package com.orderapp.partnerservice.repository.partnerdb;

import com.orderapp.partnerservice.entity.partnerdb.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    // Lấy danh sách xe của Partner (chưa bị xóa)
    List<Vehicle> findByPartnerIdAndDeletedAtIsNullOrderByCreatedAtDesc(String partnerId);

    // Tìm xe cụ thể để update/delete
    Optional<Vehicle> findByIdAndPartnerIdAndDeletedAtIsNull(String id, String partnerId);
}