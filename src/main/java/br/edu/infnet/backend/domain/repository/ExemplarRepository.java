package br.edu.infnet.backend.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.infnet.backend.domain.entity.Exemplar;
import jakarta.persistence.LockModeType;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {
  List<Exemplar> findByLivro_IdOrderById(Long livroId);

  @Query("SELECT e.livro.id FROM Exemplar e WHERE e.id = :id")
  Optional<Long> buscarLivroId(@Param("id") Long id);

  @Query("""
      SELECT e AS exemplar, CASE WHEN p.id IS NULL THEN false ELSE true END AS emprestado
        FROM Exemplar e
        LEFT JOIN Emprestimo p ON p.exemplar = e AND p.dataEfetivaDeDevolucao IS NULL
       WHERE e.livro.id = :livroId
      """)
  List<DisponibilidadeExemplar> buscarDisponibilidade(@Param("livroId") Long livroId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT e FROM Exemplar e WHERE e.id = :id")
  Optional<Exemplar> buscarParaAtualizacao(@Param("id") Long id);

  interface DisponibilidadeExemplar {
    Exemplar getExemplar();

    boolean isEmprestado();
  }
}
