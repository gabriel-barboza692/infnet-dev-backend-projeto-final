package br.edu.infnet.backend.application.dto.reserva;

import java.time.LocalDate;

import br.edu.infnet.backend.domain.entity.Reserva;
import br.edu.infnet.backend.domain.enums.SituacaoReserva;

public record ReservaResponse(Long id, Long livroId, Long membroId, LocalDate dataDaReserva, SituacaoReserva situacao) {

  public static ReservaResponse de(Reserva reserva) {
    return new ReservaResponse(reserva.getId(), reserva.getLivro().getId(), reserva.getUsuario().getId(),
        reserva.getDataDaReserva(), reserva.getSituacao());
  }
}
