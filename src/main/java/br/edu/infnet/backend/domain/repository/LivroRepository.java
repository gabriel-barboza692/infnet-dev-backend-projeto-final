package br.edu.infnet.backend.domain.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.infnet.backend.domain.entity.Livro;
import jakarta.persistence.LockModeType;

public interface LivroRepository extends JpaRepository<Livro, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT l FROM livro l WHERE l.id = :id")
  Optional<Livro> buscarParaAtualizacao(@Param("id") Long id);
}
