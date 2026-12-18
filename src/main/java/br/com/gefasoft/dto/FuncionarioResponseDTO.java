package br.com.gefasoft.dto;

public record FuncionarioResponseDTO(
        Long id,
        String nome,
        String funcao,
        Boolean ativo,
        String nomeMicroAgroIndustria
) {}