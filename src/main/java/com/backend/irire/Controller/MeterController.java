package com.backend.irire.Controller;

import com.backend.irire.Dto.Request.MeterRequest;
import com.backend.irire.Dto.Response.MeterResponse;
import com.backend.irire.Model.Meter;
import com.backend.irire.Service.MeterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/meters")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class MeterController {
    private final MeterService meterService;

    public MeterController(MeterService meterService) {
        this.meterService = meterService;
    }

    @PostMapping
    public ResponseEntity<?> registerMeter(@RequestBody MeterRequest request) {
        try {
            Meter meter = meterService.registerMeter(request.getUserId(), request.getMeterNumber());
            MeterResponse response = MeterResponse.builder()
                    .id(meter.getId())
                    .meterNumber(meter.getMeterNumber())
                    .userId(meter.getUser().getId())
                    .userName(meter.getUser().getFirstName() + " " + meter.getUser().getLastName())
                    .build();
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
