package br.edu.infnet.backend.application.service.usuario;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.dto.usuario.MembroAtualizarRequest;
import br.edu.infnet.backend.application.dto.usuario.MembroResponse;
import br.edu.infnet.backend.application.dto.usuario.RegisterUsuarioRequest;
import br.edu.infnet.backend.application.service.AcessoBiblioteca;
import br.edu.infnet.backend.application.service.AuthenticationService;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.enums.NomeGrupo;
import br.edu.infnet.backend.domain.enums.SituacaoCadastro;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MembroService {
  private final UserRepository usuarios;
  private final AcessoBiblioteca acesso;
  private final AuthenticationService authenticationService;

  public MembroResponse cadastrar(Long usuarioId, RegisterUsuarioRequest request) {
    acesso.autorizarEquipe(usuarioId);
    return MembroResponse.de(authenticationService.cadastrarLeitor(request, SituacaoCadastro.ATIVO));
  }

  @Transactional(readOnly = true)
  public List<MembroResponse> listar(Long usuarioId) {
    acesso.autorizarEquipe(usuarioId);
    return usuarios.findByGrupos_NomeGrupoOrderById(NomeGrupo.LEITOR).stream()
        .filter(this::ehMembro).map(MembroResponse::de).toList();
  }

  @Transactional(readOnly = true)
  public MembroResponse consultar(Long usuarioId, Long membroId) {
    acesso.autorizarEquipe(usuarioId);
    return usuarios.findById(membroId).filter(this::ehMembro).map(MembroResponse::de)
        .orElseThrow(() -> membroNaoEncontrado(membroId));
  }

  @Transactional
  public MembroResponse atualizar(Long usuarioId, Long membroId, MembroAtualizarRequest request) {
    acesso.autorizarEquipe(usuarioId);
    Usuario membro = buscarParaAtualizacao(membroId);
    if (request.nome() != null) {
      membro.setNome(request.nome());
    }
    if (request.tipoUsuario() != null) {
      membro.setTipoUsuario(request.tipoUsuario());
    }
    if (request.matricula() != null) {
      membro.setMatricula(request.matricula());
    }
    if (request.email() != null) {
      membro.setEmail(request.email());
    }
    if (request.situacao() != null) {
      membro.setSituacao(request.situacao());
    }
    return MembroResponse.de(membro);
  }

  @Transactional
  public void desativar(Long usuarioId, Long membroId) {
    acesso.autorizarEquipe(usuarioId);
    buscarParaAtualizacao(membroId).setSituacao(SituacaoCadastro.INATIVO);
  }

  private Usuario buscarParaAtualizacao(Long membroId) {
    return usuarios.buscarParaAtualizacao(membroId).filter(this::ehMembro)
        .orElseThrow(() -> membroNaoEncontrado(membroId));
  }

  private boolean ehMembro(Usuario usuario) {
    return !usuario.podeAdministrarBiblioteca()
        && usuario.getGrupos().stream().anyMatch(grupo -> grupo.getNomeGrupo() == NomeGrupo.LEITOR);
  }

  private RecursoNaoEncontradoException membroNaoEncontrado(Long membroId) {
    return new RecursoNaoEncontradoException("Membro com ID " + membroId + " não encontrado.");
  }
}
