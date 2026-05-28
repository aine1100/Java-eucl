package com.backend.irire.Model;

import com.backend.irire.Enums.UserRoles;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    
    @Column(unique=true,nullable = false)
    private String email;
    private String password;
    
    @Enumerated(EnumType.STRING)
    private UserRoles role;

    @Column(unique=true,nullable = false,length=12)
    private String phone;

    @Column(unique=true,nullable = false,length=16)
    private String nationalId;

    private boolean enabled;
    
    private String verificationOtp;
    private LocalDateTime otpCreatedAt;

    private String resetToken;
    private LocalDateTime resetTokenCreatedAt;
}
