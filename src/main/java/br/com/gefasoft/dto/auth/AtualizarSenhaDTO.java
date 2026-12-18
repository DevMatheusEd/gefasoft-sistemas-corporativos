package br.com.gefasoft.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AtualizarSenhaDTO(
        @NotBlank String senhaAtual,
        @NotBlank @Size(min = 8, message = "A nova senha deve conter no mínimo 8 caracteres") String novaSenha
) {}
