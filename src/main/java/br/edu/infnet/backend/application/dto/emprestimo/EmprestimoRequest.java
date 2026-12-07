package br.edu.infnet.backend.application.dto.emprestimo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

@Getter
public class EmprestimoRequest {
  @NotNull
  @Positive
  private Long exemplarId;

  @Positive
  private Long membroId;
}
