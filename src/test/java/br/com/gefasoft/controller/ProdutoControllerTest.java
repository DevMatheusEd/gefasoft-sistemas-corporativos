package br.com.gefasoft.controller;

import br.com.gefasoft.dto.ProdutoResponseDTO;
import br.com.gefasoft.model.UnidadeMedida;
import br.com.gefasoft.service.ProdutoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProdutoControllerTest {

    @Mock
    private ProdutoService service;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProdutoController(service)).build();
    }

    @Test
    void deveDisponibilizarBuscaPorNomeNoEndpointDeProdutos() throws Exception {
        when(service.buscarPorNome("arroz")).thenReturn(List.of(
                new ProdutoResponseDTO(1L, "Arroz Integral", UnidadeMedida.KG, "Saco")
        ));

        mockMvc.perform(get("/produtos").param("nome", "arroz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Arroz Integral"));

        verify(service).buscarPorNome("arroz");
    }

    @Test
    void deveRetornarListaVaziaQuandoBuscaNoEndpointNaoEncontrarProdutos() throws Exception {
        when(service.buscarPorNome("inexistente")).thenReturn(List.of());

        mockMvc.perform(get("/produtos").param("nome", "inexistente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void deveContinuarListandoTodosQuandoNomeNaoForInformado() throws Exception {
        when(service.listarTodos()).thenReturn(List.of());

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).listarTodos();
    }
}
