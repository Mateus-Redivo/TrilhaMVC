-- Dados iniciais da central de chamados. Rodam a cada vez que a API sobe.
-- Os INSERTs não passam pelo Java: por isso informam status, data_abertura e ativo,
-- que na entidade têm valor inicial (ABERTO, agora, true).

INSERT INTO setor (nome) VALUES ('Secretaria');
INSERT INTO setor (nome) VALUES ('Biblioteca');
INSERT INTO setor (nome) VALUES ('Sala dos Professores');

INSERT INTO tecnico (nome, email, senha, ativo) VALUES ('Ana Souza', 'ana.souza@escola.edu.br', 'ana12345', TRUE);
INSERT INTO tecnico (nome, email, senha, ativo) VALUES ('Bruno Lima', 'bruno.lima@escola.edu.br', 'bruno12345', TRUE);
INSERT INTO tecnico (nome, email, senha, ativo) VALUES ('Carla Mendes', 'carla.mendes@escola.edu.br', 'carla12345', FALSE);

-- Enum gravado como texto (EnumType.STRING): 'ALTA', 'ABERTO'...
-- tecnico_id NULL = chamado ainda sem técnico
INSERT INTO chamado (titulo, descricao, prioridade, status, data_abertura, setor_id, tecnico_id)
VALUES ('Impressora sem toner', 'A impressora do atendimento parou de imprimir.', 'MEDIA', 'RESOLVIDO', '2026-03-02 08:15:00', 1, 1);
INSERT INTO chamado (titulo, descricao, prioridade, status, data_abertura, setor_id, tecnico_id)
VALUES ('Computador do emprestimo travando', 'Trava ao abrir o sistema de emprestimo de livros.', 'ALTA', 'EM_ATENDIMENTO', '2026-03-03 09:40:00', 2, 2);
INSERT INTO chamado (titulo, descricao, prioridade, status, data_abertura, setor_id, tecnico_id)
VALUES ('Projetor sem imagem', 'O projetor liga, mas nao mostra a imagem do notebook.', 'ALTA', 'ABERTO', '2026-03-04 07:55:00', 3, NULL);
INSERT INTO chamado (titulo, descricao, prioridade, status, data_abertura, setor_id, tecnico_id)
VALUES ('Troca de mouse', 'Mouse com o botao direito falhando.', 'BAIXA', 'ABERTO', '2026-03-04 10:20:00', 1, NULL);
INSERT INTO chamado (titulo, descricao, prioridade, status, data_abertura, setor_id, tecnico_id)
VALUES ('Senha do e-mail bloqueada', 'Professora nao consegue acessar o e-mail institucional.', 'MEDIA', 'ABERTO', '2026-03-05 13:05:00', 3, 1);
INSERT INTO chamado (titulo, descricao, prioridade, status, data_abertura, setor_id, tecnico_id)
VALUES ('Wi-Fi caindo toda hora', 'A rede sem fio cai varias vezes por dia.', 'ALTA', 'RESOLVIDO', '2026-03-05 15:30:00', 2, 2);

-- EXERCÍCIO 02: comentários do chamado 2 (em atendimento) e do chamado 4 (aberto)
INSERT INTO comentario (texto, autor, data_criacao, chamado_id) VALUES ('Reiniciei o computador, o problema continua.', 'Bruno Lima', '2026-03-03 10:00:00', 2);
INSERT INTO comentario (texto, autor, data_criacao, chamado_id) VALUES ('Vou trocar a memoria amanha.', 'Bruno Lima', '2026-03-03 16:30:00', 2);
INSERT INTO comentario (texto, autor, data_criacao, chamado_id) VALUES ('O botao esquerdo tambem esta falhando.', 'Secretaria', '2026-03-04 11:00:00', 4);
