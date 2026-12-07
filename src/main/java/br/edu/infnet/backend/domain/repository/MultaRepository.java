package br.edu.infnet.backend.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.infnet.backend.domain.entity.Multa;
import jakarta.persistence.LockModeType;

public interface MultaRepository extends JpaRepository<Multa, Long> {
  @Query("""
      SELECT m FROM Multa m
       WHERE (:membroId IS NULL OR m.usuario.id = :membroId)
         AND (:pago IS NULL OR m.pago = :pago)
       ORDER BY m.id DESC
      """)
  List<Multa> listar(@Param("membroId") Long membroId, @Param("pago") Boolean pago);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT m FROM Multa m WHERE m.id = :id")
  Optional<Multa> buscarParaAtualizacao(@Param("id") Long id);
}
