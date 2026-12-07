package br.edu.infnet.backend.domain.entity;

import java.time.LocalDate;

import br.edu.infnet.backend.domain.enums.SituacaoReserva;
import br.edu.infnet.backend.domain.exception.ConflitoDeRecursoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reserva")
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Reserva {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @EqualsAndHashCode.Include
  private Long id;

  @Column(name = "data_da_reserva", nullable = false)
  private LocalDate dataDaReserva;

  @ManyToOne
  @JoinColumn(name = "livro_id", nullable = false)
  private Livro livro;

  @ManyToOne
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Enumerated(EnumType.STRING)
  @Column(name = "situacao", nullable = false)
  private SituacaoReserva situacao = SituacaoReserva.ATIVA;

  public Reserva(LocalDate dataDaReserva, Livro livro, Usuario usuario) {
    this.dataDaReserva = dataDaReserva;
    this.livro = livro;
    this.usuario = usuario;
  }

  public void cancelar() {
    exigirAtiva();
    situacao = SituacaoReserva.CANCELADA;
  }

  public void registrarAtendimento() {
    exigirAtiva();
    situacao = SituacaoReserva.ATENDIDA;
  }

  private void exigirAtiva() {
    if (situacao != SituacaoReserva.ATIVA) {
      throw new ConflitoDeRecursoException("Somente uma reserva ativa pode ser alterada.");
    }
  }
}
