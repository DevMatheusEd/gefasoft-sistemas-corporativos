package br.com.gefasoft.config;

import br.com.gefasoft.repository.ProprietarioRepository;
import br.com.gefasoft.service.TokenService;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private static final String PREFIXO = "Bearer ";

    private final TokenService tokenService;
    private final ProprietarioRepository proprietarioRepository;

    public SecurityFilter(TokenService tokenService, ProprietarioRepository proprietarioRepository) {
        this.tokenService = tokenService;
        this.proprietarioRepository = proprietarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        SecurityContextHolder.clearContext();
        var cabecalho = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (cabecalho != null && cabecalho.startsWith(PREFIXO)) {
            tokenService.validarToken(cabecalho.substring(PREFIXO.length()))
                    .flatMap(proprietarioRepository::findById)
                    .ifPresent(proprietario -> {
                        var autenticacao = new UsernamePasswordAuthenticationToken(
                                proprietario, null, proprietario.getAuthorities());
                        var contexto = SecurityContextHolder.createEmptyContext();
                        contexto.setAuthentication(autenticacao);
                        SecurityContextHolder.setContext(contexto);
                    });
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}