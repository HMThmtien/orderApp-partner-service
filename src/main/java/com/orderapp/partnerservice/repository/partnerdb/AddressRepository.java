package com.orderapp.partnerservice.repository.partnerdb;

import com.orderapp.partnerservice.entity.partnerdb.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, String> {

    // Lấy danh sách địa chỉ, sắp xếp Default lên đầu, sau đó đến ngày tạo mới nhất
    List<Address> findByPartnerIdAndDeletedAtIsNullOrderByIsDefaultDescCreatedAtDesc(String partnerId);

    // Tìm địa chỉ cụ thể của 1 partner (để đảm bảo bảo mật, tránh sửa địa chỉ của người khác)
    Optional<Address> findByIdAndPartnerIdAndDeletedAtIsNull(String id, String partnerId);

    // Hàm dùng để Reset tất cả địa chỉ của partner về "Không mặc định"
    @Modifying
    @Query("UPDATE Address a SET a.isDefault = false WHERE a.partner.id = :partnerId")
    void unsetDefaultAddress(String partnerId);
}