package br.edu.infnet.backend.application.dto.exemplar;

import br.edu.infnet.backend.domain.enums.EstadoDeConservacaoExemplar;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ExemplarAtualizarRequest(
    @Size(max = 100) @Pattern(regexp = "(?s).*\\S.*", message = "não deve estar em branco") String codigoDePatrimonio,
    EstadoDeConservacaoExemplar estadoDeConservacao,
    Boolean bloqueadoParaUso) {
}
