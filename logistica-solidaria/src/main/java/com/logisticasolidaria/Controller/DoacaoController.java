package com.logisticasolidaria.Controller;

import com.logisticasolidaria.Model.Doacao;
import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Service.DoacaoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/doacoes")
public class DoacaoController {

    private static final Logger log = LoggerFactory.getLogger(DoacaoController.class);

    private final DoacaoService doacaoService;

    public DoacaoController(DoacaoService doacaoService) {
        this.doacaoService = doacaoService;
    }

    /** O cliente nunca define id, status, data nem dono da doação. */
    @InitBinder("doacao")
    void protegerCampos(WebDataBinder binder) {
        binder.setDisallowedFields("id", "status", "dataCadastro", "doador", "doador.*");
    }

    @GetMapping
    public String listarDoacoes(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String categoria,
            Model model) {

        model.addAttribute("doacoes", doacaoService.filtrar(status, categoria));
        model.addAttribute("statusSelecionado", status);
        model.addAttribute("categoriaSelecionada", categoria);
        return "doacoes";
    }

    @GetMapping("/nova")
    public String novaDoacaoForm(Model model) {
        model.addAttribute("doacao", new Doacao());
        return "nova-doacao";
    }

    @PostMapping("/nova")
    public String salvarDoacao(@Valid @ModelAttribute Doacao doacao,
                               BindingResult result,
                               @ModelAttribute(name = "usuarioLogado", binding = false) Usuario usuarioLogado) {
        if (!result.hasFieldErrors("categoria")
                && !DoacaoService.CATEGORIAS_VALIDAS.contains(doacao.getCategoria())) {
            result.rejectValue("categoria", "invalida", "Categoria inválida.");
        }
        if (result.hasErrors()) {
            log.debug("Formulário de doação com {} erro(s) de validação", result.getErrorCount());
            return "nova-doacao";
        }
        doacaoService.adicionar(doacao, usuarioLogado);
        return "redirect:/doacoes";
    }
}