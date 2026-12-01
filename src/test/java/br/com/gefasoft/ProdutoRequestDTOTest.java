package br.com.gefasoft;

import br.com.gefasoft.dto.ProdutoRequestDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import br.com.gefasoft.model.UnidadeMedida;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProdutoRequestDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void deveValidarCamposObrigatoriosDoProduto() {
        ProdutoRequestDTO dto = new ProdutoRequestDTO(
                "",
                UnidadeMedida.KG,
                ""
        );

        Set<ConstraintViolation<ProdutoRequestDTO>> var = validator.validate(dto);

        assertFalse(var.isEmpty());
    }

    @Test
    void deveAceitarCamposNosLimitesDefinidosNaEntidade() {
        ProdutoRequestDTO dto = new ProdutoRequestDTO(
                "N".repeat(120),
                UnidadeMedida.KG,
                "E".repeat(50)
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarCamposAcimaDosLimitesDefinidosNaEntidade() {
        ProdutoRequestDTO dto = new ProdutoRequestDTO(
                "N".repeat(121),
                UnidadeMedida.KG,
                "E".repeat(51)
        );

        Set<ConstraintViolation<ProdutoRequestDTO>> violations = validator.validate(dto);

        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("nome")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("tipoEmbalagem")));
    }
}
