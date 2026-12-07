package br.edu.infnet.backend.application.dto.emprestimo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

@Getter
public class DevolucaoRequest {
  @NotNull
  @Positive
  private Long emprestimoId;

  @Positive
  private Long membroId;
}
