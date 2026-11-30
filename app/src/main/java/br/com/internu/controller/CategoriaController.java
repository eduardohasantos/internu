package br.com.internu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.com.internu.model.Categoria;
import br.com.internu.model.TipoCategoria;
import br.com.internu.service.CategoriaService;
import br.com.internu.service.RegraNegocioException;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        return "categorias/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        return formulario(new Categoria(), model);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            return formulario(categoriaService.buscar(id), model);
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/categorias";
        }
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Categoria categoria, Model model, RedirectAttributes redirect) {
        try {
            boolean nova = categoria.getId() == null;
            Categoria salva = categoriaService.salvar(categoria);
            redirect.addFlashAttribute("sucesso",
                    "Categoria \"" + salva.getNome() + "\" " + (nova ? "criada." : "atualizada."));
            return "redirect:/categorias";
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return formulario(categoria, model);
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            categoriaService.excluir(id);
            redirect.addFlashAttribute("sucesso", "Categoria excluída.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/categorias";
    }

    private String formulario(Categoria categoria, Model model) {
        model.addAttribute("categoria", categoria);
        model.addAttribute("tipos", TipoCategoria.values());
        return "categorias/form";
    }
}
