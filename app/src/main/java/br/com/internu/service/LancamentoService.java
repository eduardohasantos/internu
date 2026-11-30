package br.com.internu.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.internu.model.Categoria;
import br.com.internu.model.Lancamento;
import br.com.internu.model.ResumoMensal;
import br.com.internu.repository.CategoriaRepository;
import br.com.internu.repository.LancamentoRepository;
import br.com.internu.repository.ResumoMensalRepository;

@Service
public class LancamentoService {

    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("9999999999.99");

    private final LancamentoRepository lancamentoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ResumoMensalRepository resumoMensalRepository;

    public LancamentoService(LancamentoRepository lancamentoRepository, CategoriaRepository categoriaRepository,
            ResumoMensalRepository resumoMensalRepository) {
        this.lancamentoRepository = lancamentoRepository;
        this.categoriaRepository = categoriaRepository;
        this.resumoMensalRepository = resumoMensalRepository;
    }

    @Transactional(readOnly = true)
    public List<Lancamento> listar(YearMonth mes, Long categoriaId) {
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.atEndOfMonth();
        if (categoriaId == null) {
            return lancamentoRepository.buscarPorPeriodo(inicio, fim);
        }
        return lancamentoRepository.buscarPorPeriodoECategoria(inicio, fim, categoriaId);
    }

    @Transactional(readOnly = true)
    public ResumoMensal resumo(YearMonth mes) {
        LocalDate inicio = mes.atDay(1);
        return resumoMensalRepository.buscarPorMes(inicio).orElse(ResumoMensal.vazio(inicio));
    }

    @Transactional(readOnly = true)
    public Lancamento buscar(Long id) {
        return lancamentoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Lançamento não encontrado."));
    }

    @Transactional
    public Lancamento salvar(Lancamento lancamento) {
        String descricao = lancamento.getDescricao() == null ? "" : lancamento.getDescricao().strip();
        if (descricao.isEmpty()) {
            throw new RegraNegocioException("Informe a descrição do lançamento.");
        }
        if (descricao.length() > 120) {
            throw new RegraNegocioException("A descrição pode ter no máximo 120 caracteres.");
        }
        BigDecimal valor = lancamento.getValor();
        if (valor == null || valor.signum() <= 0) {
            throw new RegraNegocioException("Informe um valor maior que zero.");
        }
        if (valor.scale() > 2) {
            throw new RegraNegocioException("O valor aceita no máximo duas casas decimais.");
        }
        if (valor.compareTo(VALOR_MAXIMO) > 0) {
            throw new RegraNegocioException("O valor é alto demais até para um banco fundido.");
        }
        if (lancamento.getDataVencimento() == null) {
            throw new RegraNegocioException("Informe a data de vencimento.");
        }
        Long categoriaId = lancamento.getCategoria() == null ? null : lancamento.getCategoria().getId();
        if (categoriaId == null) {
            throw new RegraNegocioException("Escolha uma categoria.");
        }
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RegraNegocioException("Categoria não encontrada."));

        Lancamento destino = lancamento.getId() == null ? new Lancamento() : buscar(lancamento.getId());
        destino.setDescricao(descricao);
        destino.setValor(valor);
        destino.setDataVencimento(lancamento.getDataVencimento());
        destino.setDataPagamento(lancamento.getDataPagamento());
        destino.setCategoria(categoria);
        return lancamentoRepository.save(destino);
    }

    @Transactional
    public Lancamento marcarComoPago(Long id) {
        Lancamento lancamento = buscar(id);
        if (lancamento.getDataPagamento() == null) {
            lancamento.setDataPagamento(LocalDate.now());
        }
        return lancamento;
    }

    @Transactional
    public void excluir(Long id) {
        lancamentoRepository.delete(buscar(id));
    }
}
