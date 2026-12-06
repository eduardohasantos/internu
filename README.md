# InterNu

> **InterNu: suas finanças são assunto interno.**

InterNu é um organizador financeiro pessoal simples, feito como trabalho final da disciplina de **Infraestrutura de Software** (CESAR School, 2026.2, prof. Leonardo Farias). O tema é uma sátira acadêmica sobre uma "fusão" fictícia de dois bancos digitais.

> ⚠️ **InterNu é uma sátira acadêmica e não tem relação com o Banco Inter nem com o Nubank. Nenhum banco foi fundido durante este trabalho.**

## Funcionalidades

- Categorias de receita e de despesa: listar, criar, editar e excluir. A exclusão de categoria com lançamentos é bloqueada com uma mensagem amigável.
- Lançamentos: listar, criar, editar e excluir.
- Marcar um lançamento como pago (despesa) ou recebido (receita).
- Filtros da listagem por mês/ano e por categoria.
- Resumo do mês na página inicial: receitas, despesas, saldo, pendentes e vencidos.
- Animação de abertura na página inicial, com link "pular" e respeito a `prefers-reduced-motion`.
- O banco já sobe com categorias padrão e lançamentos de exemplo.

## Arquitetura

```
             navegador
                 │  http://localhost:8080
┌────────────────┼──────────── rede internu-net ──────────────────┐
│                ▼                                                │
│   ┌─────────────────────────┐  JDBC   ┌───────────────────────┐ │
│   │ app                     │ ──────► │ db                    │ │
│   │ internu-app:1.1         │  db:5432│ internu-db:1.1        │ │
│   │ Spring Boot (JRE 25)    │         │ PostgreSQL 18         │ │
│   └─────────────────────────┘         └───────────┬───────────┘ │
└───────────────────────────────────────────────────┼─────────────┘
                                                    ▼
                                    volume internu-pgdata
                                    (/var/lib/postgresql)
```

