package br.com.gefasoft.service;

import br.com.gefasoft.model.Proprietario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
public class TokenService {

    private static final String EMISSOR = "gefasoft";

    private final Algorithm algoritmo;
    private final Duration validade;

    public TokenService(@Value("${api.security.token.secret}") String segredo,
                        @Value("${api.security.token.expiracao-horas}") long expiracaoHoras) {
        this.algoritmo = Algorithm.HMAC256(segredo);
        this.validade = Duration.ofHours(expiracaoHoras);
    }

    public String gerarToken(Proprietario usuario) {
        return JWT.create()
                .withIssuer(EMISSOR)
                .withSubject(usuario.getId().toString())
                .withExpiresAt(Instant.now().plus(validade))
                .sign(algoritmo);
    }

    public Optional<Long> validarToken(String token) {
        try {
            var subject = JWT.require(algoritmo)
                    .withIssuer(EMISSOR)
                    .build()
                    .verify(token)
                    .getSubject();
            return Optional.ofNullable(subject).map(Long::valueOf);
        } catch (JWTVerificationException | NumberFormatException e) {
            return Optional.empty();
        }
    }
}
