package com.logisticasolidaria.Config;

import com.logisticasolidaria.Service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.UUID;

@Configuration
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    /** Páginas acessíveis sem login. Todo o resto exige autenticação. */
    private static final String[] PUBLICAS = {
            "/", "/login", "/cadastro", "/error", "/error/**",
            "/css/**", "/js/**", "/images/**", "/favicon.ico"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, UserDetailsService userDetailsService,
                                                   @Value("${app.remember-me.key:}") String rememberMeKey)
            throws Exception {
        // Sem chave configurada, gera uma aleatória: o "lembrar de mim" só vale até reiniciar a aplicação
        String chave = rememberMeKey.isBlank() ? UUID.randomUUID().toString() : rememberMeKey;

        http
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(PUBLICAS).permitAll()
                    .anyRequest().authenticated())
            .formLogin(form -> form
                    .loginPage("/login")
                    .usernameParameter("email")
                    .passwordParameter("senha")
                    .defaultSuccessUrl("/dashboard")
                    .failureUrl("/login?erro")
                    .permitAll())
            .rememberMe(remember -> remember
                    .key(chave)
                    .rememberMeParameter("lembrar")
                    .tokenValiditySeconds(14 * 24 * 60 * 60)
                    .userDetailsService(userDetailsService))
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?saiu")
                    .deleteCookies("JSESSIONID", "remember-me"))
            .sessionManagement(session -> session.sessionFixation(fix -> fix.changeSessionId()));
        return http.build();
    }

    /** Busca o usuário pelo e-mail no banco; a senha é conferida contra o hash BCrypt. */
    @Bean
    public UserDetailsService userDetailsService(UsuarioService usuarioService) {
        return email -> usuarioService.buscarPorEmail(email)
                .map(u -> User.withUsername(u.getEmail())
                        .password(u.getSenhaHash())
                        .roles("USUARIO")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @EventListener
    public void loginComSucesso(AuthenticationSuccessEvent event) {
        log.info("Login realizado: {}", mascarar(event.getAuthentication().getName()));
    }

    @EventListener
    public void loginFalhou(AbstractAuthenticationFailureEvent event) {
        log.warn("Falha de login para {}: {}", mascarar(String.valueOf(event.getAuthentication().getPrincipal())),
                event.getException().getClass().getSimpleName());
    }

    /** Não grava o e-mail completo no log: "ana@exemplo.com" -> "a***@exemplo.com". */
    static String mascarar(String email) {
        int arroba = email.indexOf('@');
        return arroba <= 0 ? "***" : email.charAt(0) + "***" + email.substring(arroba);
    }
}
