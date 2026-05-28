package com.backend.irire.Dto.Request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TokenPurchaseRequest {
    private String meterNumber;
    private BigDecimal amount;
}
