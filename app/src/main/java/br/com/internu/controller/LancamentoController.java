package br.com.internu.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import br.com.internu.model.Lancamento;
import br.com.internu.service.CategoriaService;
import br.com.internu.service.LancamentoService;
import br.com.internu.service.RegraNegocioException;

@Controller
@RequestMapping("/lancamentos")
public class LancamentoController {

    private final LancamentoService lancamentoService;
    private final CategoriaService categoriaService;

    public LancamentoController(LancamentoService lancamentoService, CategoriaService categoriaService) {
        this.lancamentoService = lancamentoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String mes,
            @RequestParam(required = false) Long categoria, Model model) {
        YearMonth mesEscolhido = Meses.ler(mes);
        List<Lancamento> lancamentos = lancamentoService.listar(mesEscolhido, categoria);

        BigDecimal receitas = BigDecimal.ZERO;
        BigDecimal despesas = BigDecimal.ZERO;
        for (Lancamento l : lancamentos) {
            if (l.isReceita()) {
                receitas = receitas.add(l.getValor());
            } else {
                despesas = despesas.add(l.getValor());
            }
        }

        model.addAttribute("lancamentos", lancamentos);
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("mes", mesEscolhido);
        model.addAttribute("nomeMes", Meses.nome(mesEscolhido));
        model.addAttribute("mesAnterior", mesEscolhido.minusMonths(1));
        model.addAttribute("mesSeguinte", mesEscolhido.plusMonths(1));
        model.addAttribute("categoriaId", categoria);
        model.addAttribute("totalReceitas", receitas);
        model.addAttribute("totalDespesas", despesas);
        model.addAttribute("saldo", receitas.subtract(despesas));
        return "lancamentos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        Lancamento lancamento = new Lancamento();
        lancamento.setDataVencimento(LocalDate.now());
        return formulario(lancamento, model);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            return formulario(lancamentoService.buscar(id), model);
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/lancamentos";
        }
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Lancamento lancamento, Model model, RedirectAttributes redirect) {
        try {
            boolean novo = lancamento.getId() == null;
            Lancamento salvo = lancamentoService.salvar(lancamento);
            redirect.addFlashAttribute("sucesso", novo ? "Lançamento criado." : "Lançamento atualizado.");
            return voltarParaLista(YearMonth.from(salvo.getDataVencimento()), null);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return formulario(lancamento, model);
        }
    }

    @PostMapping("/{id}/pagar")
    public String pagar(@PathVariable Long id, @RequestParam(required = false) String mes,
            @RequestParam(required = false) Long categoria, RedirectAttributes redirect) {
        try {
            Lancamento lancamento = lancamentoService.marcarComoPago(id);
            redirect.addFlashAttribute("sucesso", lancamento.isReceita()
                    ? "Receita marcada como recebida."
                    : "Despesa marcada como paga.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return voltarParaLista(Meses.ler(mes), categoria);
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, @RequestParam(required = false) String mes,
            @RequestParam(required = false) Long categoria, RedirectAttributes redirect) {
        try {
            lancamentoService.excluir(id);
            redirect.addFlashAttribute("sucesso", "Lançamento excluído.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return voltarParaLista(Meses.ler(mes), categoria);
    }

    private String formulario(Lancamento lancamento, Model model) {
        model.addAttribute("lancamento", lancamento);
        model.addAttribute("categorias", categoriaService.listar());
        return "lancamentos/form";
    }

    private String voltarParaLista(YearMonth mes, Long categoria) {
        UriComponentsBuilder uri = UriComponentsBuilder.fromPath("/lancamentos").queryParam("mes", mes);
        if (categoria != null) {
            uri.queryParam("categoria", categoria);
        }
        return "redirect:" + uri.toUriString();
    }
}
