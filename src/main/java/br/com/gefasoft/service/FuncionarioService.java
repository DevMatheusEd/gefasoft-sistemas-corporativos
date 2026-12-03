package br.com.gefasoft.service;

import br.com.gefasoft.dto.FuncionarioRequestDTO;
import br.com.gefasoft.dto.FuncionarioResponseDTO;
import br.com.gefasoft.model.Funcionario;
import br.com.gefasoft.model.MicroAgroIndustria;
import br.com.gefasoft.model.Perfil;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.repository.FuncionarioRepository;
import br.com.gefasoft.service.MicroAgroIndustriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FuncionarioService {

    private final FuncionarioRepository repository;
    private final MicroAgroIndustriaService microAgroIndustriaService;

    // CREATE
    public FuncionarioResponseDTO cadastrar(FuncionarioRequestDTO dto, Proprietario logado) {
        MicroAgroIndustria industria = microAgroIndustriaService.buscarEntidadeEValidarDono(dto.microAgroIndustriaId(), logado);

        Funcionario funcionario = new Funcionario();
        funcionario.setNome(dto.nome());
        funcionario.setFuncao(dto.funcao());
        funcionario.setAtivo(true);
        funcionario.setMicroAgroIndustria(industria);

        Funcionario salvo = repository.save(funcionario);
        return toResponseDTO(salvo);
    }

    // READ
    public List<FuncionarioResponseDTO> listarTodos(Proprietario logado) {
        List<Funcionario> funcionarios;

        if (logado.getPerfil() == Perfil.ADMIN) {
            funcionarios = repository.findAll();
        } else {
            funcionarios = repository.findByMicroAgroIndustriaProprietarioId(logado.getId());
        }
        return funcionarios.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    // READ (Buscar por ID)
    public FuncionarioResponseDTO buscarPorId(Long id, Proprietario logado) {
        Funcionario funcionario = buscarFuncionarioEValidarDono(id, logado);
        return toResponseDTO(funcionario);
    }

    // UPDATE
    public FuncionarioResponseDTO atualizar(Long id, FuncionarioRequestDTO dto, Proprietario logado) {
        Funcionario funcionario = buscarFuncionarioEValidarDono(id, logado);
        MicroAgroIndustria novaIndustria = microAgroIndustriaService.buscarEntidadeEValidarDono(dto.microAgroIndustriaId(), logado);

        funcionario.setNome(dto.nome());
        funcionario.setFuncao(dto.funcao());
        funcionario.setMicroAgroIndustria(novaIndustria);

        Funcionario atualizado = repository.save(funcionario);
        return toResponseDTO(atualizado);
    }

    // SOFT DELETE (Inativar)
    public void inativar(Long id, Proprietario logado) {
        Funcionario funcionario = buscarFuncionarioEValidarDono(id, logado);
        funcionario.setAtivo(false);
        repository.save(funcionario);
    }

    // REATIVAR (Desfazer Soft Delete)
    public void ativar(Long id, Proprietario logado) {
        Funcionario funcionario = buscarFuncionarioEValidarDono(id, logado);
        funcionario.setAtivo(true);
        repository.save(funcionario);
    }

    private Funcionario buscarFuncionarioEValidarDono(Long funcionarioId, Proprietario logado) {
        Funcionario funcionario = repository.findById(funcionarioId)
                .orElseThrow(() -> new IllegalArgumentException("Funcionário não encontrado com o ID: " + funcionarioId));

        microAgroIndustriaService.validarDonoDaIndustria(funcionario.getMicroAgroIndustria(), logado);
        return funcionario;
    }

    private FuncionarioResponseDTO toResponseDTO(Funcionario funcionario) {
        return new FuncionarioResponseDTO(
                funcionario.getId(),
                funcionario.getNome(),
                funcionario.getFuncao(),
                funcionario.getAtivo(),
                funcionario.getMicroAgroIndustria().getNome()
        );
    }
}