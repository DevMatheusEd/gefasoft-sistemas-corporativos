package br.com.gefasoft.repository;

import br.com.gefasoft.dto.ProprietarioResponseDTO;
import br.com.gefasoft.model.Proprietario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProprietarioRepository extends JpaRepository<Proprietario,Long> {
    Optional<Proprietario> findByEmail(String email);
}
