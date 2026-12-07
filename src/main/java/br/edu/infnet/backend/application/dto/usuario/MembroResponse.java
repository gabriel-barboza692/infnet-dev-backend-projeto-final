package br.edu.infnet.backend.application.dto.usuario;

import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.enums.SituacaoCadastro;
import br.edu.infnet.backend.domain.enums.TipoUsuario;

public record MembroResponse(Long id, String nome, String matricula, TipoUsuario tipoUsuario, String email,
    SituacaoCadastro situacao) {

  public static MembroResponse de(Usuario usuario) {
    return new MembroResponse(usuario.getId(), usuario.getNome(), usuario.getMatricula(), usuario.getTipoUsuario(),
        usuario.getEmail(), usuario.getSituacao());
  }
}
