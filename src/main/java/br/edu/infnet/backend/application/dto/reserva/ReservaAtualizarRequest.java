package br.edu.infnet.backend.application.dto.reserva;

import jakarta.validation.constraints.NotNull;

public record ReservaAtualizarRequest(@NotNull Acao situacao) {
  public enum Acao {
    ATENDIDA,
    CANCELADA
  }
}
