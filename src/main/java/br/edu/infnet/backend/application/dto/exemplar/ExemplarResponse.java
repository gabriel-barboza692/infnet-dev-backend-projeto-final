package br.edu.infnet.backend.application.dto.exemplar;

import br.edu.infnet.backend.domain.entity.Exemplar;
import br.edu.infnet.backend.domain.enums.EstadoDeConservacaoExemplar;

public record ExemplarResponse(Long id, Long livroId, String codigoDePatrimonio,
    EstadoDeConservacaoExemplar estadoDeConservacao, boolean bloqueadoParaUso, boolean aptoParaUso) {

  public static ExemplarResponse de(Exemplar exemplar) {
    return new ExemplarResponse(exemplar.getId(), exemplar.getLivro().getId(), exemplar.getCodigoDePatrimonio(),
        exemplar.getEstadoDeConservacaoExemplar(), exemplar.isBloqueadoParaUso(), exemplar.aptoParaUso());
  }
}
