package br.edu.infnet.backend.application.dto.emprestimo;

import java.time.LocalDate;

import br.edu.infnet.backend.domain.entity.Emprestimo;
import br.edu.infnet.backend.domain.entity.Exemplar;
import br.edu.infnet.backend.domain.enums.EstadoDeConservacaoExemplar;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class EmprestimoResponse {
  public enum Situacao {
    ATIVO, DEVOLVIDO
  }

  private final Long emprestimoId;
  private final Long membroId;
  private final Long exemplarId;
  private final String titulo;
  private final EstadoDeConservacaoExemplar estadoDeConservacaoExemplar;
  private final Situacao situacao;
  private final LocalDate dataDeRetirada;
  private final LocalDate prazoDeDevolucao;
  private final LocalDate dataEfetivaDeDevolucao;

  public static EmprestimoResponse de(Emprestimo emprestimo) {
    Exemplar exemplar = emprestimo.getExemplar();
    return new EmprestimoResponse(emprestimo.getId(), emprestimo.getUsuario().getId(), exemplar.getId(),
        exemplar.getLivro().getTitulo(), exemplar.getEstadoDeConservacaoExemplar(),
        emprestimo.ativo() ? Situacao.ATIVO : Situacao.DEVOLVIDO, emprestimo.getDataDeRetirada(),
        emprestimo.getPrazoDeDevolucao(), emprestimo.getDataEfetivaDeDevolucao());
  }
}
