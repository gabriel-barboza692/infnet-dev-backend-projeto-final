package br.edu.infnet.backend.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.infnet.backend.domain.entity.Reserva;
import br.edu.infnet.backend.domain.enums.SituacaoReserva;
import jakarta.persistence.LockModeType;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
  boolean existsByUsuario_IdAndLivro_IdAndSituacao(Long membroId, Long livroId, SituacaoReserva situacao);

  List<Reserva> findAllByOrderByIdDesc();

  List<Reserva> findByUsuario_IdOrderByIdDesc(Long membroId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT r FROM Reserva r WHERE r.id = :id")
  Optional<Reserva> buscarParaAtualizacao(@Param("id") Long id);
}
