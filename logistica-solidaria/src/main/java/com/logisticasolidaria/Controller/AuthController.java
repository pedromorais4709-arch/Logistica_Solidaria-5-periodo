package com.logisticasolidaria.Controller;

import com.logisticasolidaria.Model.CadastroUsuarioForm;
import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Service.CadastroInvalidoException;
import com.logisticasolidaria.Service.UsuarioService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /** Quem já está logado não precisa ver login/cadastro. */
    @GetMapping("/login")
    public String loginPage(@ModelAttribute(name = "usuarioLogado", binding = false) Usuario usuarioLogado) {
        return usuarioLogado != null ? "redirect:/dashboard" : "login";
    }

    @GetMapping("/cadastro")
    public String cadastroPage(@ModelAttribute(name = "usuarioLogado", binding = false) Usuario usuarioLogado, Model model) {
        if (usuarioLogado != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("usuario", new CadastroUsuarioForm());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String processarCadastro(@Valid @ModelAttribute("usuario") CadastroUsuarioForm form,
                                    BindingResult result,
                                    RedirectAttributes redirect) {
        if (result.hasErrors()) {
            log.debug("Cadastro com {} erro(s) de validação", result.getErrorCount());
            limparSenhas(form);
            return "cadastro";
        }
        try {
            Usuario salvo = usuarioService.cadastrar(form);
            redirect.addFlashAttribute("mensagem",
                    "Conta criada com sucesso, " + salvo.getPrimeiroNome() + "! Faça login para continuar.");
            redirect.addFlashAttribute("emailCadastrado", salvo.getEmail());
            return "redirect:/login";
        } catch (CadastroInvalidoException e) {
            result.rejectValue(e.getCampo(), "cadastro.invalido", e.getMessage());
            limparSenhas(form);
            return "cadastro";
        }
    }

    /** Nunca devolve a senha digitada para a página. */
    private void limparSenhas(CadastroUsuarioForm form) {
        form.setSenha(null);
        form.setConfirmarSenha(null);
    }
}
