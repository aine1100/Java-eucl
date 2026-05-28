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

        User user = new User();
        user.setEmail(userAuthRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userAuthRequest.getPassword()));
        user.setFirstName(userAuthRequest.getFirstName());
        user.setLastName(userAuthRequest.getLastName());
        user.setRole(userAuthRequest.getRole());
        user.setPhone(userAuthRequest.getPhone());
        user.setNationalId(userAuthRequest.getNationalId());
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

    public String requestPasswordReset(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenCreatedAt(LocalDateTime.now());
            userRepository.save(user);

            mailService.sendEmail(user.getEmail(), "Password Reset Request", 
                "Your password reset token is: " + token + ". It expires in " + resetTokenExpirationMinutes + " minutes.");
        }
        return "If the email exists, a reset token has been sent.";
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