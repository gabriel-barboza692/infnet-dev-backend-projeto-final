package br.edu.infnet.backend.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.infnet.backend.domain.entity.SolicitacaoCirculacao;
import jakarta.persistence.LockModeType;

public interface SolicitacaoCirculacaoRepository extends JpaRepository<SolicitacaoCirculacao, Long> {
  List<SolicitacaoCirculacao> findAllByOrderByIdDesc();

  List<SolicitacaoCirculacao> findByMembroIdOrderByIdDesc(Long membroId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT s FROM SolicitacaoCirculacao s WHERE s.id = :id")
  Optional<SolicitacaoCirculacao> buscarParaAtualizacao(@Param("id") Long id);
}
