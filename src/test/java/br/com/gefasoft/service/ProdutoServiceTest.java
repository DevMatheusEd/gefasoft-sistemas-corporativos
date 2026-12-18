package br.com.gefasoft.service;

import br.com.gefasoft.model.Produto;
import br.com.gefasoft.model.UnidadeMedida;
import br.com.gefasoft.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository repository;

    @InjectMocks
    private ProdutoService service;

    @Test
    void deveConverterResultadosDaBuscaParaDto() {
        Produto produto = new Produto(1L, "Arroz Integral", UnidadeMedida.KG, "Saco");
        when(repository.findByNomeContainingIgnoreCase("arroz")).thenReturn(List.of(produto));

        var resultados = service.buscarPorNome("arroz");

        assertThat(resultados).hasSize(1);
        assertThat(resultados.get(0).id()).isEqualTo(1L);
        assertThat(resultados.get(0).nome()).isEqualTo("Arroz Integral");
        verify(repository).findByNomeContainingIgnoreCase("arroz");
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverCorrespondencias() {
        when(repository.findByNomeContainingIgnoreCase("inexistente")).thenReturn(List.of());

        assertThat(service.buscarPorNome("inexistente")).isEmpty();
    }
}
