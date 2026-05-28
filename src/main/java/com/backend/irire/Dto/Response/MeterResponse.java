package com.backend.irire.Dto.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MeterResponse {
    private Long id;
    private String meterNumber;
    private Long userId;
    private String userName;
}
