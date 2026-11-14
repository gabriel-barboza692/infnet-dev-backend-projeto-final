package br.edu.infnet.backend.domain.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.infnet.backend.domain.entity.Grupo;
import br.edu.infnet.backend.domain.enums.NomeGrupo;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {
  Optional<Grupo> findByNomeGrupo(NomeGrupo nomeGrupo);
}
