package br.com.gefasoft.repository;

import br.com.gefasoft.model.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    List<Funcionario> findByMicroAgroIndustriaProprietarioId(Long proprietarioId);
    List<Funcionario> findByMicroAgroIndustriaProprietarioIdAndAtivo(Long proprietarioId, Boolean ativo);
}