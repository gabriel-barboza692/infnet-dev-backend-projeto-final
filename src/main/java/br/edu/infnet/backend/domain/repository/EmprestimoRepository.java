package br.edu.infnet.backend.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.infnet.backend.domain.entity.Emprestimo;
import jakarta.persistence.LockModeType;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
  long countByUsuario_IdAndDataEfetivaDeDevolucaoIsNull(Long usuarioId);

  boolean existsByExemplar_Livro_IdAndDataEfetivaDeDevolucaoIsNull(Long livroId);

  List<Emprestimo> findAllByOrderByIdDesc();

  List<Emprestimo> findByUsuario_IdOrderByIdDesc(Long usuarioId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT e FROM Emprestimo e WHERE e.id = :id")
  Optional<Emprestimo> buscarParaAtualizacao(@Param("id") Long id);

  @Query("""
        SELECT CASE WHEN count(e) > 0 THEN true ELSE false END
          FROM Emprestimo e
         WHERE e.exemplar.id = :exemplarId
           AND e.dataEfetivaDeDevolucao IS NULL

      """)
  boolean exemplarEstaEmprestado(@Param("exemplarId") Long exemplarId);
}
