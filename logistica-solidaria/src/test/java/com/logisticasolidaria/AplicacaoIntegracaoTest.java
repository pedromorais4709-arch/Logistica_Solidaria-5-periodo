package com.logisticasolidaria;

import com.logisticasolidaria.Model.Doacao;
import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Repository.DoacaoRepository;
import com.logisticasolidaria.Repository.UsuarioRepository;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Sobe a aplicação inteira contra um banco vazio (H2), executando as migrations Flyway,
 * a validação de schema do Hibernate e a configuração real do Spring Security.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AplicacaoIntegracaoTest {

    @Autowired MockMvc mvc;
    @Autowired DoacaoRepository doacaoRepository;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JdbcTemplate jdbc;
    @Autowired Flyway flyway;

    private Usuario ana;

    @BeforeEach
    void prepararBanco() {
        doacaoRepository.deleteAll();
        usuarioRepository.deleteAll();
        ana = criarUsuario("Ana Souza", "ana@exemplo.com", "segredo123");
    }

    private Usuario criarUsuario(String nome, String email, String senha) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setTelefone("(82) 90000-0000");
        u.setEmail(email);
        u.setTipo("Doador");
        u.setSenhaHash(passwordEncoder.encode(senha));
        u.setDataCadastro(LocalDateTime.now());
        return usuarioRepository.save(u);
    }

    /** Simula uma sessão já autenticada como o usuário informado. */
    private static RequestPostProcessor logadoComo(Usuario u) {
        return SecurityMockMvcRequestPostProcessors.user(u.getEmail()).roles("USUARIO");
    }

    // ---------- Banco ----------

    @Test
    void migrationsExecutadasEmOrdem() {
        assertThat(flyway.info().applied())
                .extracting(m -> m.getVersion().getVersion())
                .containsExactly("1", "2", "3", "4");
    }

    @Test
    void chaveEstrangeiraImpedeDoacaoDeUsuarioInexistente() {
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO doacoes (nome, descricao, categoria, quantidade, localizacao, status, usuario_id)
                VALUES ('X', 'Y', 'Alimentos', 1, 'Z', 'Pendente', 999999)"""))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // ---------- Acesso ----------

    @ParameterizedTest
    @ValueSource(strings = {"/", "/login", "/cadastro"})
    void paginasPublicasAbremSemLogin(String rota) throws Exception {
        mvc.perform(get(rota)).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/dashboard", "/doacoes", "/doacoes/nova", "/rastreamento", "/perfil"})
    void paginasInternasExigemLogin(String rota) throws Exception {
        mvc.perform(get(rota)).andExpect(redirectedUrl("/login"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/dashboard", "/doacoes", "/doacoes/nova", "/rastreamento", "/perfil"})
    void paginasInternasAbremLogadoComBancoVazio(String rota) throws Exception {
        mvc.perform(get(rota).with(logadoComo(ana))).andExpect(status().isOk());
    }

    @Test
    void loginComSenhaCorretaEntraNoDashboard() throws Exception {
        mvc.perform(formLogin("/login").userParameter("email").passwordParam("senha")
                        .user("ANA@exemplo.com").password("segredo123"))
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(authenticated().withUsername("ana@exemplo.com"));
    }

    @Test
    void loginComSenhaErradaFalha() throws Exception {
        mvc.perform(formLogin("/login").userParameter("email").passwordParam("senha")
                        .user("ana@exemplo.com").password("errada"))
                .andExpect(redirectedUrl("/login?erro"))
                .andExpect(unauthenticated());

        mvc.perform(get("/login").param("erro", ""))
                .andExpect(content().string(containsString("E-mail ou senha incorretos.")));
    }

    @Test
    void logoutEncerraASessao() throws Exception {
        mvc.perform(post("/logout").with(logadoComo(ana)).with(csrf()))
                .andExpect(redirectedUrl("/login?saiu"))
                .andExpect(unauthenticated());
    }

    @Test
    void postSemTokenCsrfEBloqueado() throws Exception {
        mvc.perform(post("/doacoes/nova").with(logadoComo(ana)).param("nome", "Teste"))
                .andExpect(status().isForbidden());
        assertThat(doacaoRepository.count()).isZero();
    }

    @Test
    void usuarioLogadoAoAbrirLoginVaiParaDashboard() throws Exception {
        mvc.perform(get("/login").with(logadoComo(ana))).andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void dashboardMostraDadosDoUsuarioLogado() throws Exception {
        mvc.perform(get("/dashboard").with(logadoComo(ana)))
                .andExpect(content().string(containsString("Ana")))
                .andExpect(content().string(containsString(">AS<")))
                .andExpect(content().string(not(containsString("Mariana"))));
    }

    // ---------- Doações ----------

    @Test
    void cadastraDoacaoVinculadaAoUsuarioLogado() throws Exception {
        mvc.perform(post("/doacoes/nova").with(logadoComo(ana)).with(csrf())
                        .param("nome", "Cesta básica")
                        .param("categoria", "Alimentos")
                        .param("localizacao", "Maceió - AL")
                        .param("descricao", "Arroz e feijão")
                        .param("quantidade", "20")
                        .param("status", "Entregue")
                        .param("doador.id", "999"))
                .andExpect(redirectedUrl("/doacoes"));

        Doacao salva = doacaoRepository.findAllByOrderByIdDesc().get(0);
        assertThat(salva.getStatus()).isEqualTo("Pendente");
        assertThat(salva.getDoador().getId()).isEqualTo(ana.getId());

        mvc.perform(get("/doacoes").with(logadoComo(ana)).param("categoria", "Alimentos"))
                .andExpect(content().string(containsString("Cesta básica")))
                .andExpect(content().string(containsString("🙋 Ana")));
        mvc.perform(get("/dashboard").with(logadoComo(ana)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cesta básica")))
                .andExpect(model().attribute("minhasDoacoes", 1L));
    }

    @Test
    void doacaoInvalidaVoltaAoFormularioComErros() throws Exception {
        mvc.perform(post("/doacoes/nova").with(logadoComo(ana)).with(csrf())
                        .param("nome", "").param("quantidade", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("nova-doacao"))
                .andExpect(model().attributeHasFieldErrors("doacao",
                        "nome", "categoria", "localizacao", "descricao", "quantidade"));
        assertThat(doacaoRepository.count()).isZero();
    }

    @Test
    void doacaoComCategoriaForaDaListaERejeitada() throws Exception {
        mvc.perform(post("/doacoes/nova").with(logadoComo(ana)).with(csrf())
                        .param("nome", "Notebook").param("categoria", "Eletrônicos")
                        .param("localizacao", "Recife").param("descricao", "Usado").param("quantidade", "1"))
                .andExpect(model().attributeHasFieldErrors("doacao", "categoria"));
        assertThat(doacaoRepository.count()).isZero();
    }

    // ---------- Cadastro de usuário ----------

    private ResultActions cadastrar(String email, String senha, String confirmar) throws Exception {
        return mvc.perform(post("/cadastro").with(csrf())
                .param("nome", "Bruno Lima")
                .param("telefone", "(82) 90000-0000")
                .param("email", email)
                .param("tipo", "Voluntário")
                .param("senha", senha)
                .param("confirmarSenha", confirmar)
                .param("aceitouTermos", "true"));
    }

    @Test
    void cadastroCriaContaQueConsegueFazerLogin() throws Exception {
        cadastrar("Bruno@Exemplo.com", "minhasenha", "minhasenha")
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("mensagem"));

        Usuario salvo = usuarioRepository.findByEmail("bruno@exemplo.com").orElseThrow();
        assertThat(salvo.getSenhaHash()).doesNotContain("minhasenha");

        mvc.perform(formLogin("/login").userParameter("email").passwordParam("senha")
                        .user("bruno@exemplo.com").password("minhasenha"))
                .andExpect(authenticated());
    }

    @Test
    void naoPermiteEmailDuplicado() throws Exception {
        cadastrar("ANA@exemplo.com", "outra123", "outra123")
                .andExpect(view().name("cadastro"))
                .andExpect(model().attributeHasFieldErrors("usuario", "email"));
        assertThat(usuarioRepository.count()).isEqualTo(1);
    }

    @Test
    void cadastroInvalidoNaoSalvaENaoDevolveSenha() throws Exception {
        cadastrar("email-invalido", "segredo999", "diferente")
                .andExpect(view().name("cadastro"))
                .andExpect(model().attributeHasFieldErrors("usuario", "email"))
                .andExpect(content().string(not(containsString("segredo999"))));

        cadastrar("ok@exemplo.com", "segredo999", "diferente")
                .andExpect(model().attributeHasFieldErrors("usuario", "confirmarSenha"));

        mvc.perform(post("/cadastro").with(csrf()).param("nome", "Ana Souza").param("telefone", "82900000000")
                        .param("email", "a@b.com").param("tipo", "Doador")
                        .param("senha", "segredo123").param("confirmarSenha", "segredo123"))
                .andExpect(model().attributeHasFieldErrors("usuario", "aceitouTermos"));

        assertThat(usuarioRepository.count()).isEqualTo(1);
    }

    // ---------- Perfil ----------

    @Test
    void perfilMostraEAtualizaDadosDoUsuarioLogado() throws Exception {
        mvc.perform(get("/perfil").with(logadoComo(ana)))
                .andExpect(content().string(containsString("ana@exemplo.com")));

        mvc.perform(post("/perfil").with(logadoComo(ana)).with(csrf())
                        .param("nome", "Ana Maria Souza")
                        .param("telefone", "(82) 98888-7777")
                        .param("endereco", "Maceió - AL"))
                .andExpect(redirectedUrl("/perfil"));

        Usuario atualizado = usuarioRepository.findById(ana.getId()).orElseThrow();
        assertThat(atualizado.getNome()).isEqualTo("Ana Maria Souza");
        assertThat(atualizado.getEndereco()).isEqualTo("Maceió - AL");
        assertThat(atualizado.getEmail()).isEqualTo("ana@exemplo.com");
    }

    @Test
    void perfilNaoPermiteAlterarOutroUsuarioNemEmail() throws Exception {
        Usuario bruno = criarUsuario("Bruno Lima", "bruno@exemplo.com", "outrasenha");

        mvc.perform(post("/perfil").with(logadoComo(ana)).with(csrf())
                        .param("id", bruno.getId().toString())
                        .param("email", "hacker@exemplo.com")
                        .param("nome", "Invasor")
                        .param("telefone", "82900000000"))
                .andExpect(redirectedUrl("/perfil"));

        assertThat(usuarioRepository.findById(bruno.getId()).orElseThrow().getNome()).isEqualTo("Bruno Lima");
        Usuario anaDepois = usuarioRepository.findById(ana.getId()).orElseThrow();
        assertThat(anaDepois.getNome()).isEqualTo("Invasor");
        assertThat(anaDepois.getEmail()).isEqualTo("ana@exemplo.com");
    }

    @Test
    void perfilInvalidoMostraErros() throws Exception {
        mvc.perform(post("/perfil").with(logadoComo(ana)).with(csrf())
                        .param("nome", "").param("telefone", "abc"))
                .andExpect(view().name("perfil"))
                .andExpect(model().attributeHasFieldErrors("perfilForm", "nome", "telefone"));
    }

    // ---------- Erros ----------

    @Test
    void errosNaoExpoemDetalhesInternos() throws Exception {
        mvc.perform(get("/rota-que-nao-existe").with(logadoComo(ana)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(not(containsString("Exception"))));

        mvc.perform(delete("/doacoes").with(logadoComo(ana)).with(csrf()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().string(not(containsString("Exception"))));
    }
}
