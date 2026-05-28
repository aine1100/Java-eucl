package com.backend.irire.Repository;

import com.backend.irire.Enums.TokenStatus;
import com.backend.irire.Model.PurchasedToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchasedTokenRepository extends JpaRepository<PurchasedToken, Long> {
    Optional<PurchasedToken> findByToken(String token);
    Page<PurchasedToken> findByMeter_MeterNumber(String meterNumber, Pageable pageable);
    List<PurchasedToken> findByTokenStatusAndPurchasedDateBefore(TokenStatus status, LocalDateTime date);
}
