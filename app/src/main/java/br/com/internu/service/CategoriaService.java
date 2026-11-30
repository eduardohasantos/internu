package br.com.internu.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.internu.model.Categoria;
import br.com.internu.repository.CategoriaRepository;
import br.com.internu.repository.LancamentoRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final LancamentoRepository lancamentoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, LancamentoRepository lancamentoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.lancamentoRepository = lancamentoRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepository.findAllByOrderByTipoDescNomeAsc();
    }

    @Transactional(readOnly = true)
    public Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Categoria não encontrada."));
    }

    @Transactional
    public Categoria salvar(Categoria categoria) {
        String nome = categoria.getNome() == null ? "" : categoria.getNome().strip();
        if (nome.isEmpty()) {
            throw new RegraNegocioException("Informe o nome da categoria.");
        }
        if (nome.length() > 50) {
            throw new RegraNegocioException("O nome da categoria pode ter no máximo 50 caracteres.");
        }
        if (categoria.getTipo() == null) {
            throw new RegraNegocioException("Escolha se a categoria é de receita ou de despesa.");
        }
        boolean nomeRepetido = categoria.getId() == null
                ? categoriaRepository.existsByNomeIgnoreCase(nome)
                : categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nome, categoria.getId());
        if (nomeRepetido) {
            throw new RegraNegocioException("Já existe uma categoria chamada \"" + nome + "\".");
        }
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscar(id);
        if (lancamentoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException("A categoria \"" + categoria.getNome()
                    + "\" tem lançamentos e não pode ser excluída. Mova ou exclua esses lançamentos antes.");
        }
        try {
            categoriaRepository.delete(categoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("A categoria \"" + categoria.getNome()
                    + "\" está em uso e não pode ser excluída.");
        }
    }
}
