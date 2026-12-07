package br.edu.infnet.backend.presentation.controller;

import static com.jayway.jsonpath.JsonPath.read;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.edu.infnet.backend.config.TokenService;
import br.edu.infnet.backend.domain.entity.Emprestimo;
import br.edu.infnet.backend.domain.entity.Exemplar;
import br.edu.infnet.backend.domain.entity.Livro;
import br.edu.infnet.backend.domain.entity.Multa;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.enums.EstadoDeConservacaoExemplar;
import br.edu.infnet.backend.domain.enums.NomeGrupo;
import br.edu.infnet.backend.domain.enums.SituacaoCadastro;
import br.edu.infnet.backend.domain.enums.TipoUsuario;
import br.edu.infnet.backend.domain.repository.EmprestimoRepository;
import br.edu.infnet.backend.domain.repository.ExemplarRepository;
import br.edu.infnet.backend.domain.repository.GrupoRepository;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import br.edu.infnet.backend.domain.repository.MultaRepository;
import br.edu.infnet.backend.domain.repository.SolicitacaoCirculacaoRepository;
import br.edu.infnet.backend.domain.repository.UserRepository;

@SpringBootTest(properties = {"biblioteca.circulacao.multa-por-dia=7.50", "spring.jpa.open-in-view=false"})
@AutoConfigureMockMvc
class EmprestimoFlowTest {
  private static final String SCHEMA = "circulacao_teste_" + UUID.randomUUID().toString().replace("-", "");
  private static final LocalDate HOJE = LocalDate.of(2026, 8, 11);
  private static final AtomicLong ISBN = new AtomicLong(9780000000000L);

  @TestConfiguration(proxyBeanMethods = false)
  static class RelogioConfig {
    @Bean
    @Primary
    Clock relogioFixo() {
      return Clock.fixed(Instant.parse("2026-08-12T01:30:00Z"), ZoneId.of("America/Sao_Paulo"));
    }
  }

  @Autowired private MockMvc mvc;
  @Autowired private TokenService tokenService;
  @Autowired private UserRepository usuarios;
  @Autowired private GrupoRepository grupos;
  @Autowired private LivroRepository livros;
  @Autowired private ExemplarRepository exemplares;
  @Autowired private EmprestimoRepository emprestimos;
  @Autowired private MultaRepository multas;
  @Autowired private SolicitacaoCirculacaoRepository solicitacoes;

  private Usuario leitor;
  private Usuario bibliotecario;

  @DynamicPropertySource
  static void configurarSchema(DynamicPropertyRegistry registry) {
    registry.add("spring.flyway.default-schema", () -> SCHEMA);
    registry.add("spring.jpa.properties.hibernate.default_schema", () -> SCHEMA);
  }

  @BeforeAll
  static void separarFaixasDeIds(@Autowired JdbcTemplate jdbc) {
    jdbc.execute("ALTER SEQUENCE " + SCHEMA + ".exemplar_id_seq RESTART WITH 1000");
    jdbc.execute("ALTER SEQUENCE " + SCHEMA + ".emprestimo_id_seq RESTART WITH 2000");
  }

  @AfterAll
  static void removerSchemaDeTeste(@Autowired JdbcTemplate jdbc) {
    jdbc.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
  }

  @BeforeEach
  void prepararUsuarios() {
    leitor = usuario(NomeGrupo.LEITOR);
    bibliotecario = usuario(NomeGrupo.BIBLIOTECARIO);
  }

