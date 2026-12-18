package br.com.gefasoft.repository;

import br.com.gefasoft.model.Produto;
import br.com.gefasoft.model.UnidadeMedida;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProdutoRepositoryTest {

    @Autowired
    private ProdutoRepository repository;

    @Test
    void deveBuscarProdutosPorNomeExatoParcialmenteSemDiferenciarMaiusculas() {
        Produto arrozIntegral = salvarProduto("Arroz Integral");
        Produto arrozBranco = salvarProduto("Arroz Branco");
        salvarProduto("Feijão");

        assertThat(repository.findByNomeContainingIgnoreCase("Arroz Integral"))
                .extracting(Produto::getId)
                .containsExactly(arrozIntegral.getId());
        assertThat(repository.findByNomeContainingIgnoreCase("rroz"))
                .extracting(Produto::getId)
                .containsExactlyInAnyOrder(arrozIntegral.getId(), arrozBranco.getId());
        assertThat(repository.findByNomeContainingIgnoreCase("ARROZ INTEGRAL"))
                .extracting(Produto::getId)
                .containsExactly(arrozIntegral.getId());
        assertThat(repository.findByNomeContainingIgnoreCase("inexistente")).isEmpty();
    }

    private Produto salvarProduto(String nome) {
        return repository.save(new Produto(null, nome, UnidadeMedida.KG, "Saco"));
    }
}
