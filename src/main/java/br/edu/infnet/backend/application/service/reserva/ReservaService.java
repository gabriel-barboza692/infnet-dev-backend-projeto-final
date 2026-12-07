package br.edu.infnet.backend.application.service.reserva;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.dto.reserva.ReservaAtualizarRequest.Acao;
import br.edu.infnet.backend.application.dto.reserva.ReservaCriarRequest;
import br.edu.infnet.backend.application.dto.reserva.ReservaResponse;
import br.edu.infnet.backend.application.service.AcessoBiblioteca;
import br.edu.infnet.backend.domain.entity.Livro;
import br.edu.infnet.backend.domain.entity.Reserva;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.enums.SituacaoReserva;
import br.edu.infnet.backend.domain.exception.ConflitoDeRecursoException;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.repository.EmprestimoRepository;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import br.edu.infnet.backend.domain.repository.ReservaRepository;
import br.edu.infnet.backend.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservaService {
  private final ReservaRepository reservas;
  private final LivroRepository livros;
  private final UserRepository usuarios;
  private final EmprestimoRepository emprestimos;
  private final AcessoBiblioteca acesso;
  private final Clock relogioDaBiblioteca;

  @Transactional
  public ReservaResponse criar(Long usuarioId, ReservaCriarRequest request) {
    Long membroId = request.membroId() == null ? usuarioId : request.membroId();
    if (!membroId.equals(usuarioId)) {
      acesso.autorizarEquipe(usuarioId);
    }
    Usuario membro = usuarios.buscarParaAtualizacao(membroId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Membro com ID " + membroId + " não encontrado."));
    AcessoBiblioteca.exigirCadastroValido(membro);

    Long livroId = request.livroId();
    Livro livro = livros.buscarParaAtualizacao(livroId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Livro com ID " + livroId + " não encontrado."));
    if (!emprestimos.existsByExemplar_Livro_IdAndDataEfetivaDeDevolucaoIsNull(livroId)) {
      throw new ConflitoDeRecursoException("É necessário haver pelo menos um exemplar do livro emprestado.");
    }
    if (reservas.existsByUsuario_IdAndLivro_IdAndSituacao(membro.getId(), livroId, SituacaoReserva.ATIVA)) {
      throw new ConflitoDeRecursoException("O membro já tem uma reserva ativa para este livro.");
    }
    return ReservaResponse.de(reservas.save(new Reserva(LocalDate.now(relogioDaBiblioteca), livro, membro)));
  }

  @Transactional(readOnly = true)
  public List<ReservaResponse> listar(Long usuarioId) {
    Usuario usuario = acesso.buscarUsuarioAutenticado(usuarioId);
    List<Reserva> resultado = usuario.podeAdministrarBiblioteca()
        ? reservas.findAllByOrderByIdDesc()
        : reservas.findByUsuario_IdOrderByIdDesc(usuarioId);
    return resultado.stream().map(ReservaResponse::de).toList();
  }

  @Transactional
  public ReservaResponse atualizar(Long usuarioId, Long reservaId, Acao acao) {
    Usuario usuario = acesso.buscarUsuarioAutenticado(usuarioId);
    if (acao == Acao.ATENDIDA) {
      AcessoBiblioteca.exigirEquipe(usuario);
    }
    Reserva reserva = reservas.buscarParaAtualizacao(reservaId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva com ID " + reservaId + " não encontrada."));
    if (!usuario.podeAdministrarBiblioteca()) {
      AcessoBiblioteca.exigirTitular(usuarioId, reserva.getUsuario().getId());
    }
    switch (acao) {
      case CANCELADA -> reserva.cancelar();
      case ATENDIDA -> reserva.registrarAtendimento();
    }
    return ReservaResponse.de(reserva);
  }
}
