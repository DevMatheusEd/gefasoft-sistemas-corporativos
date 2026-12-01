package br.com.gefasoft.service;

import br.com.gefasoft.dto.FuncionarioRequestDTO;
import br.com.gefasoft.dto.FuncionarioResponseDTO;
import br.com.gefasoft.model.Funcionario;
import br.com.gefasoft.model.MicroAgroIndustria;
import br.com.gefasoft.repository.FuncionarioRepository;
import br.com.gefasoft.repository.MicroAgroIndustriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FuncionarioService {

    private final FuncionarioRepository repository;
    private final MicroAgroIndustriaRepository microAgroIndustriaRepository;

    // CREATE
    public FuncionarioResponseDTO cadastrar(FuncionarioRequestDTO dto) {
        MicroAgroIndustria industria = microAgroIndustriaRepository.findById(dto.microAgroIndustriaId())
                .orElseThrow(() -> new IllegalArgumentException("Micro agroindústria com id " + dto.microAgroIndustriaId() + " inexistente"));

        Funcionario funcionario = new Funcionario();
        funcionario.setNome(dto.nome());
        funcionario.setFuncao(dto.funcao());
        funcionario.setAtivo(true);
        funcionario.setMicroAgroIndustria(industria);

        Funcionario salvo = repository.save(funcionario);
        return toResponseDTO(salvo);
    }

    // READ (Listar todos)
    public List<FuncionarioResponseDTO> listarTodos() {
        return repository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    // READ (Buscar por ID)
    public FuncionarioResponseDTO buscarPorId(Long id) {
        Funcionario funcionario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado com o ID: " + id));
        return toResponseDTO(funcionario);
    }

    // UPDATE
    public FuncionarioResponseDTO atualizar(Long id, FuncionarioRequestDTO dto) {
        Funcionario funcionario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado com o ID: " + id));

        MicroAgroIndustria industria = microAgroIndustriaRepository.findById(dto.microAgroIndustriaId())
                .orElseThrow(() -> new IllegalArgumentException("Micro agroindústria com id " + dto.microAgroIndustriaId() + " inexistente"));

        funcionario.setNome(dto.nome());
        funcionario.setFuncao(dto.funcao());
        funcionario.setMicroAgroIndustria(industria);

        Funcionario atualizado = repository.save(funcionario);
        return toResponseDTO(atualizado);
    }

    // SOFT DELETE (Inativar)
    public void inativar(Long id) {
        Funcionario funcionario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado com o ID: " + id));

        funcionario.setAtivo(false);
        repository.save(funcionario);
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