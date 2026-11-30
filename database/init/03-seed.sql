BEGIN;

INSERT INTO categoria (nome, tipo) VALUES
    ('Salário', 'RECEITA'),
    ('Freelance', 'RECEITA'),
    ('Outras receitas', 'RECEITA'),
    ('Moradia', 'DESPESA'),
    ('Alimentação', 'DESPESA'),
    ('Transporte', 'DESPESA'),
    ('Saúde', 'DESPESA'),
    ('Educação', 'DESPESA'),
    ('Lazer', 'DESPESA'),
    ('Contas e serviços', 'DESPESA'),
    ('Outras despesas', 'DESPESA');

INSERT INTO lancamento (descricao, valor, data_vencimento, data_pagamento, categoria_id)
SELECT d.descricao, d.valor, CURRENT_DATE + d.vencimento, CURRENT_DATE + d.pagamento, c.id
  FROM (VALUES
    (1, 'Bônus de integração dos sistemas laranja e roxo', 5000.00, -5, -5, 'Salário'),
    (2, 'Consultoria: como explicar o InterNu para a família no Natal', 1200.00, 10, NULL, 'Freelance'),
    (3, 'Terapia de casal pós-fusão', 350.00, -3, -4, 'Saúde'),
    (4, 'Tinta para pintar a sede de verde (ninguém quis ceder a cor)', 899.90, 7, NULL, 'Moradia'),
    (5, 'Reunião para decidir a cor do cartão (3ª rodada)', 120.00, -2, NULL, 'Outras despesas'),
    (6, 'Coffee break da assembleia de fusão', 480.00, -1, -1, 'Alimentação'),
    (7, 'Curso intensivo: convivendo com o concorrente', 299.00, 15, NULL, 'Educação')
  ) AS d (ordem, descricao, valor, vencimento, pagamento, categoria)
  JOIN categoria c ON c.nome = d.categoria
 ORDER BY d.ordem;

COMMIT;
