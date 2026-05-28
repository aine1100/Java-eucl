package com.backend.irire.Service;

import com.backend.irire.Model.Meter;
import com.backend.irire.Model.User;
import com.backend.irire.Repository.MeterRepository;
import com.backend.irire.Repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class MeterService {
    private final MeterRepository meterRepository;
    private final UserRepository userRepository;

    public MeterService(MeterRepository meterRepository, UserRepository userRepository) {
        this.meterRepository = meterRepository;
        this.userRepository = userRepository;
    }

    public Meter registerMeter(Long userId, String meterNumber) {
        if (meterNumber == null || meterNumber.length() != 6 || !meterNumber.matches("^[a-zA-Z0-9]+$")) {
            throw new IllegalArgumentException("Meter number must be 6 alphanumeric characters");
        }
        
        if (meterRepository.findByMeterNumber(meterNumber).isPresent()) {
            throw new IllegalArgumentException("Meter number already registered");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Meter meter = new Meter();
        meter.setMeterNumber(meterNumber);
        meter.setUser(user);
        return meterRepository.save(meter);
    }

    public Page<Meter> getAllMeters(Pageable pageable) {
        return meterRepository.findAll(pageable);
    }
}
