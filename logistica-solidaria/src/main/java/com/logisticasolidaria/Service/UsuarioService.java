package com.logisticasolidaria.Service;

import com.logisticasolidaria.Model.CadastroUsuarioForm;
import com.logisticasolidaria.Model.PerfilForm;
import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class UsuarioService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    public static final Set<String> TIPOS_VALIDOS = Set.of("Doador", "Beneficiário", "Voluntário", "ONG");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(normalizarEmail(email));
    }

    /**
     * Regras de negócio do cadastro:
     * - tipo deve ser um dos permitidos;
     * - senha e confirmação devem ser iguais;
     * - e-mail é único (comparação sem diferenciar maiúsculas/minúsculas);
     * - a senha é gravada apenas como hash BCrypt.
     */
    @Transactional
    public Usuario cadastrar(CadastroUsuarioForm form) {
        if (!TIPOS_VALIDOS.contains(form.getTipo())) {
            throw new CadastroInvalidoException("tipo", "Tipo de usuário inválido.");
        }
        if (form.getSenha() == null || !form.getSenha().equals(form.getConfirmarSenha())) {
            throw new CadastroInvalidoException("confirmarSenha", "As senhas não são iguais.");
        }

        String email = normalizarEmail(form.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            log.info("Tentativa de cadastro com e-mail já existente");
            throw new CadastroInvalidoException("email", "Este e-mail já está cadastrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(form.getNome().trim());
        usuario.setTelefone(form.getTelefone().trim());
        usuario.setEmail(email);
        usuario.setTipo(form.getTipo());
        usuario.setSenhaHash(passwordEncoder.encode(form.getSenha()));
        usuario.setDataCadastro(LocalDateTime.now());

        try {
            Usuario salvo = usuarioRepository.saveAndFlush(usuario);
            log.info("Usuário cadastrado: id={}, tipo={}", salvo.getId(), salvo.getTipo());
            return salvo;
        } catch (DataIntegrityViolationException e) {
            // Dois cadastros simultâneos com o mesmo e-mail: a constraint UNIQUE do banco garante a regra
            throw new CadastroInvalidoException("email", "Este e-mail já está cadastrado.");
        }
    }

    @Transactional
    public Usuario atualizarPerfil(Long usuarioId, PerfilForm form) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado: " + usuarioId));
        usuario.setNome(form.getNome().trim());
        usuario.setTelefone(form.getTelefone().trim());
        String endereco = form.getEndereco() == null ? null : form.getEndereco().trim();
        usuario.setEndereco(endereco == null || endereco.isEmpty() ? null : endereco);
        log.info("Perfil atualizado: id={}", usuarioId);
        return usuario;
    }
}
