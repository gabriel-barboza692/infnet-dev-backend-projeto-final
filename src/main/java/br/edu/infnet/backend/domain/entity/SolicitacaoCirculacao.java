package br.edu.infnet.backend.domain.entity;

import br.edu.infnet.backend.domain.exception.ConflitoCirculacaoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "solicitacao_circulacao")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SolicitacaoCirculacao {
  public enum Tipo {
    EMPRESTIMO, DEVOLUCAO
  }

  public enum Situacao {
    PENDENTE, APROVADA, RECUSADA
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Tipo tipo;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Situacao situacao = Situacao.PENDENTE;

  @Column(name = "membro_id", nullable = false)
  private Long membroId;

  @Column(name = "exemplar_id")
  private Long exemplarId;

  @Column(name = "emprestimo_id")
  private Long emprestimoId;

  private SolicitacaoCirculacao(Tipo tipo, Long membroId, Long exemplarId, Long emprestimoId) {
    this.tipo = tipo;
    this.membroId = membroId;
    this.exemplarId = exemplarId;
    this.emprestimoId = emprestimoId;
  }

  public static SolicitacaoCirculacao paraEmprestimo(Long membroId, Long exemplarId) {
    return new SolicitacaoCirculacao(Tipo.EMPRESTIMO, membroId, exemplarId, null);
  }

  public static SolicitacaoCirculacao paraDevolucao(Long membroId, Long emprestimoId) {
    return new SolicitacaoCirculacao(Tipo.DEVOLUCAO, membroId, null, emprestimoId);
  }

  public void exigirPendente() {
    if (situacao != Situacao.PENDENTE) {
      throw new ConflitoCirculacaoException("A solicitação já foi processada.");
    }
  }

  public void aprovar(Long emprestimoId) {
    this.emprestimoId = emprestimoId;
    situacao = Situacao.APROVADA;
  }

  public void recusar() {
    situacao = Situacao.RECUSADA;
  }
}
