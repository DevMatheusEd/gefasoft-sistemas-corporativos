package br.com.gefasoft.service;

import br.com.gefasoft.dto.MicroAgroIndustriaRequestDTO;
import br.com.gefasoft.dto.MicroAgroIndustriaResponseDTO;
import br.com.gefasoft.model.MicroAgroIndustria;
import br.com.gefasoft.model.Perfil;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.repository.MicroAgroIndustriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MicroAgroIndustriaService {
    private final MicroAgroIndustriaRepository repository;
    private final ProprietarioService proprietarioService;

    public MicroAgroIndustriaResponseDTO cadastrar(MicroAgroIndustriaRequestDTO dto, Proprietario logado) {
        validarProprietario(dto.proprietarioId(), logado);
        Proprietario proprietario = proprietarioService.buscarEntidadePorId(dto.proprietarioId());
        MicroAgroIndustria industria = new MicroAgroIndustria(null, dto.nome(), proprietario, new ArrayList<>());
        MicroAgroIndustria salva = repository.save(industria);
        return toResponseDTO(salva);
    }

    public List<MicroAgroIndustriaResponseDTO> listarTodos(Proprietario logado) {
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

    public MicroAgroIndustriaResponseDTO buscarPorId(Long id, Proprietario logado) {
        MicroAgroIndustria industria = buscarEntidadePorId(id);
        validarDonoDaIndustria(industria, logado);
        return toResponseDTO(industria);
    }

    public MicroAgroIndustriaResponseDTO atualizar(Long id, MicroAgroIndustriaRequestDTO dto, Proprietario logado) {
        MicroAgroIndustria industria = buscarEntidadePorId(id);
        validarDonoDaIndustria(industria, logado);
        validarProprietario(dto.proprietarioId(), logado);

        Proprietario proprietario = proprietarioService.buscarEntidadePorId(dto.proprietarioId());
        industria.setNome(dto.nome());
        industria.setProprietario(proprietario);

        MicroAgroIndustria atualizado = repository.save(industria);
        return toResponseDTO(atualizado);
    }

    public List<MicroAgroIndustriaResponseDTO> buscarPorNome(String nome, Proprietario logado) {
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
        MicroAgroIndustria industria = buscarEntidadePorId(id);
        validarDonoDaIndustria(industria, logado);
        repository.delete(industria);
    }

    private MicroAgroIndustriaResponseDTO toResponseDTO(MicroAgroIndustria industria) {
        return new MicroAgroIndustriaResponseDTO(
                industria.getId(),
                industria.getNome(),
                industria.getProprietario().getNome()
        );
    }

    private MicroAgroIndustria buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Micro industria com id " + id + " inexistente"));
    }

    public void validarDonoDaIndustria(MicroAgroIndustria industria, Proprietario logado) {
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
    public MicroAgroIndustria buscarEntidadeEValidarDono(Long id, Proprietario logado) {
        MicroAgroIndustria industria = buscarEntidadePorId(id);
        validarDonoDaIndustria(industria, logado);
        return industria;
    }
}
