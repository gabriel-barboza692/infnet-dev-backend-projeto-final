package br.edu.infnet.backend.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import br.edu.infnet.backend.application.service.livro.AdicionarLivroService;
import br.edu.infnet.backend.application.service.livro.AtualizarLivroService;
import br.edu.infnet.backend.application.service.livro.RemoverLivroService;
import br.edu.infnet.backend.config.AuthService;
import br.edu.infnet.backend.config.SecurityConfig;
import br.edu.infnet.backend.config.SecurityExceptionHandler;
import br.edu.infnet.backend.config.SecurityFilter;
import br.edu.infnet.backend.config.TokenService;
import br.edu.infnet.backend.domain.entity.Grupo;
import br.edu.infnet.backend.domain.entity.Livro;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.enums.NomeGrupo;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import br.edu.infnet.backend.domain.repository.UserRepository;
import br.edu.infnet.backend.presentation.exception.GlobalExceptionHandler;
import jakarta.servlet.Filter;

@SpringJUnitWebConfig(LivroFlowTest.TestConfig.class)
@TestPropertySource(properties = "biblioteca.flix.security.secret=livro-flow-test-secret")
class LivroFlowTest {
  @Configuration
  @EnableWebMvc
  @Import({ SecurityConfig.class, SecurityFilter.class, TokenService.class, AuthService.class,
      SecurityExceptionHandler.class, GlobalExceptionHandler.class, LivroController.class,
      AdicionarLivroService.class, AtualizarLivroService.class, RemoverLivroService.class })
  static class TestConfig {
    @Bean
    UserRepository userRepository() {
      return mock(UserRepository.class);
    }

    @Bean
    LivroRepository livroRepository() {
      return mock(LivroRepository.class);
    }
  }

  private static final String LIVRO_JSON = """
      {"titulo":"Dom Casmurro","autor":"Machado de Assis","isbn":"9788535914849"}
      """;

