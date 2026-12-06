package br.com.gefasoft.service;

import br.com.gefasoft.dto.FuncionarioRequestDTO;
import br.com.gefasoft.dto.FuncionarioResponseDTO;
import br.com.gefasoft.model.Funcionario;
import br.com.gefasoft.model.MicroIndustria;
import br.com.gefasoft.model.Perfil;
import br.com.gefasoft.model.Proprietario;
import br.com.gefasoft.repository.FuncionarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FuncionarioService {

    private final FuncionarioRepository repository;
    private final MicroIndustriaService microIndustriaService;

    // CREATE
    public FuncionarioResponseDTO cadastrar(FuncionarioRequestDTO dto, Proprietario logado) {
        MicroIndustria industria = microIndustriaService.buscarEntidadeEValidarDono(dto.microAgroIndustriaId(), logado);

        Funcionario funcionario = new Funcionario();
        funcionario.setNome(dto.nome());
        funcionario.setFuncao(dto.funcao());
        funcionario.setAtivo(true);
        funcionario.setMicroIndustria(industria);

        Funcionario salvo = repository.save(funcionario);
        return toResponseDTO(salvo);
    }

    // READ
    public List<FuncionarioResponseDTO> listarTodos(Proprietario logado) {
        List<Funcionario> funcionarios;

        if (logado.getPerfil() == Perfil.ADMIN) {
            funcionarios = repository.findAll();
        } else {
            funcionarios = repository.findByMicroIndustriaProprietarioId(logado.getId());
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
        MicroIndustria novaIndustria = microIndustriaService.buscarEntidadeEValidarDono(dto.microAgroIndustriaId(), logado);

        funcionario.setNome(dto.nome());
        funcionario.setFuncao(dto.funcao());
        funcionario.setMicroIndustria(novaIndustria);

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

        microIndustriaService.validarDonoDaIndustria(funcionario.getMicroIndustria(), logado);
        return funcionario;
    }

    private FuncionarioResponseDTO toResponseDTO(Funcionario funcionario) {
        return new FuncionarioResponseDTO(
                funcionario.getId(),
                funcionario.getNome(),
                funcionario.getFuncao(),
                funcionario.getAtivo(),
                funcionario.getMicroIndustria().getNome()
        );
    }
}