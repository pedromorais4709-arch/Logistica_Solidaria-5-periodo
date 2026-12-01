package com.logisticasolidaria.Service;

import com.logisticasolidaria.Model.CadastroUsuarioForm;
import com.logisticasolidaria.Model.PerfilForm;
import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioServiceTest {

    private UsuarioRepository repository;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4); // custo baixo: teste rápido
    private UsuarioService service;

    @BeforeEach
    void setUp() {
        repository = mock(UsuarioRepository.class);
        service = new UsuarioService(repository, encoder);
        when(repository.saveAndFlush(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
    }

    private CadastroUsuarioForm form() {
        CadastroUsuarioForm f = new CadastroUsuarioForm();
        f.setNome(" Ana Souza ");
        f.setTelefone("(82) 90000-0000");
        f.setEmail("  Ana@Exemplo.COM ");
        f.setTipo("Doador");
        f.setSenha("segredo123");
        f.setConfirmarSenha("segredo123");
        f.setAceitouTermos(true);
        return f;
    }

    @Test
    void cadastraComSenhaEmHashEEmailNormalizado() {
        Usuario salvo = service.cadastrar(form());

        assertThat(salvo.getEmail()).isEqualTo("ana@exemplo.com");
        assertThat(salvo.getNome()).isEqualTo("Ana Souza");
        assertThat(salvo.getSenhaHash()).isNotEqualTo("segredo123").startsWith("$2");
        assertThat(encoder.matches("segredo123", salvo.getSenhaHash())).isTrue();
        assertThat(salvo.getDataCadastro()).isNotNull();
    }

    @Test
    void rejeitaSenhasDiferentes() {
        CadastroUsuarioForm f = form();
        f.setConfirmarSenha("outra");

        assertThatThrownBy(() -> service.cadastrar(f))
                .isInstanceOf(CadastroInvalidoException.class)
                .extracting("campo").isEqualTo("confirmarSenha");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rejeitaEmailDuplicado() {
        when(repository.existsByEmail("ana@exemplo.com")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(form()))
                .isInstanceOf(CadastroInvalidoException.class)
                .extracting("campo").isEqualTo("email");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void emailDuplicadoDetectadoPeloBancoTambemViraErroDeCampo() {
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uk_usuarios_email"));

        assertThatThrownBy(() -> service.cadastrar(form()))
                .isInstanceOf(CadastroInvalidoException.class)
                .extracting("campo").isEqualTo("email");
    }

    @Test
    void rejeitaTipoInvalido() {
        CadastroUsuarioForm f = form();
        f.setTipo("Administrador");

        assertThatThrownBy(() -> service.cadastrar(f))
                .isInstanceOf(CadastroInvalidoException.class)
                .extracting("campo").isEqualTo("tipo");
    }

    @Test
    void buscaPorEmailIgnoraMaiusculasEEspacos() {
        Usuario u = new Usuario();
        when(repository.findByEmail("ana@exemplo.com")).thenReturn(Optional.of(u));

        assertThat(service.buscarPorEmail("  ANA@exemplo.com ")).containsSame(u);
    }

    @Test
    void atualizaPerfilSemMexerEmEmailTipoOuSenha() {
        Usuario u = new Usuario();
        u.setId(5L);
        u.setEmail("ana@exemplo.com");
        u.setTipo("Doador");
        u.setSenhaHash("hash");
        when(repository.findById(5L)).thenReturn(Optional.of(u));

        PerfilForm f = new PerfilForm();
        f.setNome("  Ana Maria Souza ");
        f.setTelefone("82 98888-7777");
        f.setEndereco("   ");

        service.atualizarPerfil(5L, f);

        assertThat(u.getNome()).isEqualTo("Ana Maria Souza");
        assertThat(u.getTelefone()).isEqualTo("82 98888-7777");
        assertThat(u.getEndereco()).isNull();
        assertThat(u.getEmail()).isEqualTo("ana@exemplo.com");
        assertThat(u.getTipo()).isEqualTo("Doador");
        assertThat(u.getSenhaHash()).isEqualTo("hash");
    }
}
