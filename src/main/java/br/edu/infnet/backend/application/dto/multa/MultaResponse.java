package br.edu.infnet.backend.application.dto.multa;

import java.math.BigDecimal;

import br.edu.infnet.backend.domain.entity.Multa;

public record MultaResponse(Long id, Long membroId, Long emprestimoId, BigDecimal valor, Situacao situacao) {

  public static MultaResponse de(Multa multa) {
    return new MultaResponse(multa.getId(), multa.getUsuario().getId(), multa.getEmprestimo().getId(),
        multa.getValorPago(), multa.getPago() ? Situacao.PAGA : Situacao.PENDENTE);
  }

  public enum Situacao {
    PENDENTE,
    PAGA
  }
}
