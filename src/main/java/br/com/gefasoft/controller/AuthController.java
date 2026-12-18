package br.com.gefasoft.controller;

import br.com.gefasoft.dto.ProprietarioRequestDTO;
import br.com.gefasoft.dto.auth.LoginRequestDTO;
import br.com.gefasoft.dto.auth.RegistroRequestDTO;
import br.com.gefasoft.dto.auth.TokenResponseDTO;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.repository.ProprietarioRepository;
import br.com.gefasoft.service.ProprietarioService;
import br.com.gefasoft.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final ProprietarioRepository proprietarioRepository;
    private final TokenService tokenService;
    private final ProprietarioService proprietarioService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@RequestBody @Valid LoginRequestDTO dados) {
        var credenciais = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
        var autenticacao = authenticationManager.authenticate(credenciais);
        var token = tokenService.gerarToken((Proprietario) autenticacao.getPrincipal());
        return ResponseEntity.ok(new TokenResponseDTO(token));
    }

    @PostMapping("/registrar")
    public ResponseEntity<Void> registrar(@RequestBody @Valid RegistroRequestDTO dados) {
        if (proprietarioRepository.findByEmail(dados.email()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        proprietarioService.cadastrar(new ProprietarioRequestDTO(dados.nome(), dados.senha(), dados.email()));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
