-- Produção recebe apenas o catálogo de trilhas e desafios.
-- Não inserir contas, talentos, candidaturas ou submissões de demonstração.
INSERT INTO trilhas (id, titulo, categoria, descricao) VALUES
    (1, 'Tecnologia para um Futuro Sustentável', 'Tech & Dados', ''),
    (2, 'Eficiência Energética & Solar', 'Economia Verde', ''),
    (3, 'Comunicação e Resolução de Problemas', 'Operações Sustentáveis', ''),
    (4, 'Energia Solar na Prática', 'Economia Verde', ''),
    (5, 'Dados e Automação Sustentável', 'Tech & Dados', ''),
    (6, 'Indicadores ESG e Relatórios', 'Tech & Dados', ''),
    (7, 'Smart Grids e Automação', 'Economia Verde', ''),
    (8, 'Economia Circular e Logística Reversa', 'Operações Sustentáveis', ''),
    (9, 'Gestão de Resíduos e Impacto Local', 'Operações Sustentáveis', ''),
    (10, 'Carreira Verde e Comunicação Profissional', 'Operações Sustentáveis', ''),
    (11, 'Energia Eólica e Renováveis', 'Economia Verde', ''),
    (12, 'Mobilidade Sustentável e Cidades Verdes', 'Operações Sustentáveis', ''),
    (13, 'Agricultura Urbana e Alimentos Sustentáveis', 'Economia Verde', ''),
    (14, 'Governança, Ética e Impacto Social', 'Operações Sustentáveis', '')
ON CONFLICT DO NOTHING;

INSERT INTO desafios (id, trilha_id, titulo, nivel_dificuldade, xp_recompensa, descricao) VALUES
    (101, 2, 'Auditoria Básica de Consumo Solar', 1, 25, ''),
    (102, 3, 'Mapeie o impacto ambiental', 2, 35, ''),
    (103, 1, 'Crie um painel de indicadores ESG', 3, 50, ''),
    (104, 4, 'Dimensione um sistema solar residencial', 2, 50, ''),
    (105, 5, 'Automatize uma planilha de consumo', 2, 60, ''),
    (106, 6, 'Monte um relatório ESG de uma página', 2, 50, ''),
    (107, 7, 'Simule uma rede inteligente de bairro', 2, 65, ''),
    (108, 8, 'Mapeie a logística reversa de embalagens', 2, 45, ''),
    (109, 9, 'Plano de redução de resíduos do comércio local', 2, 35, ''),
    (110, 10, 'Apresente seu perfil em 2 minutos', 2, 30, ''),
    (111, 11, 'Compare energia eólica e solar na sua cidade', 2, 55, ''),
    (112, 12, 'Proponha uma rota de mobilidade sustentável', 2, 45, ''),
    (113, 13, 'Planeje uma horta urbana comunitária', 2, 40, ''),
    (114, 14, 'Código de ética para um projeto de impacto', 2, 35, '')
ON CONFLICT DO NOTHING;

SELECT setval(pg_get_serial_sequence('trilhas', 'id'), GREATEST(COALESCE((SELECT MAX(id) FROM trilhas), 1), 1));
SELECT setval(pg_get_serial_sequence('desafios', 'id'), GREATEST(COALESCE((SELECT MAX(id) FROM desafios), 1), 1));
