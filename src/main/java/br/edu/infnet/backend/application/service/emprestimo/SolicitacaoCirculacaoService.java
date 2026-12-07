package br.edu.infnet.backend.application.service.emprestimo;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.dto.emprestimo.DecisaoSolicitacaoRequest.Decisao;
import br.edu.infnet.backend.application.dto.emprestimo.DevolucaoRequest;
import br.edu.infnet.backend.application.dto.emprestimo.EmprestimoRequest;
import br.edu.infnet.backend.application.dto.emprestimo.EmprestimoResponse;
import br.edu.infnet.backend.application.dto.emprestimo.SolicitacaoCirculacaoResponse;
import br.edu.infnet.backend.application.service.AcessoBiblioteca;
import br.edu.infnet.backend.domain.entity.Emprestimo;
import br.edu.infnet.backend.domain.entity.SolicitacaoCirculacao;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.repository.EmprestimoRepository;
import br.edu.infnet.backend.domain.repository.ExemplarRepository;
import br.edu.infnet.backend.domain.repository.SolicitacaoCirculacaoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SolicitacaoCirculacaoService {
  private final AcessoBiblioteca acessoBiblioteca;
  private final SolicitacaoCirculacaoRepository solicitacaoRepository;
  private final ExemplarRepository exemplarRepository;
  private final EmprestimoRepository emprestimoRepository;
  private final FazerEmprestimoService fazerEmprestimoService;
  private final DevolverEmprestimoService devolverEmprestimoService;

  @Transactional
  public SolicitacaoCirculacaoResponse solicitarEmprestimo(Long usuarioId, EmprestimoRequest request) {
    Usuario solicitante = acessoBiblioteca.buscarUsuarioAutenticado(usuarioId);
    Usuario membro = acessoBiblioteca.buscarMembroEmNomeDe(solicitante, request.getMembroId());
    AcessoBiblioteca.exigirCadastroValido(membro);
    Long exemplarId = request.getExemplarId();
    if (!exemplarRepository.existsById(exemplarId)) {
      throw new RecursoNaoEncontradoException("Exemplar com ID " + exemplarId + " não encontrado.");
    }
    SolicitacaoCirculacao solicitacao = SolicitacaoCirculacao.paraEmprestimo(membro.getId(), exemplarId);
    return SolicitacaoCirculacaoResponse.de(solicitacaoRepository.save(solicitacao), null);
  }

  @Transactional
  public SolicitacaoCirculacaoResponse solicitarDevolucao(Long usuarioId, DevolucaoRequest request) {
    Usuario solicitante = acessoBiblioteca.buscarUsuarioAutenticado(usuarioId);
    Usuario membro = acessoBiblioteca.buscarMembroEmNomeDe(solicitante, request.getMembroId());
    Long emprestimoId = request.getEmprestimoId();
    Emprestimo emprestimo = emprestimoRepository.buscarParaAtualizacao(emprestimoId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo com ID " + emprestimoId + " não encontrado."));
    AcessoBiblioteca.exigirTitular(membro.getId(), emprestimo.getUsuario().getId());
    emprestimo.exigirAtivo();
    SolicitacaoCirculacao solicitacao = SolicitacaoCirculacao.paraDevolucao(membro.getId(), emprestimoId);
    return SolicitacaoCirculacaoResponse.de(solicitacaoRepository.save(solicitacao), null);
  }

  @Transactional(readOnly = true)
  public List<SolicitacaoCirculacaoResponse> listar(Long usuarioId) {
    Usuario usuario = acessoBiblioteca.buscarUsuarioAutenticado(usuarioId);
    List<SolicitacaoCirculacao> solicitacoes = usuario.podeAdministrarBiblioteca()
        ? solicitacaoRepository.findAllByOrderByIdDesc()
        : solicitacaoRepository.findByMembroIdOrderByIdDesc(usuarioId);
    return solicitacoes.stream().map(solicitacao -> SolicitacaoCirculacaoResponse.de(solicitacao, null)).toList();
  }

  @Transactional
  public SolicitacaoCirculacaoResponse decidir(Long usuarioId, Long solicitacaoId, Decisao decisao) {
    acessoBiblioteca.autorizarEquipe(usuarioId);
    SolicitacaoCirculacao solicitacao = solicitacaoRepository.buscarParaAtualizacao(solicitacaoId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação com ID " + solicitacaoId + " não encontrada."));
    solicitacao.exigirPendente();

    if (decisao == Decisao.RECUSAR) {
      solicitacao.recusar();
      return SolicitacaoCirculacaoResponse.de(solicitacao, null);
    }
    Emprestimo emprestimo = switch (solicitacao.getTipo()) {
      case EMPRESTIMO -> fazerEmprestimoService.fazerEmprestimo(solicitacao.getExemplarId(), solicitacao.getMembroId());
      case DEVOLUCAO -> devolverEmprestimoService.devolverEmprestimo(solicitacao.getEmprestimoId(),
          solicitacao.getMembroId());
    };
    solicitacao.aprovar(emprestimo.getId());
    return SolicitacaoCirculacaoResponse.de(solicitacao, EmprestimoResponse.de(emprestimo));
  }
}
