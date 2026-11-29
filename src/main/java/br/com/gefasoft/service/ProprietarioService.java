package br.com.gefasoft.service;

import br.com.gefasoft.dto.ProprietarioRequestDTO;
import br.com.gefasoft.dto.ProprietarioResponseDTO;

import br.com.gefasoft.model.Perfil;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.repository.ProprietarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProprietarioService {
    private final ProprietarioRepository repository;
    private final PasswordEncoder passwordEncoder;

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

    public List<ProprietarioResponseDTO> listarTodos() {
        return repository.findAll()
                .stream()
                .map(p -> new ProprietarioResponseDTO(p.getId(), p.getNome(), p.getEmail()))
                .toList();
    }

    public ProprietarioResponseDTO buscarPorId(Long id){
        return toResponseDTO(buscarEntidadePorId(id));
    }

    public Proprietario buscarEntidadePorId(Long id){
        return repository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Proprietário de id " + id + " inexistente"));
    }

    public ProprietarioResponseDTO atualizar(Long id, ProprietarioRequestDTO dto) {
        Proprietario usuario = buscarEntidadePorId(id);

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));

        Proprietario atualizado = repository.save(usuario);
        return toResponseDTO(atualizado);
    }

    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Proprietário de id " + id + " inexistente");
        }
        repository.deleteById(id);
    }

    public void editarSenha(Long id, String senhaAtual, String novaSenha) {
        Proprietario usuario = buscarEntidadePorId(id);

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new IllegalArgumentException("A senha atual está incorreta.");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        repository.save(usuario);
    }

    private ProprietarioResponseDTO toResponseDTO(Proprietario prop){
        return new ProprietarioResponseDTO(
                prop.getId(),
                prop.getNome(),
                prop.getEmail());
    }

}
