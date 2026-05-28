package com.backend.irire.Dto.Request;

import lombok.Data;

@Data
public class MeterRequest {
    private Long userId;
    private String meterNumber;
}
