package com.backend.irire.Dto.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TokenResponse {
    private Long id;
    private String meterNumber;
    private String token;
    private String status;
    private Integer days;
    private BigDecimal amount;
    private LocalDateTime purchasedDate;
}
