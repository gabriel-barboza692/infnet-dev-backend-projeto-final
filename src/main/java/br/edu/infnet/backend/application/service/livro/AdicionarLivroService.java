package br.edu.infnet.backend.application.service.livro;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.dto.livro.LivroCreateRequest;
import br.edu.infnet.backend.application.dto.livro.LivroResponse;
import br.edu.infnet.backend.domain.entity.Livro;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.exception.UsuarioNaoPodeAlterarRecursoException;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import br.edu.infnet.backend.domain.repository.UserRepository;
import br.edu.infnet.backend.domain.vo.AutorVO;
import br.edu.infnet.backend.domain.vo.ISBNVO;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AdicionarLivroService {
  private final LivroRepository livroRepository;
  private final UserRepository userRepository;

  @Transactional
  public LivroResponse adicionar(Long usuarioId, LivroCreateRequest request) {
    podeAdicionarLivro(usuarioId);
    ISBNVO isbn = new ISBNVO(request.getIsbn());
    AutorVO autorVO = new AutorVO(request.getAutor());
    Livro livro = new Livro(request.getTitulo(), isbn, autorVO);
    Livro savedLivro = livroRepository.save(livro);
    LivroResponse livroResponse = new LivroResponse(savedLivro.getId(), savedLivro.getTitulo(),
        savedLivro.getAutor().nome(), savedLivro.getIsbn().value());
    return livroResponse;
  }

  private void podeAdicionarLivro(Long usuarioId) {
    Usuario usuario = userRepository.findById(usuarioId).orElseThrow(() -> new RecursoNaoEncontradoException(
        "Usuario com id: " + usuarioId + " não encontrado"));
    if (!Livro.podeAlterarLivro(usuario)) {
      throw new UsuarioNaoPodeAlterarRecursoException("Usuário não possui permissão para criar um novo livro");
    }
  }

}
