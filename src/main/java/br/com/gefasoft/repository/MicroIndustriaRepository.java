package br.com.gefasoft.repository;

import br.com.gefasoft.model.MicroIndustria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MicroIndustriaRepository extends JpaRepository<MicroIndustria, Long>{
    List<MicroIndustria> findByNomeContainingIgnoreCase(String nome);
    List<MicroIndustria> findByProprietarioId(Long proprietarioId);
    List<MicroIndustria> findByNomeContainingIgnoreCaseAndProprietarioId(String nome, Long proprietarioId);
}
