package com.logisticasolidaria.Controller;

import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Service.DoacaoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class DashboardController {

    private final DoacaoService doacaoService;

    public DashboardController(DoacaoService doacaoService) {
        this.doacaoService = doacaoService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@ModelAttribute(name = "usuarioLogado", binding = false) Usuario usuario, Model model) {
        model.addAttribute("nomeUsuario", usuario.getPrimeiroNome());
        model.addAttribute("totalDoacoes", doacaoService.listarTodas().size());
        model.addAttribute("minhasDoacoes", doacaoService.contarDoUsuario(usuario));
        model.addAttribute("pendentes", doacaoService.contarPorStatus("Pendente"));
        model.addAttribute("entregues", doacaoService.contarPorStatus("Entregue"));
        model.addAttribute("doacoesRecentes", doacaoService.listarRecentes(4));
        return "dashboard";
    }
}
