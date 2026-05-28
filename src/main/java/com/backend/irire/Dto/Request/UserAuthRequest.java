package com.backend.irire.Dto.Request;

import com.backend.irire.Enums.UserRoles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAuthRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private UserRoles role;
    private String phone;
    private String nationalId;
}
