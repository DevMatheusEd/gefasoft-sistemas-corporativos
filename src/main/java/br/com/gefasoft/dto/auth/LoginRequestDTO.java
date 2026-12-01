package br.com.gefasoft.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Email;

public record LoginRequestDTO (@NotNull @Email @NotBlank String email,
                               @NotBlank @NotNull String senha){
}
