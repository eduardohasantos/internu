BEGIN;

CREATE VIEW vw_lancamento AS
SELECT l.id,
       l.descricao,
       l.valor,
       l.data_vencimento,
       l.data_pagamento,
       l.categoria_id,
       c.nome AS categoria_nome,
       c.tipo,
       l.criado_em,
       CASE
           WHEN l.data_pagamento IS NOT NULL THEN 'PAGO'
           WHEN l.data_vencimento < CURRENT_DATE THEN 'VENCIDO'
           ELSE 'PENDENTE'
       END AS status
  FROM lancamento l
  JOIN categoria c ON c.id = l.categoria_id;

CREATE VIEW vw_resumo_mensal AS
SELECT date_trunc('month', data_vencimento)::date AS mes,
       COALESCE(SUM(valor) FILTER (WHERE tipo = 'RECEITA'), 0) AS total_receitas,
       COALESCE(SUM(valor) FILTER (WHERE tipo = 'DESPESA'), 0) AS total_despesas,
       COALESCE(SUM(CASE WHEN tipo = 'RECEITA' THEN valor ELSE -valor END), 0) AS saldo,
       COUNT(*) FILTER (WHERE status = 'PENDENTE') AS qtd_pendentes,
       COUNT(*) FILTER (WHERE status = 'VENCIDO') AS qtd_vencidos
  FROM vw_lancamento
 GROUP BY date_trunc('month', data_vencimento);

COMMIT;
