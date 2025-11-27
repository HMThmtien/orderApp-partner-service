package com.orderapp.partnerservice.repository.partnerdb;

import com.orderapp.partnerservice.entity.partnerdb.TokenBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



public interface TokenBlacklistRepository extends JpaRepository<TokenBlacklist, Long> {

    boolean existsByToken(String token);
}
