INSERT INTO plano (codigo, nome, descricao, ativo, ordem, preco_mensal, preco_anual, preco_polo_adicional, polos_incluidos, armazenamento_gb, chamadas_api_mes)
VALUES
    ('ESSENCIAL', 'Essencial', 'Plano inicial para uma instituição.', true, 1, 99.90, 999.00, 29.90, 1, 10, 10000),
    ('PROFISSIONAL', 'Profissional', 'Plano para instituições em crescimento.', true, 2, 199.90, 1999.00, 39.90, 3, 50, 50000),
    ('REDE', 'Rede', 'Plano para redes de instituições.', true, 3, 399.90, 3999.00, 49.90, 10, 200, 200000)
ON CONFLICT (codigo) DO NOTHING;
