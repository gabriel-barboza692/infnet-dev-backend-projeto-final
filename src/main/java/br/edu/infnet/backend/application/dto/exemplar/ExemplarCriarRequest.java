package br.edu.infnet.backend.application.dto.exemplar;

import br.edu.infnet.backend.domain.enums.EstadoDeConservacaoExemplar;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ExemplarCriarRequest(
    @NotBlank @Size(max = 100) String codigoDePatrimonio,
    @NotNull EstadoDeConservacaoExemplar estadoDeConservacao,
    Boolean bloqueadoParaUso) {
}
