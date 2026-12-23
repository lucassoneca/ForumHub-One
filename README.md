# 💬 ForumHub

Fórum de dúvidas de programação: perguntas por curso, respostas e a marcação de qual delas resolveu.

**[Abrir o fórum](https://lucas-forumhub.onrender.com)** · [Documentação da API](https://lucas-forumhub.onrender.com/api/docs)

A hospedagem é gratuita: a primeira abertura pode levar cerca de 1 minuto. Os dados voltam ao exemplo inicial quando o projeto reinicia.

![Lista de perguntas](docs/forum.png)

![Pergunta com a resposta que resolveu](docs/forum-pergunta.png)

## O que ele faz

- Cadastro e login com senha criptografada (BCrypt) e token JWT.
- Perguntas com busca, filtro por curso e situação, e paginação.
- Respostas, com uma delas marcada como solução por quem perguntou.
- Cada pessoa altera só o que é seu. Moderadores podem apagar qualquer conteúdo.

## Tecnologias

- **Backend:** Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Flyway
- **Banco:** PostgreSQL (ou H2 em memória, sem instalar nada)
- **Frontend:** React, TypeScript e Vite
- **Testes:** JUnit e MockMvc

## Como rodar

### Com Docker

Sobe o projeto e o PostgreSQL juntos:

```bash
docker compose up --build
```

Abra http://localhost:8081. A documentação da API fica em http://localhost:8081/api/docs.

### Para desenvolver

Precisa de Java 21 e Node.js 22. O banco é opcional: sem configurar nada, os dados ficam na memória. Use dois terminais.

```bash
# 1. Backend, na porta 8081 (no Windows: mvnw.cmd spring-boot:run)
./mvnw spring-boot:run
```

```bash
# 2. Telas, na porta 5181
cd frontend
npm install
npm run dev
```

Abra http://localhost:5181. As telas se atualizam sozinhas quando você salva um arquivo.

### Testes

```bash
./mvnw verify
```

## Rotas principais

| Rota | O que faz | Acesso |
| :--- | :--- | :--- |
| `POST /api/cadastro` | Cria a conta e já devolve o token | Livre |
| `POST /api/login` | Entra e devolve o token | Livre |
| `GET /api/topicos` | Lista com busca, filtros e páginas | Livre |
| `GET /api/topicos/{id}` | Uma pergunta com as respostas | Livre |
| `POST /api/topicos` | Publica uma pergunta | Com login |
| `PUT` e `DELETE /api/topicos/{id}` | Altera ou apaga | Autor (apagar: também moderador) |

## Organização

```text
src/main/java/com/example/forumhub
├── controller/    Rotas da API. Recebem o pedido e chamam o service
├── service/       Regras do sistema
├── repository/    Consultas ao banco
├── model/         Tabelas do banco
├── dto/           O que a API recebe e devolve
├── exception/     Erros e a mensagem de cada um
└── config/        Configurações

src/main/resources/db/migration   Criação e mudanças das tabelas

frontend/src
├── pages/         Uma tela por arquivo
├── components/    Partes usadas nas telas
├── services/      Chamadas para a API
├── types/         Formato dos dados
└── styles/        tema.css (cores, igual em todos os meus projetos) e app.css (só deste)
```

## Onde mexer

| Para mudar | Abra |
| :--- | :--- |
| As regras de quem pode alterar ou apagar | `service/TopicoService.java` e `service/RespostaService.java` |
| Um campo da pergunta | `model/Topico.java`, `dto/` e uma nova migração em `db/migration` |
| Quais rotas exigem login | `config/SecurityConfigurations.java` |
| A duração do login | `jwt.expiration` em `application.properties` |
| As telas | `frontend/src/pages` |

Para mudar uma tabela, crie um arquivo novo em `db/migration` (por exemplo, `V3__novo_campo.sql`). Não edite os que já rodaram: o Flyway recusa.

## Variáveis de ambiente

Nenhuma é obrigatória para testar.

| Nome | Para que serve |
| :--- | :--- |
| `DB_URL` | Endereço do PostgreSQL. Vazio: banco em memória, que recomeça a cada execução |
| `DB_USER`, `DB_PASSWORD` | Acesso ao banco |
| `JWT_SECRET` | Chave dos logins, com 32 caracteres ou mais. Vazio: muda a cada execução |
| `PORT` | Porta do servidor (padrão 8081) |

## Tornar alguém moderador

Não há tela para isso, de propósito. Com o projeto no Docker:

```bash
docker compose exec db psql -U forumhub -c "UPDATE usuarios SET perfil='MODERADOR' WHERE username='nome'"
```

## Publicar

O `Dockerfile` gera uma imagem com a API e as telas juntas. Em serviços como o Render, crie um **Web Service** com Docker a partir deste repositório, um banco PostgreSQL e preencha as variáveis acima.
