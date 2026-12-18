package br.com.gefasoft.controller;

import br.com.gefasoft.dto.ProprietarioRequestDTO;
import br.com.gefasoft.dto.ProprietarioResponseDTO;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.service.ProprietarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import br.com.gefasoft.dto.auth.AtualizarSenhaDTO;

@RestController
@RequestMapping("/proprietario")
@RequiredArgsConstructor
public class ProprietarioController {
    private final ProprietarioService service;

    @PostMapping
    public ResponseEntity<ProprietarioResponseDTO> cadastrar(@RequestBody @Valid ProprietarioRequestDTO dto,
                                                            @AuthenticationPrincipal Proprietario logado) {
        ProprietarioResponseDTO response = service.cadastrar(dto, logado);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProprietarioResponseDTO>> listarTodos(@AuthenticationPrincipal Proprietario logado){
        return ResponseEntity.ok(service.listarTodos(logado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProprietarioResponseDTO> buscarPorId(@PathVariable Long id, @AuthenticationPrincipal Proprietario logado){
        return ResponseEntity.ok(service.buscarPorId(id, logado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProprietarioResponseDTO> atualizar(@PathVariable Long id,
                                                             @RequestBody @Valid ProprietarioRequestDTO dto,
                                                             @AuthenticationPrincipal Proprietario logado
                                                             ) {

        return ResponseEntity.ok(service.atualizar(id, dto, logado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal Proprietario logado) {
        service.excluir(id, logado);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/senha")
    public ResponseEntity<Void> editarSenha(@PathVariable Long id,
                                            @RequestBody @Valid AtualizarSenhaDTO dto,
                                            @AuthenticationPrincipal Proprietario logado) {
        service.editarSenha(id, dto.senhaAtual(), dto.novaSenha(), logado);
        return ResponseEntity.noContent().build();
    }

}
