package br.com.gefasoft.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

public record RegistroRequestDTO (@NotNull @NotBlank @Size(min = 3, max = 100) String nome,
                                  @NotNull @NotBlank @Email(message = "E-mail inválido") String email,
                                  @NotNull @NotBlank @Size(min = 8, message = "A senha deve conter no mínimo 8 caracteres")
                                  String senha){
}
