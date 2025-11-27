package com.orderapp.partnerservice.repository.partnerdb;

import com.orderapp.partnerservice.entity.partnerdb.Partner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PartnerRepository extends JpaRepository<Partner, String> {

    Optional<Partner> findByPhoneAndPasswordAndDeletedAtIsNull(String phone, String password);

    Optional<Partner> findByIdAndDeletedAtIsNull(String id);

    Optional<Partner> findByPhoneAndDeletedAtIsNull(String phone);
}