  @Test
  void titularSolicitaEquipeDecideEHistoricoRespeitaTitularidade() throws Exception {
    Long exemplarId = exemplar().getId();
    Usuario outroLeitor = usuario(NomeGrupo.LEITOR);

    mvc.perform(get("/api/emprestimos")).andExpect(status().isUnauthorized());
    enviar(leitor, "/api/solicitacoes/emprestimos", "{}").andExpect(status().isBadRequest());
    enviar(leitor, "/api/solicitacoes/emprestimos",
        "{\"exemplarId\":%d,\"membroId\":%d}".formatted(exemplarId, outroLeitor.getId())).andExpect(status().isForbidden());

    long solicitacaoId = solicitarEmprestimo(leitor, exemplarId);
    assertThat(emprestimos.exemplarEstaEmprestado(exemplarId)).isFalse();
    decidir(leitor, solicitacaoId, "\"APROVAR\"").andExpect(status().isForbidden());
    decidir(bibliotecario, solicitacaoId, "0").andExpect(status().isBadRequest());
    mvc.perform(autenticar(get("/api/solicitacoes"), outroLeitor))
        .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));

    var resultado = decidir(bibliotecario, solicitacaoId, "\"APROVAR\"").andExpect(status().isOk())
        .andExpect(jsonPath("$.situacao").value("APROVADA"))
        .andExpect(jsonPath("$.emprestimo.exemplarId").value(exemplarId))
        .andExpect(jsonPath("$.emprestimo.dataDeRetirada").value(HOJE.toString()))
        .andExpect(jsonPath("$.emprestimo.prazoDeDevolucao").value(HOJE.plusDays(14).toString()));
    long emprestimoId = lerId(resultado, "$.emprestimo.emprestimoId");
    assertThat(emprestimoId).isNotIn(exemplarId, leitor.getId());

    mvc.perform(autenticar(get("/api/emprestimos"), leitor))
        .andExpect(status().isOk()).andExpect(jsonPath("$[0].emprestimoId").value(emprestimoId));
    mvc.perform(autenticar(get("/api/emprestimos/{id}", emprestimoId), outroLeitor))
        .andExpect(status().isForbidden());
    enviar(outroLeitor, "/api/solicitacoes/devolucoes", "{\"emprestimoId\":%d}".formatted(emprestimoId))
        .andExpect(status().isForbidden());
    enviar(leitor, "/api/solicitacoes/devolucoes", "{\"emprestimoId\":%d}".formatted(exemplarId))
        .andExpect(status().isNotFound());
    decidir(bibliotecario, solicitacaoId, "\"RECUSAR\"").andExpect(status().isConflict());
  }

  @ParameterizedTest
  @ValueSource(ints = {-2, 0, 2})
  void devolveNaDataLocalEAplicaTarifaApenasAosDiasDeAtraso(int diasAteOPrazo) throws Exception {
    Emprestimo emprestimo = emprestimoAtivo(leitor, exemplar(), HOJE.plusDays(diasAteOPrazo));
    long solicitacaoId = solicitarDevolucao(leitor, emprestimo.getId());
    decidir(bibliotecario, solicitacaoId, "\"APROVAR\"").andExpect(status().isOk())
        .andExpect(jsonPath("$.emprestimo.situacao").value("DEVOLVIDO"))
        .andExpect(jsonPath("$.emprestimo.dataEfetivaDeDevolucao").value(HOJE.toString()));
    decidir(bibliotecario, solicitacaoId, "\"APROVAR\"").andExpect(status().isConflict());
    assertThat(emprestimos.exemplarEstaEmprestado(emprestimo.getExemplar().getId())).isFalse();

    List<Multa> multasDoEmprestimo = multasDo(emprestimo.getId());
    if (diasAteOPrazo < 0) {
      assertThat(multasDoEmprestimo).singleElement().satisfies(multa -> {
        assertThat(multa.getUsuario().getId()).isEqualTo(leitor.getId());
        assertThat(multa.getPago()).isFalse();
        assertThat(multa.getValorPago()).isEqualByComparingTo("15.00");
      });
    } else {
      assertThat(multasDoEmprestimo).isEmpty();
    }
  }

  @Test
  void revalidaCadastroEEstadoDoExemplarNaAprovacao() throws Exception {
    Exemplar exemplar = exemplar();
    long solicitacaoId = solicitarEmprestimo(leitor, exemplar.getId());

    leitor.setSituacao(SituacaoCadastro.PENDENTE);
    usuarios.save(leitor);
    decidir(bibliotecario, solicitacaoId, "\"APROVAR\"").andExpect(status().isForbidden());

    leitor.setSituacao(SituacaoCadastro.ATIVO);
    usuarios.save(leitor);
    exemplar.setBloqueadoParaUso(true);
    exemplares.save(exemplar);
    decidir(bibliotecario, solicitacaoId, "\"APROVAR\"").andExpect(status().isConflict());

    exemplar.setBloqueadoParaUso(false);
    exemplar.setEstadoDeConservacaoExemplar(EstadoDeConservacaoExemplar.RUIM);
    exemplares.save(exemplar);
    decidir(bibliotecario, solicitacaoId, "\"APROVAR\"").andExpect(status().isConflict());
    decidir(bibliotecario, solicitacaoId, "\"RECUSAR\"").andExpect(status().isOk())
        .andExpect(jsonPath("$.situacao").value("RECUSADA"));
    assertThat(emprestimos.exemplarEstaEmprestado(exemplar.getId())).isFalse();
  }

  @Test
  void apenasUmaAprovacaoConcorrenteParaOMesmoExemplar() throws Exception {
    Long exemplarId = exemplar().getId();
    long primeira = solicitarEmprestimo(leitor, exemplarId);
    long segunda = solicitarEmprestimo(usuario(NomeGrupo.LEITOR), exemplarId);
    assertThat(aprovarEmParalelo(primeira, segunda)).containsExactlyInAnyOrder(200, 409);
  }

  @Test
  void aprovacoesConcorrentesRespeitamLimiteDoMembro() throws Exception {
    emprestimoAtivo(leitor, exemplar(), HOJE);
    emprestimoAtivo(leitor, exemplar(), HOJE);
    long primeira = solicitarEmprestimo(leitor, exemplar().getId());
    long segunda = solicitarEmprestimo(leitor, exemplar().getId());

    assertThat(aprovarEmParalelo(primeira, segunda)).containsExactlyInAnyOrder(200, 409);
    assertThat(emprestimos.countByUsuario_IdAndDataEfetivaDeDevolucaoIsNull(leitor.getId())).isEqualTo(3);
  }

  @Test
  void devolucoesConcorrentesEncerramEmprestimoUmaVez() throws Exception {
    Emprestimo emprestimo = emprestimoAtivo(leitor, exemplar(), HOJE.minusDays(2));
    long primeira = solicitarDevolucao(leitor, emprestimo.getId());

    leitor.setSituacao(SituacaoCadastro.INATIVO);
    usuarios.save(leitor);
    long segunda = lerId(enviar(bibliotecario, "/api/solicitacoes/devolucoes",
        "{\"emprestimoId\":%d,\"membroId\":%d}".formatted(emprestimo.getId(), leitor.getId()))
        .andExpect(status().isCreated()), "$.id");

    assertThat(aprovarEmParalelo(primeira, segunda)).containsExactlyInAnyOrder(200, 409);
    assertThat(multasDo(emprestimo.getId())).hasSize(1);
    assertThat(emprestimos.findById(emprestimo.getId()).orElseThrow().getDataEfetivaDeDevolucao()).isEqualTo(HOJE);
  }

  @Test
  void falhaAoGravarMultaPreservaEmprestimoAtivoESolicitacaoPendente() throws Exception {
    Emprestimo emprestimo = emprestimoAtivo(leitor, exemplar(), HOJE.minusDays(2));
    multas.save(new Multa(false, new BigDecimal("15.00"), leitor, emprestimo));
    long solicitacaoId = solicitarDevolucao(leitor, emprestimo.getId());

    decidir(bibliotecario, solicitacaoId, "\"APROVAR\"").andExpect(status().isConflict());

    assertThat(emprestimos.findById(emprestimo.getId()).orElseThrow().ativo()).isTrue();
    assertThat(solicitacoes.findById(solicitacaoId).orElseThrow().getSituacao().name()).isEqualTo("PENDENTE");
    assertThat(multasDo(emprestimo.getId())).hasSize(1);
  }

  private List<Integer> aprovarEmParalelo(long primeira, long segunda) throws Exception {
    var inicio = new CyclicBarrier(2);
    try (var executor = Executors.newFixedThreadPool(2)) {
      var respostas = List.of(primeira, segunda).stream().map(id -> executor.submit(() -> {
        inicio.await(5, TimeUnit.SECONDS);
        return decidir(bibliotecario, id, "\"APROVAR\"").andReturn().getResponse().getStatus();
      })).toList();
      return List.of(respostas.get(0).get(10, TimeUnit.SECONDS), respostas.get(1).get(10, TimeUnit.SECONDS));
    }
  }

  @Test
  void administraExemplaresEConsultaDisponibilidadeMantendoHistorico() throws Exception {
    Exemplar original = exemplar();
    Long livroId = original.getLivro().getId();
    String rota = "/api/livros/" + livroId + "/exemplares";
    String novo = """
        {"codigoDePatrimonio":"%s","estadoDeConservacao":"REGULAR"}
        """.formatted(UUID.randomUUID());
    enviar(leitor, rota, novo).andExpect(status().isForbidden());
    long novoId = lerId(enviar(bibliotecario, rota, novo).andExpect(status().isCreated()), "$.id");
    enviar(bibliotecario, rota, novo).andExpect(status().isConflict());
    mvc.perform(autenticar(get(rota), leitor))
        .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    mvc.perform(autenticar(get("/api/exemplares/{id}", novoId), leitor))
        .andExpect(status().isOk()).andExpect(jsonPath("$.livroId").value(livroId));

    mvc.perform(autenticar(get("/api/livros/{id}/disponibilidade", livroId), leitor))
        .andExpect(status().isOk()).andExpect(jsonPath("$.disponiveis").value(2));
    emprestimoAtivo(leitor, original, HOJE.plusDays(1));
    alterar(bibliotecario, "/api/exemplares/" + original.getId(), "{\"estadoDeConservacao\":\"RUIM\"}")
        .andExpect(status().isOk()).andExpect(jsonPath("$.aptoParaUso").value(false));
    alterar(bibliotecario, "/api/exemplares/" + novoId, "{\"bloqueadoParaUso\":true}")
        .andExpect(status().isOk()).andExpect(jsonPath("$.aptoParaUso").value(false));
    mvc.perform(autenticar(get("/api/livros/{id}/disponibilidade", livroId), leitor))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.total").value(2))
        .andExpect(jsonPath("$.disponiveis").value(0))
        .andExpect(jsonPath("$.emprestados").value(1))
        .andExpect(jsonPath("$.inaptos").value(1));

    mvc.perform(autenticar(delete("/api/exemplares/{id}", original.getId()), bibliotecario))
        .andExpect(status().isConflict());
    mvc.perform(autenticar(delete("/api/livros/{id}", livroId), bibliotecario))
        .andExpect(status().isConflict());
    mvc.perform(autenticar(delete("/api/exemplares/{id}", novoId), bibliotecario))
        .andExpect(status().isNoContent());
    mvc.perform(autenticar(get("/api/exemplares/{id}", novoId), leitor)).andExpect(status().isNotFound());
  }

  @Test
  void validaCadastroPublicoERevogaAcessoDoMembroDesativado() throws Exception {
    String matricula = UUID.randomUUID().toString();
    String email = UUID.randomUUID() + "@exemplo.com";
    String cadastro = """
        {"nome":"Membro novo","matricula":"%s","email":"%s","tipoUsuario":"ALUNO","password":"senha-de-teste"}
        """.formatted(matricula, email);
    mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(cadastro))
        .andExpect(status().isCreated());
    Usuario novo = (Usuario) usuarios.findByEmail(email).orElseThrow();
    assertThat(novo.getSituacao()).isEqualTo(SituacaoCadastro.PENDENTE);
    String tokenAnterior = "Bearer " + tokenService.generateToken(novo);
    Long exemplarId = exemplar().getId();
    enviar(novo, "/api/solicitacoes/emprestimos", "{\"exemplarId\":%d}".formatted(exemplarId))
        .andExpect(status().isForbidden());
    enviar(bibliotecario, "/api/membros", cadastro.replace(email, UUID.randomUUID() + "@exemplo.com"))
        .andExpect(status().isConflict());

    String rota = "/api/membros/" + novo.getId();
    mvc.perform(autenticar(get(rota), leitor)).andExpect(status().isForbidden());
    mvc.perform(autenticar(get("/api/membros"), bibliotecario))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + novo.getId() + ")]").isNotEmpty())
        .andExpect(jsonPath("$[?(@.id == " + bibliotecario.getId() + ")]").isEmpty());
    alterar(bibliotecario, rota, "{\"situacao\":\"ATIVO\",\"tipoUsuario\":\"PROFESSOR\"}")
        .andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("ATIVO"))
        .andExpect(jsonPath("$.tipoUsuario").value("PROFESSOR")).andExpect(jsonPath("$.password").doesNotExist());
    solicitarEmprestimo(novo, exemplarId);
    mvc.perform(autenticar(delete(rota), bibliotecario)).andExpect(status().isNoContent());
    mvc.perform(get("/api/livros").header("Authorization", tokenAnterior)).andExpect(status().isForbidden());
    mvc.perform(autenticar(get(rota), bibliotecario))
        .andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("INATIVO"));
    enviar(bibliotecario, "/api/membros", cadastro.replace(email, UUID.randomUUID() + "@exemplo.com")
        .replace(matricula, UUID.randomUUID().toString()))
        .andExpect(status().isCreated()).andExpect(jsonPath("$.situacao").value("ATIVO"));
  }

  @Test
  void reservaTituloComExemplarEmprestadoERespeitaTitularidade() throws Exception {
    Exemplar exemplar = exemplar();
    Livro livro = exemplar.getLivro();
    exemplares.save(new Exemplar(null, UUID.randomUUID().toString(), EstadoDeConservacaoExemplar.REGULAR, livro, false));
    String corpo = "{\"livroId\":%d}".formatted(livro.getId());
    enviar(leitor, "/api/reservas", corpo).andExpect(status().isConflict());
    emprestimoAtivo(leitor, exemplar, HOJE.plusDays(1));
    Usuario outro = usuario(NomeGrupo.LEITOR);
    String emNomeDeOutro = "{\"livroId\":%d,\"membroId\":%d}".formatted(livro.getId(), outro.getId());
    enviar(leitor, "/api/reservas", emNomeDeOutro).andExpect(status().isForbidden());
    long reserva = lerId(enviar(leitor, "/api/reservas", corpo)
        .andExpect(status().isCreated()).andExpect(jsonPath("$.situacao").value("ATIVA"))
        .andExpect(jsonPath("$.dataDaReserva").value(HOJE.toString())), "$.id");
    enviar(leitor, "/api/reservas", corpo).andExpect(status().isConflict());
    mvc.perform(autenticar(get("/api/reservas"), outro))
        .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));

    String cancelar = "{\"situacao\":\"CANCELADA\"}";
    String atender = "{\"situacao\":\"ATENDIDA\"}";
    String rota = "/api/reservas/" + reserva;
    alterar(outro, rota, cancelar).andExpect(status().isForbidden());
    alterar(leitor, rota, atender).andExpect(status().isForbidden());
    alterar(leitor, rota, cancelar).andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("CANCELADA"));
    enviar(leitor, "/api/reservas", corpo).andExpect(status().isCreated());
    long outra = lerId(enviar(bibliotecario, "/api/reservas", emNomeDeOutro).andExpect(status().isCreated()), "$.id");
    alterar(bibliotecario, "/api/reservas/" + outra, atender)
        .andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("ATENDIDA"));
  }

  @Test
  void apenasUmaReservaAtivaParaOMesmoMembroETituloEmChamadasConcorrentes() throws Exception {
    Exemplar exemplar = exemplar();
    emprestimoAtivo(leitor, exemplar, HOJE.plusDays(1));
    String corpo = "{\"livroId\":%d}".formatted(exemplar.getLivro().getId());
    CyclicBarrier inicio = new CyclicBarrier(2);
    try (var executor = Executors.newFixedThreadPool(2)) {
      var primeira = executor.submit(() -> {
        inicio.await(5, TimeUnit.SECONDS);
        return enviar(leitor, "/api/reservas", corpo).andReturn().getResponse().getStatus();
      });
      inicio.await(5, TimeUnit.SECONDS);
      int segunda = enviar(leitor, "/api/reservas", corpo).andReturn().getResponse().getStatus();
      assertThat(List.of(primeira.get(10, TimeUnit.SECONDS), segunda)).containsExactlyInAnyOrder(201, 409);
    }
    mvc.perform(autenticar(get("/api/reservas"), leitor))
        .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  void equipeDevolveEmprestimoDeMembroInativoERegistraQuitacao() throws Exception {
    Emprestimo emprestimo = emprestimoAtivo(leitor, exemplar(), HOJE.minusDays(2));
    mvc.perform(autenticar(delete("/api/membros/{id}", leitor.getId()), bibliotecario))
        .andExpect(status().isNoContent());
    long solicitacao = lerId(enviar(bibliotecario, "/api/solicitacoes/devolucoes",
        "{\"emprestimoId\":%d,\"membroId\":%d}".formatted(emprestimo.getId(), leitor.getId()))
        .andExpect(status().isCreated()), "$.id");
    decidir(bibliotecario, solicitacao, "\"APROVAR\"").andExpect(status().isOk());

    mvc.perform(autenticar(get("/api/multas"), usuario(NomeGrupo.LEITOR))).andExpect(status().isForbidden());
    long multa = lerId(mvc.perform(autenticar(get("/api/multas")
        .param("membroId", leitor.getId().toString()).param("situacao", "PENDENTE"), bibliotecario))
        .andExpect(status().isOk()).andExpect(jsonPath("$[0].valor").value(15.0))
        .andExpect(jsonPath("$[0].emprestimoId").value(emprestimo.getId())), "$[0].id");
    String rota = "/api/multas/" + multa + "/pagamento";
    mvc.perform(autenticar(patch(rota), bibliotecario)).andExpect(status().isOk())
        .andExpect(jsonPath("$.situacao").value("PAGA")).andExpect(jsonPath("$.valor").value(15.0));
    mvc.perform(autenticar(patch(rota), bibliotecario)).andExpect(status().isOk())
        .andExpect(jsonPath("$.situacao").value("PAGA")).andExpect(jsonPath("$.valor").value(15.0));
    mvc.perform(autenticar(get("/api/multas")
        .param("membroId", leitor.getId().toString()).param("situacao", "PENDENTE"), bibliotecario))
        .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
  }

  private Usuario usuario(NomeGrupo nomeGrupo) {
    return usuarios.save(Usuario.builder()
        .nome("Membro de teste")
        .email(UUID.randomUUID() + "@exemplo.com")
        .matricula(UUID.randomUUID().toString())
        .password("senha-de-teste")
        .tipoUsuario(TipoUsuario.ALUNO)
        .grupos(Set.of(grupos.findByNomeGrupo(nomeGrupo).orElseThrow()))
        .build());
  }

  private Exemplar exemplar() {
    Livro livro = livros.save(new Livro("Livro de teste", Long.toString(ISBN.getAndIncrement()), "Autor de teste"));
    return exemplares.save(new Exemplar(null, UUID.randomUUID().toString(), EstadoDeConservacaoExemplar.EXCELENTE,
        livro, false));
  }

  private Emprestimo emprestimoAtivo(Usuario membro, Exemplar exemplar, LocalDate prazo) {
    return emprestimos.save(Emprestimo.builder().usuario(membro).exemplar(exemplar)
        .dataDeRetirada(prazo.minusDays(14)).prazoDeDevolucao(prazo).build());
  }

  private List<Multa> multasDo(Long emprestimoId) {
    return multas.findAll().stream().filter(multa -> multa.getEmprestimo().getId().equals(emprestimoId)).toList();
  }

  private long solicitarEmprestimo(Usuario membro, Long exemplarId) throws Exception {
    return lerId(enviar(membro, "/api/solicitacoes/emprestimos", "{\"exemplarId\":%d}".formatted(exemplarId))
        .andExpect(status().isCreated()).andExpect(jsonPath("$.situacao").value("PENDENTE")), "$.id");
  }

  private long solicitarDevolucao(Usuario membro, Long emprestimoId) throws Exception {
    return lerId(enviar(membro, "/api/solicitacoes/devolucoes", "{\"emprestimoId\":%d}".formatted(emprestimoId))
        .andExpect(status().isCreated()), "$.id");
  }

  private ResultActions decidir(Usuario usuario, long solicitacaoId, String valorJson) throws Exception {
    return enviar(usuario, "/api/solicitacoes/%d/decisao".formatted(solicitacaoId),
        "{\"decisao\":%s}".formatted(valorJson));
  }

  private ResultActions enviar(Usuario usuario, String rota, String corpo) throws Exception {
    return mvc.perform(autenticar(post(rota).contentType(MediaType.APPLICATION_JSON).content(corpo), usuario));
  }

  private ResultActions alterar(Usuario usuario, String rota, String corpo) throws Exception {
    return mvc.perform(autenticar(patch(rota).contentType(MediaType.APPLICATION_JSON).content(corpo), usuario));
  }

  private MockHttpServletRequestBuilder autenticar(MockHttpServletRequestBuilder request, Usuario usuario) {
    return request.header("Authorization", "Bearer " + tokenService.generateToken(usuario));
  }

  private long lerId(ResultActions resultado, String caminho) throws Exception {
    Number id = read(resultado.andReturn().getResponse().getContentAsString(), caminho);
    return id.longValue();
  }
}
