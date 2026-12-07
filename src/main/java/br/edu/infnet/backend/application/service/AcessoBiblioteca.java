package br.edu.infnet.backend.application.service;

import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.enums.SituacaoCadastro;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.exception.UsuarioNaoPodeAlterarRecursoException;
import br.edu.infnet.backend.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AcessoBiblioteca {
  private final UserRepository userRepository;

  public Usuario buscarUsuarioAutenticado(Long usuarioId) {
    Usuario usuario = userRepository.findById(usuarioId)
        .orElseThrow(() -> new InsufficientAuthenticationException("Usuário autenticado não encontrado."));
    if (usuario.getSituacao() == SituacaoCadastro.INATIVO) {
      throw new UsuarioNaoPodeAlterarRecursoException("O cadastro do usuário está inativo.");
    }
    return usuario;
  }

  public Usuario buscarMembroEmNomeDe(Usuario solicitante, Long membroId) {
    if (membroId == null || membroId.equals(solicitante.getId())) {
      return solicitante;
    }
    exigirEquipe(solicitante);
    return userRepository.findById(membroId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Membro com ID " + membroId + " não encontrado."));
  }

  @Transactional(readOnly = true)
  public void autorizarEquipe(Long usuarioId) {
    exigirEquipe(buscarUsuarioAutenticado(usuarioId));
  }

  public static void exigirEquipe(Usuario usuario) {
    if (!usuario.podeAdministrarBiblioteca()) {
      throw new UsuarioNaoPodeAlterarRecursoException("A operação é exclusiva da equipe da biblioteca.");
    }
  }

  public static void exigirCadastroValido(Usuario membro) {
    if (!membro.cadastroValido()) {
      throw new UsuarioNaoPodeAlterarRecursoException("É necessário um cadastro ativo para realizar esta operação.");
    }
  }

  public static void exigirTitular(Long membroId, Long titularId) {
    if (!membroId.equals(titularId)) {
      throw new UsuarioNaoPodeAlterarRecursoException("O registro pertence a outro membro.");
    }
  }
}
