package com.backend.irire.Service;

import com.backend.irire.Enums.TokenStatus;
import com.backend.irire.Model.Meter;
import com.backend.irire.Model.PurchasedToken;
import com.backend.irire.Repository.MeterRepository;
import com.backend.irire.Repository.PurchasedTokenRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class TokenService {
    private final PurchasedTokenRepository tokenRepository;
    private final MeterRepository meterRepository;

    public TokenService(PurchasedTokenRepository tokenRepository, MeterRepository meterRepository) {
        this.tokenRepository = tokenRepository;
        this.meterRepository = meterRepository;
    }

    public PurchasedToken purchaseToken(String meterNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.valueOf(100)) < 0 || amount.remainder(BigDecimal.valueOf(100)).compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Amount must be a multiple of 100 and at least 100 RWF.");
        }

        Meter meter = meterRepository.findByMeterNumber(meterNumber)
                .orElseThrow(() -> new IllegalArgumentException("Meter not found"));

        int days = amount.divide(BigDecimal.valueOf(100)).intValue();
        if (days > 1825) { 
            throw new IllegalArgumentException("Cannot purchase token for more than 5 years (1825 days).");
        }

        String tokenStr = generate16DigitToken();
        
        PurchasedToken purchasedToken = new PurchasedToken();
        purchasedToken.setMeter(meter);
        purchasedToken.setToken(tokenStr);
        purchasedToken.setTokenStatus(TokenStatus.NEW);
        purchasedToken.setTokenValueDays(days);
        purchasedToken.setAmount(amount);
        purchasedToken.setPurchasedDate(LocalDateTime.now());

        return tokenRepository.save(purchasedToken);
    }

    @Cacheable(value = "tokens", key = "#tokenStr")
    public String validateToken(String tokenStr) {
        tokenStr = tokenStr.replace("-", ""); 
        PurchasedToken token = tokenRepository.findByToken(tokenStr)
                .orElseThrow(() -> new IllegalArgumentException("Token not found"));

        if (token.getTokenStatus() == TokenStatus.EXPIRED) {
            return "Token is EXPIRED.";
        }
        if (token.getTokenStatus() == TokenStatus.USED) {
            return "Token is already USED.";
        }

        token.setTokenStatus(TokenStatus.USED);
        tokenRepository.save(token);

        return "Token Valid. Days of lighting: " + token.getTokenValueDays();
    }

    public Page<PurchasedToken> getTokensByMeter(String meterNumber, Pageable pageable) {
        return tokenRepository.findByMeter_MeterNumber(meterNumber, pageable);
    }
    
    public Page<PurchasedToken> getAllTokens(Pageable pageable) {
        return tokenRepository.findAll(pageable);
    }

    private String generate16DigitToken() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
    
    public String formatToken(String token) {
        if(token == null || token.length() != 16) return token;
        return token.substring(0,4) + "-" + token.substring(4,8) + "-" + 
               token.substring(8,12) + "-" + token.substring(12,16);
    }
}
