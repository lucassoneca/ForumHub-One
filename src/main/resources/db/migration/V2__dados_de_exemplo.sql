-- Conteúdo fictício para a demonstração. A senha '!' não é um hash válido:
-- ninguém consegue entrar com estas contas.
INSERT INTO usuarios (username, senha, perfil) VALUES
    ('marina', '!', 'USUARIO'), ('tiago', '!', 'USUARIO'), ('renata', '!', 'USUARIO');

INSERT INTO topicos (titulo, mensagem, curso, estado, data_criacao, autor_id)
SELECT t.titulo, t.mensagem, t.curso, t.estado, t.criado, u.id
FROM (VALUES
    ('LazyInitializationException ao devolver a entidade no controller',
     'Meu endpoint devolve o pedido com a lista de itens. No service funciona, mas quando o JSON é montado aparece LazyInitializationException. Trocar para EAGER resolve, só que a listagem ficou lenta. Qual é o caminho certo?',
     'Spring Boot', 'RESOLVIDO', TIMESTAMP '2026-12-14 09:20:00', 'marina'),
    ('Diferença entre PUT e PATCH na prática',
     'Tenho uma tela que altera só o telefone do cliente. Hoje mando o cliente inteiro em um PUT. Vale criar um PATCH só para isso?',
     'API REST', 'RESOLVIDO', TIMESTAMP '2026-12-16 14:05:00', 'tiago'),
    ('Índice composto não é usado na consulta',
     'Criei um índice em (data_criacao, cliente_id), mas o EXPLAIN mostra leitura da tabela inteira quando filtro só por cliente_id. O que estou deixando passar?',
     'PostgreSQL', 'ABERTO', TIMESTAMP '2026-12-19 11:40:00', 'renata'),
    ('useEffect executa duas vezes no desenvolvimento',
     'Em produção a busca acontece uma vez, mas no meu computador ela sempre sai duplicada. É problema do meu código?',
     'React', 'ABERTO', TIMESTAMP '2026-12-21 18:30:00', 'marina')
) AS t (titulo, mensagem, curso, estado, criado, autor)
JOIN usuarios u ON u.username = t.autor;

INSERT INTO respostas (mensagem, solucao, data_criacao, topico_id, autor_id)
SELECT r.mensagem, r.solucao, r.criado, t.id, u.id
FROM (VALUES
    ('LazyInitializationException ao devolver a entidade no controller',
     'Não devolva a entidade. Monte um DTO dentro do service, enquanto a transação está aberta, e carregue os itens com JOIN FETCH só nesta consulta. A listagem continua LAZY.',
     TRUE, TIMESTAMP '2026-12-14 10:02:00', 'renata'),
    ('LazyInitializationException ao devolver a entidade no controller',
     'Se forem muitos itens, olhe também o @EntityGraph no repository. Fica mais curto que escrever a consulta.',
     FALSE, TIMESTAMP '2026-12-14 10:45:00', 'tiago'),
    ('Diferença entre PUT e PATCH na prática',
     'PUT troca o recurso inteiro; PATCH muda uma parte. No seu caso o PATCH evita apagar um campo que a tela esqueceu de mandar.',
     TRUE, TIMESTAMP '2026-12-16 15:10:00', 'marina'),
    ('Índice composto não é usado na consulta',
     'A ordem das colunas importa. Esse índice começa por data_criacao, então ajuda pouco quem filtra só por cliente. Teste (cliente_id, data_criacao).',
     FALSE, TIMESTAMP '2026-12-19 13:15:00', 'tiago')
) AS r (titulo, mensagem, solucao, criado, autor)
JOIN topicos t ON t.titulo = r.titulo
JOIN usuarios u ON u.username = r.autor;
