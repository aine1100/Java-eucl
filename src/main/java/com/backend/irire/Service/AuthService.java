package com.backend.irire.Service;

import com.backend.irire.Dto.Request.UserAuthRequest;
import com.backend.irire.Model.User;
import com.backend.irire.Repository.RefreshTokenRepository;
import com.backend.irire.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthenticationManager authenticationManager;
    private final MailService mailService;

    @Value("${app.otp.expiration:5}")
    private int otpExpirationMinutes;

    @Value("${app.reset-token.expiration:30}")
    private int resetTokenExpirationMinutes;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       RefreshTokenRepository refreshTokenRepository, AuthenticationManager authenticationManager,
                       MailService mailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
        this.authenticationManager = authenticationManager;
        this.mailService = mailService;
    }

    public User RegisterUser(UserAuthRequest userAuthRequest) {
        if (userRepository.findByEmail(userAuthRequest.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists, please use another email");
        }

        // Validate phone number format (Rwandan numbers: local 078/072/079 (10 digits) or international 25078/25072/25079 (12 digits))
        String phone = userAuthRequest.getPhone();
        if (phone == null || !phone.matches("^(?:0(78|72|79)\\d{7}|250(78|72|79)\\d{8})$")) {
            throw new IllegalArgumentException("Phone number must be a valid Rwandan number: either start with 078/072/079 (10 digits) or 25078/25072/25079 (12 digits)");
        }
        // Validate national ID is exactly 16 digits and not the same as phone
        String nationalId = userAuthRequest.getNationalId();
        if (nationalId == null || !nationalId.matches("^\\d{16}$")) {
            throw new IllegalArgumentException("National ID must be exactly 16 digits");
        }
        if (nationalId.equals(phone)) {
            throw new IllegalArgumentException("National ID must not be the same as phone number");
        }
        User user = new User();
        user.setEmail(userAuthRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userAuthRequest.getPassword()));
        user.setFirstName(userAuthRequest.getFirstName());
        user.setLastName(userAuthRequest.getLastName());
        user.setRole(userAuthRequest.getRole());
        user.setPhone(phone);
        user.setNationalId(nationalId);
        user.setEnabled(false); // Disable until OTP verification

        String otp = String.format("%06d", new Random().nextInt(999999));
        user.setVerificationOtp(otp);
        user.setOtpCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        mailService.sendEmail(user.getEmail(), "Account Verification OTP", 
            "Your verification OTP is: " + otp + ". It expires in " + otpExpirationMinutes + " minutes.");

        return savedUser;
    }

    public String VerifyOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.isEnabled()) {
            return "User is already verified.";
        }

        if (user.getVerificationOtp() == null || !user.getVerificationOtp().equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        if (user.getOtpCreatedAt().plusMinutes(otpExpirationMinutes).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("OTP has expired");
        }

        user.setEnabled(true);
        user.setVerificationOtp(null);
        user.setOtpCreatedAt(null);
        userRepository.save(user);

        return "User verified successfully";
    }

    public User LoginUser(UserAuthRequest userAuthRequest) {
        User user = userRepository.findByEmail(userAuthRequest.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isEnabled()) {
            throw new IllegalArgumentException("Please verify your email using OTP first.");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            userAuthRequest.getEmail(),
                            userAuthRequest.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return user;
    }

    // New login method for LoginRequest (email & password only)
    public User loginUser(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isEnabled()) {
            throw new IllegalArgumentException("Please verify your email using OTP first.");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
        } catch (BadCredentialsException e) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return user;
    }


    public String resendOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.isEnabled()) {
            return "User is already verified. No OTP needed.";
        }
        // generate new OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        user.setVerificationOtp(otp);
        user.setOtpCreatedAt(LocalDateTime.now());
        userRepository.save(user);
        mailService.sendEmail(user.getEmail(), "Account Verification OTP",
                "Your new verification OTP is: " + otp + ". It expires in " + otpExpirationMinutes + " minutes.");
        return "A new OTP has been sent to your email.";
    }


    public String resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid reset token"));

        if (user.getResetTokenCreatedAt().plusMinutes(resetTokenExpirationMinutes).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenCreatedAt(null);
        userRepository.save(user);

        return "Password has been reset successfully.";
    }
}