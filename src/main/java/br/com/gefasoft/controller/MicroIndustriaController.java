package br.com.gefasoft.controller;

import br.com.gefasoft.dto.MicroIndustriaRequestDTO;
import br.com.gefasoft.dto.MicroIndustriaResponseDTO;
import br.com.gefasoft.service.MicroIndustriaService;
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
public class MicroIndustriaController {
    private final MicroIndustriaService service;

    @PostMapping
    public ResponseEntity<MicroIndustriaResponseDTO> cadastrar (@Valid @RequestBody MicroIndustriaRequestDTO dto,
                                                                @AuthenticationPrincipal Proprietario logado){
        MicroIndustriaResponseDTO response = service.cadastrar(dto, logado);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<MicroIndustriaResponseDTO>> listarTodos(@AuthenticationPrincipal Proprietario logado){
        return ResponseEntity.ok(service.listarTodos(logado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MicroIndustriaResponseDTO> buscarPorId(@PathVariable Long id,
                                                                 @AuthenticationPrincipal Proprietario logado){
        return ResponseEntity.ok(service.buscarPorId(id, logado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MicroIndustriaResponseDTO> atualizar(@PathVariable Long id,
                                                                   @Valid @RequestBody MicroIndustriaRequestDTO dto,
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
    public ResponseEntity<List<MicroIndustriaResponseDTO>> buscarPorNome(@RequestParam String nome,
                                                                         @AuthenticationPrincipal Proprietario logado){
        return ResponseEntity.ok(service.buscarPorNome(nome, logado));
    }
}
