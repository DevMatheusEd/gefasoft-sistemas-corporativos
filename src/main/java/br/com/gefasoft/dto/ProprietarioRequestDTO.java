package br.com.gefasoft.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProprietarioRequestDTO(@NotNull
                                     String nome,
                                     @NotNull
                                     @Size(min = 8, message = "A senha deve conter até 8 caracteres")
                                     String senha,
                                     @NotNull
                                     String email) {
}
