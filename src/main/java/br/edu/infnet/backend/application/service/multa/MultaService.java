package br.edu.infnet.backend.application.service.multa;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.dto.multa.MultaResponse;
import br.edu.infnet.backend.application.dto.multa.MultaResponse.Situacao;
import br.edu.infnet.backend.application.service.AcessoBiblioteca;
import br.edu.infnet.backend.domain.entity.Multa;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.repository.MultaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MultaService {
  private final MultaRepository multas;
  private final AcessoBiblioteca acesso;

  @Transactional(readOnly = true)
  public List<MultaResponse> listar(Long usuarioId, Long membroId, Situacao situacao) {
    acesso.autorizarEquipe(usuarioId);
    Boolean paga = situacao == null ? null : situacao == Situacao.PAGA;
    return multas.listar(membroId, paga).stream().map(MultaResponse::de).toList();
  }

  @Transactional
  public MultaResponse quitar(Long usuarioId, Long multaId) {
    acesso.autorizarEquipe(usuarioId);
    Multa multa = multas.buscarParaAtualizacao(multaId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Multa com ID " + multaId + " não encontrada."));
    multa.quitar();
    return MultaResponse.de(multa);
  }
}
