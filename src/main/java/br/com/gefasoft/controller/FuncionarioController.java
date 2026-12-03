package br.com.gefasoft.controller;

import br.com.gefasoft.dto.FuncionarioRequestDTO;
import br.com.gefasoft.dto.FuncionarioResponseDTO;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.service.FuncionarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/funcionarios")
@RequiredArgsConstructor
public class FuncionarioController {

    private final FuncionarioService service;

    // POST /funcionarios (Cadastrar)
    @PostMapping
    public ResponseEntity<FuncionarioResponseDTO> cadastrar(
            @RequestBody @Valid FuncionarioRequestDTO dto,
            @AuthenticationPrincipal Proprietario logado) {
        FuncionarioResponseDTO response = service.cadastrar(dto, logado);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /funcionarios (Listar todos do proprietário logado, ou todos se for ADMIN)
    @GetMapping
    public ResponseEntity<List<FuncionarioResponseDTO>> listarTodos(
            @AuthenticationPrincipal Proprietario logado) {
        return ResponseEntity.ok(service.listarTodos(logado));
    }

    // GET /funcionarios/{id} (Buscar por ID)
    @GetMapping("/{id}")
    public ResponseEntity<FuncionarioResponseDTO> buscarPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Proprietario logado) {
        return ResponseEntity.ok(service.buscarPorId(id, logado));
    }

    // PUT /funcionarios/{id} (Atualizar)
    @PutMapping("/{id}")
    public ResponseEntity<FuncionarioResponseDTO> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid FuncionarioRequestDTO dto,
            @AuthenticationPrincipal Proprietario logado) {
        return ResponseEntity.ok(service.atualizar(id, dto, logado));
    }

    // DELETE /funcionarios/{id} (Soft delete - Inativar funcionário)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(
            @PathVariable Long id,
            @AuthenticationPrincipal Proprietario logado) {
        service.inativar(id, logado);
        return ResponseEntity.noContent().build();
    }

    // PATCH /funcionarios/{id}/ativar (Reativar funcionário)
    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(
            @PathVariable Long id,
            @AuthenticationPrincipal Proprietario logado) {
        service.ativar(id, logado);
        return ResponseEntity.noContent().build();
    }
}