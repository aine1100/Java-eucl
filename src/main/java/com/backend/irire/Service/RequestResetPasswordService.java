package com.backend.irire.Service;

import com.backend.irire.Model.User;
import com.backend.irire.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class RequestResetPasswordService {

    private final UserRepository userRepository;
    private final MailService mailService;

    @Value("${app.reset-token.expiration:30}")
    private int resetTokenExpirationMinutes;

    public RequestResetPasswordService(UserRepository userRepository, MailService mailService) {
        this.userRepository = userRepository;
        this.mailService = mailService;
    }

    /**
     * Handles password reset request by generating a reset token, persisting it, and emailing the user.
     * Returns a generic success message to avoid user enumeration.
     */
    public String requestResetPassword(String email) {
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
}
