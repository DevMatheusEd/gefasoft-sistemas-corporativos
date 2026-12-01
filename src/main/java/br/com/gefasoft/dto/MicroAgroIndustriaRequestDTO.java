package br.com.gefasoft.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MicroAgroIndustriaRequestDTO(@NotNull
                                           @NotBlank
                                           @Size(min = 3, max = 100)
                                           String nome,
                                           @NotNull
                                           @Positive
                                           Long proprietarioId) {
}
