package com.sunshine.banking.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {
    @Email
    private String email;

    @NotBlank
    private String password;
}
