package com.sunshine.banking.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDTO {
    private Long id;
    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @Email
    private String email;

    @NotBlank
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String password; // Should be BCrypt encoded

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    List<AccountDTO> accounts;
}
