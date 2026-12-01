package com.logisticasolidaria.Controller;

import com.logisticasolidaria.Model.PerfilForm;
import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @InitBinder("perfilForm")
    void protegerCampos(WebDataBinder binder) {
        binder.setAllowedFields("nome", "telefone", "endereco");
    }

    @GetMapping
    public String perfil(@ModelAttribute(name = "usuarioLogado", binding = false) Usuario usuario, Model model) {
        model.addAttribute("perfilForm", PerfilForm.de(usuario));
        return "perfil";
    }

    @PostMapping
    public String atualizar(@ModelAttribute(name = "usuarioLogado", binding = false) Usuario usuario,
                            @Valid @ModelAttribute("perfilForm") PerfilForm form,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("abrirModal", true);
            return "perfil";
        }
        usuarioService.atualizarPerfil(usuario.getId(), form);
        redirect.addFlashAttribute("mensagem", "Perfil atualizado com sucesso!");
        return "redirect:/perfil";
    }
}
