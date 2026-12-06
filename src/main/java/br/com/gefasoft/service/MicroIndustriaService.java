package br.com.gefasoft.service;

import br.com.gefasoft.dto.MicroIndustriaRequestDTO;
import br.com.gefasoft.dto.MicroIndustriaResponseDTO;
import br.com.gefasoft.model.MicroIndustria;
import br.com.gefasoft.model.Perfil;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.repository.MicroIndustriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MicroIndustriaService {
    private final MicroIndustriaRepository repository;
    private final ProprietarioService proprietarioService;

    public MicroIndustriaResponseDTO cadastrar(MicroIndustriaRequestDTO dto, Proprietario logado) {
        validarProprietario(dto.proprietarioId(), logado);
        Proprietario proprietario = proprietarioService.buscarEntidadePorId(dto.proprietarioId());
        MicroIndustria industria = new MicroIndustria(null, dto.nome(), proprietario, new ArrayList<>());
        MicroIndustria salva = repository.save(industria);
        return toResponseDTO(salva);
    }

    public List<MicroIndustriaResponseDTO> listarTodos(Proprietario logado) {
        if (logado.getPerfil() == Perfil.ADMIN) {
            return repository.findAll()
                    .stream()
                    .map(this::toResponseDTO)
                    .toList();
        }
        return repository.findByProprietarioId(logado.getId())
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public MicroIndustriaResponseDTO buscarPorId(Long id, Proprietario logado) {
        MicroIndustria industria = buscarEntidadePorId(id);
        validarDonoDaIndustria(industria, logado);
        return toResponseDTO(industria);
    }

    public MicroIndustriaResponseDTO atualizar(Long id, MicroIndustriaRequestDTO dto, Proprietario logado) {
        MicroIndustria industria = buscarEntidadePorId(id);
        validarDonoDaIndustria(industria, logado);
        validarProprietario(dto.proprietarioId(), logado);

        Proprietario proprietario = proprietarioService.buscarEntidadePorId(dto.proprietarioId());
        industria.setNome(dto.nome());
        industria.setProprietario(proprietario);

        MicroIndustria atualizado = repository.save(industria);
        return toResponseDTO(atualizado);
    }

    public List<MicroIndustriaResponseDTO> buscarPorNome(String nome, Proprietario logado) {
        if (logado.getPerfil() == Perfil.ADMIN) {
            return repository.findByNomeContainingIgnoreCase(nome)
                    .stream()
                    .map(this::toResponseDTO)
                    .toList();
        }
        return repository.findByNomeContainingIgnoreCaseAndProprietarioId(nome, logado.getId())
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public void excluir(Long id, Proprietario logado) {
        MicroIndustria industria = buscarEntidadePorId(id);
        validarDonoDaIndustria(industria, logado);
        repository.delete(industria);
    }

    private MicroIndustriaResponseDTO toResponseDTO(MicroIndustria industria) {
        return new MicroIndustriaResponseDTO(
                industria.getId(),
                industria.getNome(),
                industria.getProprietario().getNome()
        );
    }

    private MicroIndustria buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Micro industria com id " + id + " inexistente"));
    }

    public void validarDonoDaIndustria(MicroIndustria industria, Proprietario logado) {
        if ( logado == null || logado.getPerfil() != Perfil.ADMIN
                && !industria.getProprietario().getId().equals(logado.getId())) {
            throw new AccessDeniedException("Voce nao tem permissao para esta acao");
        }
    }

    private void validarProprietario(Long proprietarioId, Proprietario logado) {
        if (logado == null || logado.getPerfil() != Perfil.ADMIN
                && !proprietarioId.equals(logado.getId())) {
            throw new AccessDeniedException("Voce nao tem permissao para esta acao");
        }
    }
    public MicroIndustria buscarEntidadeEValidarDono(Long id, Proprietario logado) {
        MicroIndustria industria = buscarEntidadePorId(id);
        validarDonoDaIndustria(industria, logado);
        return industria;
    }
}