| Serviço | Imagem no Docker Hub | Papel | Porta |
|---|---|---|---|
| `db` | [`eduardohasantos/internu-db`](https://hub.docker.com/r/eduardohasantos/internu-db) | PostgreSQL 18 com tabelas, views e dados iniciais dentro da imagem | 5432, só na rede interna |
| `app` | [`eduardohasantos/internu-app`](https://hub.docker.com/r/eduardohasantos/internu-app) | Aplicação Spring Boot que serve as telas | 8080 |

Tags publicadas: `1.1`, `1.0` e `latest`. As imagens são **multi-arquitetura** (`linux/amd64` e `linux/arm64`): rodam em PCs Intel/AMD e em Macs com Apple Silicon. O Docker baixa automaticamente a variante da máquina.

- **Imagem `db`** (`database/Dockerfile`): parte de `postgres:18`. Os scripts de `database/init/` (esquema, views e dados iniciais) ficam em `/docker-entrypoint-initdb.d/` e rodam **só na primeira subida**, quando o volume está vazio. A senha não fica na imagem: ela vem do compose.
- **Imagem `app`** (`app/Dockerfile`): build multi-stage. O primeiro estágio compila com JDK 25 e Maven Wrapper. Esse estágio usa `--platform=$BUILDPLATFORM`: o Maven roda uma vez só, na arquitetura da máquina que faz o build, porque o `.jar` é o mesmo em qualquer arquitetura. O estágio final é gerado para cada plataforma, leva só o JRE 25 e o `.jar` e roda com um usuário sem privilégios. A conexão com o banco vem das variáveis `DB_URL`, `DB_USUARIO` e `DB_SENHA`.
- **Volume nomeado** `internu-pgdata`, montado em `/var/lib/postgresql` (caminho usado a partir do PostgreSQL 18). É ele que guarda os dados entre as subidas.
- **Rede** `internu-net`: a aplicação encontra o banco pelo nome `db`.
- **Healthcheck** no `db` com `pg_isready`. O `app` usa `depends_on` com `condition: service_healthy` e só inicia quando o banco aceita conexões.
- **`restart: unless-stopped`** nos dois serviços.
- **Fuso horário** `America/Recife` nos dois containers, para o status (pendente/vencido) e o resumo do mês usarem a data local.
- O Hibernate roda com `ddl-auto=validate`: o banco é dono das tabelas e a aplicação só confere se elas batem com as entidades.

## Como executar

Pré-requisito: Docker com Docker Compose. Só o arquivo `docker-compose.yml` é necessário: as imagens são baixadas do Docker Hub.

```bash
docker compose up -d
```

Depois, abra **http://localhost:8080**.

Se a porta 8080 estiver ocupada, use outra porta e abra http://localhost:8081:

```bash
APP_PORTA=8081 docker compose up -d
```

Comandos úteis:

```bash
docker compose ps          # estado dos containers (o db deve aparecer como healthy)
docker compose logs -f app # logs da aplicação
docker compose down        # desliga e remove os containers, mas MANTÉM os dados
```

As variáveis têm valores padrão e o projeto roda sem `.env`. Para mudar a senha do banco ou a porta, copie `.env.example` para `.env` e edite `POSTGRES_PASSWORD` e `APP_PORTA`. A senha só vale na primeira subida, quando o volume é criado.

## Roteiro do teste de persistência

1. Suba o projeto: `docker compose up -d` e abra http://localhost:8080.
2. Faça alterações: crie uma categoria, crie um lançamento nela e marque como pago um lançamento pendente.
3. Desligue tudo: `docker compose down`.
4. Confira que o volume continua lá: `docker volume ls | grep internu-pgdata`.
5. Suba de novo: `docker compose up -d`.
6. Abra http://localhost:8080/lancamentos: a categoria, o lançamento e o pagamento continuam lá.
7. Repita os passos 3 a 6 quantas vezes quiser. O resultado é o mesmo.

Também dá para conferir direto no banco:

```bash
docker exec internu-db psql -U internu -c "select id, descricao, status from vw_lancamento order by id"
```

## ⛔ Nunca use `docker compose down -v`

A opção `-v` **apaga o volume `internu-pgdata`** e, com ele, todos os dados. Na próxima subida, o banco é recriado do zero só com os dados iniciais. O mesmo vale para `docker volume rm internu-pgdata` e `docker system prune --volumes`.

Para desligar, use sempre:

```bash
docker compose down
```

## Estrutura do repositório

```
internu/
├── docker-compose.yml   # arquivo de entrega
├── .env.example
├── database/            # imagem internu-db
│   ├── Dockerfile
│   └── init/            # 01-schema.sql, 02-views.sql, 03-seed.sql
└── app/                 # imagem internu-app
    ├── Dockerfile
    ├── pom.xml, mvnw, .mvn/
    └── src/main/        # Java (model, repository, service, controller), templates e CSS
```

## Como gerar as imagens localmente

Para uso local, só na arquitetura da própria máquina:

```bash
docker build -t eduardohasantos/internu-db:1.1 database
docker build -t eduardohasantos/internu-app:1.1 app
```

Para publicar no Docker Hub com as duas arquiteturas, usando o `docker buildx`:

```bash
docker run --privileged --rm tonistiigi/binfmt --install arm64
docker buildx create --name internu-multi --driver docker-container --use --bootstrap

docker buildx build --platform linux/amd64,linux/arm64 \
  -t eduardohasantos/internu-db:1.1 -t eduardohasantos/internu-db:latest \
  --push database
docker buildx build --platform linux/amd64,linux/arm64 \
  -t eduardohasantos/internu-app:1.1 -t eduardohasantos/internu-app:latest \
  --push app

docker buildx imagetools inspect eduardohasantos/internu-app:1.1
```

O primeiro comando instala a emulação de arm64 (QEMU) no kernel, o que só é preciso em máquinas amd64. O segundo cria um builder com o driver `docker-container`, que consegue gerar várias plataformas de uma vez. O último confere que a tag lista `linux/amd64` e `linux/arm64`.

## Tecnologias

Java 25, Spring Boot (Spring Web MVC, Thymeleaf, Spring Data JPA), PostgreSQL 18, Docker e Docker Compose. As telas usam HTML e CSS puros.
