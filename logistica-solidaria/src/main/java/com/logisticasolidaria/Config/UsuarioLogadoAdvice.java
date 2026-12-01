package com.logisticasolidaria.Config;

import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Service.UsuarioService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Disponibiliza "usuarioLogado" para todos os templates (null quando ninguém está logado). */
@ControllerAdvice
public class UsuarioLogadoAdvice {

    private final UsuarioService usuarioService;

    public UsuarioLogadoAdvice(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @ModelAttribute("usuarioLogado")
    public Usuario usuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return usuarioService.buscarPorEmail(auth.getName()).orElse(null);
    }
}
