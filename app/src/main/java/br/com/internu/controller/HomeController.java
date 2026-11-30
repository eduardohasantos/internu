package br.com.internu.controller;

import java.time.YearMonth;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.internu.service.LancamentoService;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private static final String ABERTURA_VISTA = "aberturaVista";

    private final LancamentoService lancamentoService;

    public HomeController(LancamentoService lancamentoService) {
        this.lancamentoService = lancamentoService;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(required = false) String mes,
            @RequestParam(required = false) String abertura,
            HttpSession sessao, Model model) {
        YearMonth mesEscolhido = Meses.ler(mes);
        boolean mostrarAbertura = mes == null && sessao.getAttribute(ABERTURA_VISTA) == null
                || "repetir".equals(abertura);
        sessao.setAttribute(ABERTURA_VISTA, Boolean.TRUE);

        model.addAttribute("mostrarAbertura", mostrarAbertura);
        model.addAttribute("resumo", lancamentoService.resumo(mesEscolhido));
        model.addAttribute("mes", mesEscolhido);
        model.addAttribute("nomeMes", Meses.nome(mesEscolhido));
        model.addAttribute("mesAnterior", mesEscolhido.minusMonths(1));
        model.addAttribute("mesSeguinte", mesEscolhido.plusMonths(1));
        model.addAttribute("mesAtual", YearMonth.now());
        return "index";
    }
}
