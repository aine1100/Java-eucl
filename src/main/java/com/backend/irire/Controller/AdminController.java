package com.backend.irire.Controller;

import com.backend.irire.Dto.Response.MeterResponse;
import com.backend.irire.Dto.Response.NotificationResponse;
import com.backend.irire.Dto.Response.TokenResponse;
import com.backend.irire.Dto.Response.UserResponse;
import com.backend.irire.Repository.UserRepository;
import com.backend.irire.Service.MeterService;
import com.backend.irire.Service.NotificationService;
import com.backend.irire.Service.TokenService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {
    private final UserRepository userRepository;
    private final MeterService meterService;
    private final TokenService tokenService;
    private final NotificationService notificationService;

    public AdminController(UserRepository userRepository, MeterService meterService,
                           TokenService tokenService, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.meterService = meterService;
        this.tokenService = tokenService;
        this.notificationService = notificationService;
    }

    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> getAllUsers(Pageable pageable) {
        Page<UserResponse> page = userRepository.findAll(pageable).map(user -> UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .nationalId(user.getNationalId())
                .role(user.getRole() != null ? user.getRole().name() : null)
                .enabled(user.isEnabled())
                .build());
        return ResponseEntity.ok(page);
    }

    @GetMapping("/meters")
    public ResponseEntity<Page<MeterResponse>> getAllMeters(Pageable pageable) {
        Page<MeterResponse> page = meterService.getAllMeters(pageable).map(meter -> MeterResponse.builder()
                .id(meter.getId())
                .meterNumber(meter.getMeterNumber())
                .userId(meter.getUser().getId())
                .userName(meter.getUser().getFirstName() + " " + meter.getUser().getLastName())
                .build());
        return ResponseEntity.ok(page);
    }

    @GetMapping("/tokens")
    public ResponseEntity<Page<TokenResponse>> getAllTokens(Pageable pageable) {
        Page<TokenResponse> page = tokenService.getAllTokens(pageable).map(token -> TokenResponse.builder()
                .id(token.getId())
                .meterNumber(token.getMeter().getMeterNumber())
                .token(tokenService.formatToken(token.getToken()))
                .status(token.getTokenStatus().name())
                .days(token.getTokenValueDays())
                .amount(token.getAmount())
                .purchasedDate(token.getPurchasedDate())
                .build());
        return ResponseEntity.ok(page);
    }

    @GetMapping("/notifications")
    public ResponseEntity<Page<NotificationResponse>> getAllNotifications(Pageable pageable) {
        Page<NotificationResponse> page = notificationService.getAllNotifications(pageable).map(n -> NotificationResponse.builder()
                .id(n.getId())
                .meterNumber(n.getMeter().getMeterNumber())
                .message(n.getMessage())
                .issuedDate(n.getIssuedDate())
                .build());
        return ResponseEntity.ok(page);
    }
}
