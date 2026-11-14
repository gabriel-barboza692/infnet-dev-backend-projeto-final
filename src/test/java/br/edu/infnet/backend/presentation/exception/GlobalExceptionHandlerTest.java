package br.edu.infnet.backend.presentation.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.BatchUpdateException;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import br.edu.infnet.backend.domain.exception.DomainException;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.exception.ValorDuplicadoException;

class GlobalExceptionHandlerTest {
  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    mvc = MockMvcBuilders.standaloneSetup(new ErrorController())
        .setControllerAdvice(new GlobalExceptionHandler()).build();
  }

  @Test
  void regraDeDominioRetorna422() throws Exception {
    mvc.perform(get("/domain"))
        .andExpect(status().is(422))
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.detail").value("Regra de domínio violada"))
        .andExpect(jsonPath("$.instance").value("/domain"));
  }

  @Test
  void recursoNaoEncontradoRetorna404() throws Exception {
    mvc.perform(get("/missing"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.detail").value("Livro não encontrado"));
  }

  @Test
  void erroInesperadoNaoExpoeDetalhesInternos() throws Exception {
    mvc.perform(get("/unexpected"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.detail").value("Não foi possível processar a requisição. Tente novamente mais tarde."))
        .andExpect(jsonPath("$.stackTrace").doesNotExist());
  }

  @Test
  void preservaStatusDosErrosHttpDoSpring() throws Exception {
    mvc.perform(post("/domain"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(jsonPath("$.status").value(405));
  }

  @ParameterizedTest
  @ValueSource(strings = { "/unique", "/unique-batch", "/duplicate-key", "/duplicate-value" })
  void duplicidadeRetorna409SemExporDetalhesDoBanco(String path) throws Exception {
    mvc.perform(get(path))
        .andExpect(status().isConflict())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.title").value("Valor já cadastrado"))
        .andExpect(jsonPath("$.detail").value("Já existe um registro com um dos valores únicos informados."))
        .andExpect(jsonPath("$.instance").value(path))
        .andExpect(jsonPath("$.stackTrace").doesNotExist());
  }

  @ParameterizedTest
  @ValueSource(strings = { "23503", "23502", "23514", "08006" })
  void outrasFalhasDeIntegridadeNaoSaoClassificadasComoDuplicidade(String sqlState) throws Exception {
    mvc.perform(get("/integrity/" + sqlState))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.detail").value("Não foi possível processar a requisição. Tente novamente mais tarde."));
  }

  @RestController
  static class ErrorController {
    @GetMapping("/unique")
    public void unique() {
      throw new DataIntegrityViolationException("SQL interno",
          new RuntimeException(new SQLException("ISBN e constraint internos", "23505")));
    }

    @GetMapping("/unique-batch")
    public void uniqueBatch() {
      BatchUpdateException batch = new BatchUpdateException();
      batch.setNextException(new SQLException("Detalhes internos do lote", "23505"));
      throw new DataIntegrityViolationException("Falha em lote", batch);
    }

    @GetMapping("/duplicate-key")
    public void duplicateKey() {
      throw new DuplicateKeyException("Constraint interna");
    }

    @GetMapping("/duplicate-value")
    public void duplicateValue() {
      throw new ValorDuplicadoException(new SQLException("Detalhes internos", "23505"));
    }

    @GetMapping("/integrity/{sqlState}")
    public void integrity(@PathVariable String sqlState) {
      throw new DataIntegrityViolationException("SQL interno", new SQLException("Detalhes internos", sqlState));
    }

    @GetMapping("/domain")
    public void domain() {
      throw new DomainException("Regra de domínio violada");
    }

    @GetMapping("/missing")
    public void missing() {
      throw new RecursoNaoEncontradoException("Livro não encontrado");
    }

    @GetMapping("/unexpected")
    public void unexpected() {
      throw new IllegalStateException("Detalhes internos que não devem sair na resposta");
    }
  }
}
