package com.backend.irire.Controller;

import com.backend.irire.Dto.Request.OtpVerificationRequest;
import com.backend.irire.Dto.Request.ResetPasswordConfirmRequest;
import com.backend.irire.Dto.Request.ResetPasswordRequest;
import com.backend.irire.Dto.Request.ResendOtpRequest;
import com.backend.irire.Dto.Response.LoginResponse;
import com.backend.irire.Model.RefreshToken;
import com.backend.irire.Model.User;
import com.backend.irire.Service.AuthService;
import com.backend.irire.Service.JwtService;
import com.backend.irire.Service.RefreshTokenService;
import com.backend.irire.Service.RequestResetPasswordService;
import com.backend.irire.Dto.Request.LoginRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.backend.irire.Dto.Request.UserAuthRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RequestResetPasswordService requestResetPasswordService;

    public AuthController(AuthService authService, JwtService jwtService, RefreshTokenService refreshTokenService,
            RequestResetPasswordService requestResetPasswordService) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.requestResetPasswordService = requestResetPasswordService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserAuthRequest userAuthRequest) {
        try {
            User user = authService.RegisterUser(userAuthRequest);
            return new ResponseEntity<>("User registered. Please check your email for OTP to verify your account.",
                    HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequest request) {
        try {
            String msg = authService.VerifyOtp(request.getEmail(), request.getOtp());
            return ResponseEntity.ok(msg);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody ResendOtpRequest request) {
        try {
            String msg = authService.resendOtp(request.getEmail());
            return ResponseEntity.ok(msg);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
            User user = authService.loginUser(loginRequest.getEmail(), loginRequest.getPassword());
            String accessToken = jwtService.generateAccessToken(user);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
            return ResponseEntity.ok(new LoginResponse(accessToken, refreshToken.getToken(), user.getRole()));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Unexpected error: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/request-reset")
    public ResponseEntity<?> requestReset(@RequestBody ResetPasswordRequest request) {
        try {
            String msg = requestResetPasswordService.requestResetPassword(request.getEmail());
            return ResponseEntity.ok(msg);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordConfirmRequest request) {
        try {
            String msg = authService.resetPassword(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok(msg);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
