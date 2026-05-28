package com.backend.irire.Dto.Request;

import lombok.Data;

@Data
public class ResetPasswordConfirmRequest {
    private String token;
    private String newPassword;
}
