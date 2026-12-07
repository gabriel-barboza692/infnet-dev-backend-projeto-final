package br.edu.infnet.backend.application.dto.emprestimo;

import br.edu.infnet.backend.domain.entity.SolicitacaoCirculacao;
import br.edu.infnet.backend.domain.entity.SolicitacaoCirculacao.Situacao;
import br.edu.infnet.backend.domain.entity.SolicitacaoCirculacao.Tipo;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class SolicitacaoCirculacaoResponse {
  private final Long id;
  private final Tipo tipo;
  private final Situacao situacao;
  private final Long membroId;
  private final Long exemplarId;
  private final Long emprestimoId;
  private final EmprestimoResponse emprestimo;

  public static SolicitacaoCirculacaoResponse de(SolicitacaoCirculacao solicitacao, EmprestimoResponse emprestimo) {
    return new SolicitacaoCirculacaoResponse(solicitacao.getId(), solicitacao.getTipo(), solicitacao.getSituacao(),
        solicitacao.getMembroId(), solicitacao.getExemplarId(), solicitacao.getEmprestimoId(), emprestimo);
  }
}
