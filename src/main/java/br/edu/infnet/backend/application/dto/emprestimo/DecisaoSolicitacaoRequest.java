package br.edu.infnet.backend.application.dto.emprestimo;

import com.fasterxml.jackson.annotation.JsonCreator;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class DecisaoSolicitacaoRequest {
  public enum Decisao {
    APROVAR, RECUSAR;

    @JsonCreator
    public static Decisao de(String valor) {
      return Decisao.valueOf(valor);
    }
  }

  @NotNull
  private Decisao decisao;
}
