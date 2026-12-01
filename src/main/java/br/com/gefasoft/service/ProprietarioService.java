package br.com.gefasoft.service;

import br.com.gefasoft.dto.ProprietarioRequestDTO;
import br.com.gefasoft.dto.ProprietarioResponseDTO;
import br.com.gefasoft.model.Perfil;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.repository.ProprietarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProprietarioService {
    private final ProprietarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    // Usado no auto-cadastro público (AuthController)
    public ProprietarioResponseDTO cadastrar(ProprietarioRequestDTO dto) {
        if (repository.findByEmail(dto.email()).isPresent()) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        String senhaCriptografada = passwordEncoder.encode(dto.senha());

        Proprietario usuario = new Proprietario(
                null,
                dto.nome(),
                senhaCriptografada,
                dto.email(),
                Perfil.PROPRIETARIO,
                new ArrayList<>()
        );

        Proprietario userSalvo = repository.save(usuario);
        return toResponseDTO(userSalvo);
    }

    // Usado no endpoint administrativo (ProprietarioController)
    public ProprietarioResponseDTO cadastrar(ProprietarioRequestDTO dto, Proprietario logado) {
        validarAdmin(logado, "Somente administradores podem cadastrar proprietários.");
        return cadastrar(dto);
    }

    public List<ProprietarioResponseDTO> listarTodos(Proprietario logado) {
        validarAdmin(logado, "Somente administradores podem listar todos os proprietários.");
        return repository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public ProprietarioResponseDTO buscarPorId(Long id, Proprietario logado) {
        validarPermissao(id, logado);
        return toResponseDTO(buscarEntidadePorId(id));
    }

    public Proprietario buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proprietário de id " + id + " inexistente"));
    }

    public ProprietarioResponseDTO atualizar(Long id, ProprietarioRequestDTO dto, Proprietario logado) {
        validarPermissao(id, logado);
        Proprietario usuario = buscarEntidadePorId(id);

        repository.findByEmail(dto.email()).ifPresent(outro -> {
            if (!outro.getId().equals(id)) {
                throw new IllegalArgumentException("E-mail já cadastrado.");
            }
        });

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());

        Proprietario atualizado = repository.save(usuario);
        return toResponseDTO(atualizado);
    }

    public void excluir(Long id, Proprietario logado) {
        validarPermissao(id, logado);
        Proprietario usuario = buscarEntidadePorId(id);
        repository.delete(usuario);
    }

    public void editarSenha(Long id, String senhaAtual, String novaSenha, Proprietario logado) {
        validarPermissao(id, logado);
        Proprietario usuario = buscarEntidadePorId(id);

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new IllegalArgumentException("A senha atual está incorreta.");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        repository.save(usuario);
    }

    private ProprietarioResponseDTO toResponseDTO(Proprietario prop) {
        return new ProprietarioResponseDTO(
                prop.getId(),
                prop.getNome(),
                prop.getEmail()
        );
    }

    private void validarPermissao(Long idAlvo, Proprietario logado) {
        boolean isAdmin = logado != null && logado.getPerfil() == Perfil.ADMIN;
        boolean isProprioDono = logado != null && logado.getId().equals(idAlvo);

        if (!isAdmin && !isProprioDono) {
            throw new AccessDeniedException("Você não tem permissão para acessar ou alterar dados de outro proprietário.");
        }
    }

    private void validarAdmin(Proprietario logado, String mensagem) {
        if (logado == null || logado.getPerfil() != Perfil.ADMIN) {
            throw new AccessDeniedException(mensagem);
        }
    }
}
