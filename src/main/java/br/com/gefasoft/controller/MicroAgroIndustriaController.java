package br.com.gefasoft.controller;

import br.com.gefasoft.dto.MicroAgroIndustriaRequestDTO;
import br.com.gefasoft.dto.MicroAgroIndustriaResponseDTO;
import br.com.gefasoft.service.MicroAgroIndustriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import br.com.gefasoft.model.Proprietario;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/micro_industrias")
@RequiredArgsConstructor
public class MicroAgroIndustriaController {
    private final MicroAgroIndustriaService service;

    @PostMapping
    public ResponseEntity<MicroAgroIndustriaResponseDTO> cadastrar (@Valid @RequestBody MicroAgroIndustriaRequestDTO dto,
                                                                   @AuthenticationPrincipal Proprietario logado){
        MicroAgroIndustriaResponseDTO response = service.cadastrar(dto, logado);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<MicroAgroIndustriaResponseDTO>> listarTodos(@AuthenticationPrincipal Proprietario logado){
        return ResponseEntity.ok(service.listarTodos(logado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MicroAgroIndustriaResponseDTO> buscarPorId(@PathVariable Long id,
                                                                      @AuthenticationPrincipal Proprietario logado){
        return ResponseEntity.ok(service.buscarPorId(id, logado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MicroAgroIndustriaResponseDTO> atualizar(@PathVariable Long id,
                                                                   @Valid @RequestBody MicroAgroIndustriaRequestDTO dto,
                                                                   @AuthenticationPrincipal Proprietario logado) {
        return ResponseEntity.ok(service.atualizar(id, dto, logado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id,
                                        @AuthenticationPrincipal Proprietario logado) {
        service.excluir(id, logado);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pesquisar")
    public ResponseEntity<List<MicroAgroIndustriaResponseDTO>> buscarPorNome(@RequestParam String nome,
                                                                              @AuthenticationPrincipal Proprietario logado){
        return ResponseEntity.ok(service.buscarPorNome(nome, logado));
    }
}
