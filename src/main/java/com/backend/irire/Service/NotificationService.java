package com.backend.irire.Service;

import com.backend.irire.Enums.TokenStatus;
import com.backend.irire.Model.Notification;
import com.backend.irire.Model.PurchasedToken;
import com.backend.irire.Repository.NotificationRepository;
import com.backend.irire.Repository.PurchasedTokenRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {
    private final PurchasedTokenRepository tokenRepository;
    private final NotificationRepository notificationRepository;
    private final MailService mailService;

    public NotificationService(PurchasedTokenRepository tokenRepository, 
                               NotificationRepository notificationRepository, 
                               MailService mailService) {
        this.tokenRepository = tokenRepository;
        this.notificationRepository = notificationRepository;
        this.mailService = mailService;
    }

    @Scheduled(fixedRate = 3600000)
    public void checkExpiringTokens() {
        LocalDateTime cutoff = LocalDateTime.now().plusHours(5);
        List<PurchasedToken> activeTokens = tokenRepository.findAll();
        
        for (PurchasedToken token : activeTokens) {
            if (token.getTokenStatus() != TokenStatus.EXPIRED) {
                LocalDateTime expiryDate = token.getPurchasedDate().plusDays(token.getTokenValueDays());
                if (expiryDate.isBefore(cutoff) && expiryDate.isAfter(LocalDateTime.now())) {
                    
                    String message = String.format(
                        "Dear %s %s, REG is pleased to remind you that the token in the %s is going to expire in 5 hours. Please purchase a new token.",
                        token.getMeter().getUser().getFirstName(),
                        token.getMeter().getUser().getLastName(),
                        token.getMeter().getMeterNumber()
                    );
                    
                    Notification notification = new Notification();
                    notification.setMeter(token.getMeter());
                    notification.setMessage(message);
                    notification.setIssuedDate(LocalDateTime.now());
                    
                    notificationRepository.save(notification);
                    
                    mailService.sendEmail(token.getMeter().getUser().getEmail(), "Token Expiry Alert", message);
                }
            }
        }
    }

    public Page<Notification> getAllNotifications(Pageable pageable) {
        return notificationRepository.findAll(pageable);
    }
}