  @Autowired
  private WebApplicationContext context;
  @Autowired
  @Qualifier("springSecurityFilterChain")
  private Filter securityFilterChain;
  @Autowired
  private UserRepository userRepository;
  @Autowired
  private LivroRepository livroRepository;
  @Autowired
  private TokenService tokenService;

  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    reset(userRepository, livroRepository);
    mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilterChain).build();
  }

  @ParameterizedTest
  @ValueSource(strings = { "POST", "PUT", "DELETE" })
  void mutacoesExigemTokenValido(String metodo) throws Exception {
    mvc.perform(requisicao(metodo, LIVRO_JSON)).andExpect(status().isUnauthorized());
    mvc.perform(requisicao(metodo, LIVRO_JSON).header("Authorization", "Bearer invalido"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(userRepository, livroRepository);
  }

  @ParameterizedTest
  @ValueSource(strings = { "POST", "PUT", "DELETE" })
  void leitorNaoPodeUsarIdentidadeEnviadaNoBody(String metodo) throws Exception {
    String token = tokenPara(NomeGrupo.LEITOR);
    String body = LIVRO_JSON.replace("{", "{\"usuarioId\":999,");

    mvc.perform(requisicao(metodo, body).header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403));

    verify(userRepository).findById(7L);
    verify(userRepository, never()).findById(999L);
    verifyNoInteractions(livroRepository);
  }

  @ParameterizedTest
  @ValueSource(strings = { "ADMINISTRADOR", "BIBLIOTECARIO" })
  void criaLivroSemUsuarioIdNoBody(String grupo) throws Exception {
    String token = tokenPara(NomeGrupo.valueOf(grupo));
    when(livroRepository.save(any(Livro.class))).thenAnswer(invocation -> {
      Livro livro = invocation.getArgument(0);
      livro.setId(10L);
      return livro;
    });

    mvc.perform(requisicao("POST", LIVRO_JSON).header("Authorization", "Bearer " + token))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(10))
        .andExpect(jsonPath("$.titulo").value("Dom Casmurro"))
        .andExpect(jsonPath("$.autor").value("Machado de Assis"))
        .andExpect(jsonPath("$.isbn").value("9788535914849"));
    verify(userRepository).findById(7L);
    verify(livroRepository).save(any(Livro.class));
  }

  @ParameterizedTest
  @ValueSource(strings = { "PUT", "DELETE" })
  void usaIdDaUrlEUsuarioDoToken(String metodo) throws Exception {
    String token = tokenPara(NomeGrupo.BIBLIOTECARIO);
    Livro livro = new Livro("Titulo antigo", "9788535914849", "Autor antigo");
    livro.setId(10L);
    when(livroRepository.findById(10L)).thenReturn(Optional.of(livro));

    var resultado = mvc.perform(requisicao(metodo, LIVRO_JSON).header("Authorization", "Bearer " + token));
    if (metodo.equals("PUT")) {
      resultado.andExpect(status().isOk())
          .andExpect(jsonPath("$.id").value(10))
          .andExpect(jsonPath("$.titulo").value("Dom Casmurro"))
          .andExpect(jsonPath("$.autor").value("Machado de Assis"))
          .andExpect(jsonPath("$.isbn").value("9788535914849"));
      verify(livroRepository).save(livro);
    } else {
      resultado.andExpect(status().isNoContent());
      verify(livroRepository).delete(livro);
    }
    verify(userRepository).findById(7L);
    verify(livroRepository).findById(10L);
  }

  @ParameterizedTest
  @ValueSource(strings = { "POST", "PUT" })
  void corpoIncompletoRetorna400(String metodo) throws Exception {
    String token = tokenPara(NomeGrupo.BIBLIOTECARIO);
    mvc.perform(requisicao(metodo, "{\"titulo\":\"Dom Casmurro\"}")
        .header("Authorization", "Bearer " + token))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(livroRepository);
  }

  @ParameterizedTest
  @ValueSource(strings = { "PUT", "DELETE" })
  void livroInexistenteRetorna404(String metodo) throws Exception {
    String token = tokenPara(NomeGrupo.BIBLIOTECARIO);
    when(livroRepository.findById(10L)).thenReturn(Optional.empty());
    mvc.perform(requisicao(metodo, LIVRO_JSON).header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
    verify(livroRepository, never()).save(any(Livro.class));
    verify(livroRepository, never()).delete(any(Livro.class));
  }

  @ParameterizedTest
  @ValueSource(strings = { "POST", "PUT" })
  void isbnDuplicadoRetorna409(String metodo) throws Exception {
    String token = tokenPara(NomeGrupo.BIBLIOTECARIO);
    Livro livro = new Livro("Titulo antigo", "9788535914849", "Autor antigo");
    livro.setId(10L);
    when(livroRepository.findById(10L)).thenReturn(Optional.of(livro));
    when(livroRepository.save(any(Livro.class))).thenThrow(new DataIntegrityViolationException(
        "Erro ao salvar livro", new org.hibernate.exception.ConstraintViolationException(
            "Dados internos do livro", new SQLException("Dados internos do livro", "23505"), "unique_livro_isbn")));

    mvc.perform(requisicao(metodo, LIVRO_JSON).header("Authorization", "Bearer " + token))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.title").value("Valor já cadastrado"))
        .andExpect(jsonPath("$.detail").value("Já existe um registro com um dos valores únicos informados."));
  }

  private String tokenPara(NomeGrupo nomeGrupo) {
    Grupo grupo = Grupo.builder().id(1L).nomeGrupo(nomeGrupo).build();
    Usuario usuario = Usuario.builder().id(7L).email("usuario@example.com").grupos(Set.of(grupo)).build();
    when(userRepository.findById(7L)).thenReturn(Optional.of(usuario));
    when(userRepository.buscarSituacao(7L)).thenReturn(Optional.of(usuario.getSituacao()));
    return tokenService.generateToken(usuario);
  }

  @ParameterizedTest
  @MethodSource("dadosInvalidos")
  void dtosValidamAutorEIsbnAntesDePersistir(String metodo, String campo, String valorJson) throws Exception {
    String token = tokenPara(NomeGrupo.BIBLIOTECARIO);
    String valorOriginal = campo.equals("autor") ? "\"Machado de Assis\"" : "\"9788535914849\"";
    String body = LIVRO_JSON.replace("\"" + campo + "\":" + valorOriginal,
        "\"" + campo + "\":" + valorJson);

    mvc.perform(requisicao(metodo, body).header("Authorization", "Bearer " + token))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[?(@.field == '" + campo + "')]").isNotEmpty());
    verify(userRepository, never()).findById(7L);
    verifyNoInteractions(livroRepository);
  }

  static Stream<Arguments> dadosInvalidos() {
    return Stream.of("POST", "PUT").flatMap(metodo -> Stream.of(
        new String[] { "autor", "null" },
        new String[] { "autor", "\"\"" },
        new String[] { "autor", "\"     \"" },
        new String[] { "isbn", "null" },
        new String[] { "isbn", "\"\"" },
        new String[] { "isbn", "\"             \"" },
        new String[] { "isbn", "\"978853591484A\"" },
        new String[] { "isbn", "\"978853591484\"" },
        new String[] { "isbn", "\"97885359148499\"" },
        new String[] { "isbn", "\"97885359 4849\"" })
        .map(dado -> Arguments.of(metodo, dado[0], dado[1])));
  }

  private MockHttpServletRequestBuilder requisicao(String metodo, String body) {
    return switch (metodo) {
      case "POST" -> post("/api/livros").contentType(MediaType.APPLICATION_JSON).content(body);
      case "PUT" -> put("/api/livros/10").contentType(MediaType.APPLICATION_JSON).content(body);
      case "DELETE" -> delete("/api/livros/10").contentType(MediaType.APPLICATION_JSON).content(body);
      default -> throw new IllegalArgumentException("Método não suportado: " + metodo);
    };
  }
}
