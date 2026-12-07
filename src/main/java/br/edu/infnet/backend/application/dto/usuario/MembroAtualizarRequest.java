package br.edu.infnet.backend.application.dto.usuario;

import br.edu.infnet.backend.domain.enums.SituacaoCadastro;
import br.edu.infnet.backend.domain.enums.TipoUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MembroAtualizarRequest(
    @Size(min = 5, max = 100) @Pattern(regexp = "(?s).*\\S.*", message = "não deve estar em branco") String nome,
    @Size(max = 100) @Pattern(regexp = "(?s).*\\S.*", message = "não deve estar em branco") String matricula,
    TipoUsuario tipoUsuario,
    @Email @Size(max = 100) @Pattern(regexp = "(?s).*\\S.*", message = "não deve estar em branco") String email,
    SituacaoCadastro situacao) {
}
