package com.backend.irire.Controller;

import com.backend.irire.Dto.Request.TokenPurchaseRequest;
import com.backend.irire.Dto.Response.TokenResponse;
import com.backend.irire.Model.PurchasedToken;
import com.backend.irire.Service.TokenService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tokens")
public class TokenController {
    private final TokenService tokenService;

    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/purchase")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<?> purchaseToken(@RequestBody TokenPurchaseRequest request) {
        try {
            PurchasedToken token = tokenService.purchaseToken(request.getMeterNumber(), request.getAmount());
            
            TokenResponse response = TokenResponse.builder()
                    .id(token.getId())
                    .meterNumber(token.getMeter().getMeterNumber())
                    .token(tokenService.formatToken(token.getToken()))
                    .status(token.getTokenStatus().name())
                    .days(token.getTokenValueDays())
                    .amount(token.getAmount())
                    .purchasedDate(token.getPurchasedDate())
                    .build();
                    
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/validate/{token}")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<?> validateToken(@PathVariable String token) {
        try {
            String response = tokenService.validateToken(token);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/meter/{meterNumber}")
    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER', 'ROLE_ADMIN')")
    public ResponseEntity<?> getTokensByMeter(@PathVariable String meterNumber, Pageable pageable) {
        try {
            Page<TokenResponse> page = tokenService.getTokensByMeter(meterNumber, pageable).map(t -> TokenResponse.builder()
                    .id(t.getId())
                    .meterNumber(t.getMeter().getMeterNumber())
                    .token(tokenService.formatToken(t.getToken()))
                    .status(t.getTokenStatus().name())
                    .days(t.getTokenValueDays())
                    .amount(t.getAmount())
                    .purchasedDate(t.getPurchasedDate())
                    .build());
            return ResponseEntity.ok(page);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
