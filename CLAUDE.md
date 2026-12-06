# InterNu — instruções do projeto para o Claude Code

## Sobre o projeto
- Trabalho final de **Infraestrutura de Software** (CESAR School, 2026.2, prof. Leonardo Farias).
- Requisitos do professor:
  1. Criar no mínimo 2 imagens Docker: uma para o banco de dados e outra para a aplicação.
  2. Publicar as imagens no Docker Hub.
  3. Entregar um `docker-compose.yml` que sobe a aplicação junto com o banco.
- Critérios de avaliação: o compose sobe e roda sem problemas; as funcionalidades funcionam; o compose é desligado e religado várias vezes e os dados continuam lá.
- **InterNu** é um organizador financeiro pessoal, com baixa complexidade. É uma sátira acadêmica de uma "fusão" fictícia entre Inter e Nu. Slogan: "InterNu: suas finanças são assunto interno."

## Como trabalhar neste projeto (regras)
- Responda em **português do Brasil**, de forma clara, objetiva e profissional. Explique o passo a passo: o dono do projeto (Eduardo) está aprendendo.
- Trabalhe **por etapas**. No início de cada etapa, apresente o plano e as decisões e **espere autorização antes de criar ou alterar arquivos**.
- Todo o projeto em **PT-BR** (identificadores, mensagens, textos). Código sem comentários, salvo quando forem extremamente necessários, e sem vícios de linguagem de IA.
  - Identificadores sem acentos nem "ç" (ex.: `lancamento`, `descricao`). Acentos só nos textos exibidos e nos dados.
  - Nomes exigidos pelo framework ficam como o Spring exige: prefixos do Spring Data (`findBy`, `existsBy`), anotações e chaves do `application.properties`.
- **Não adicione nenhuma stack, framework ou biblioteca** além das listadas em "Stack aprovada" sem perguntar antes.
- Ao fim de cada etapa: mostre como testar, rode os testes possíveis e sugira um commit no padrão Conventional Commits, em português (`feat:`, `fix:`, `docs:`, `chore:`).
- **Nunca inclua atribuição ao Claude** em commits e PRs: nada de `Co-Authored-By: Claude`, "Generated with Claude Code" ou similares.
- **Nunca rode `docker compose down -v`, `docker volume rm` ou `docker system prune`** sem pedir: isso apaga os dados do banco.
- Ambiente: Fedora Linux (amd64), Docker Engine 29 + Compose v5 (sem sudo), OpenJDK 25. O Maven não está instalado; use o Maven Wrapper (`./mvnw`).
  - Só o JRE 25 está instalado (sem `javac`). O build local é feito com `docker build -t eduardohasantos/internu-app:1.1 app`. A publicação é feita com `docker buildx build --platform linux/amd64,linux/arm64 --push` no builder `internu-multi` (driver `docker-container`, emulação arm64 via `tonistiigi/binfmt`); o comando completo está no README. Para compilar fora do Docker, é preciso `sudo dnf install java-25-openjdk-devel`.

## Stack aprovada
- Java 25 (LTS) + Spring Boot + Maven (via wrapper), com Spring Web, Thymeleaf, Spring Data JPA e o driver do PostgreSQL.
- Telas web com Thymeleaf, HTML e CSS puros. Nada de framework CSS ou JS. JavaScript puro só se for indispensável.
- `spring.jpa.hibernate.ddl-auto=validate`: **o banco é dono das tabelas**. O Hibernate só valida, nunca cria.
- PostgreSQL 18.
- Docker + Docker Compose.

## Arquitetura
| Serviço | Imagem (Docker Hub) | Papel | Porta |
|---|---|---|---|
| `db` | `eduardohasantos/internu-db` | PostgreSQL com tabelas, views e dados iniciais dentro da imagem | 5432, só na rede interna |
| `app` | `eduardohasantos/internu-app` | Spring Boot servindo as telas | 8080 |

- **Imagem `db`:** `FROM postgres:18`. Os scripts de `database/init/` são copiados para `/docker-entrypoint-initdb.d/` e rodam **só com o volume vazio** (primeira subida). Variáveis: `POSTGRES_DB=internu`, `POSTGRES_USER=internu`, `TZ=America/Recife`. **A senha não vai na imagem**: ela vem do compose.
- **Imagem `app`:** build multi-stage. O estágio de build usa JDK 25 + Maven com `FROM --platform=$BUILDPLATFORM` (compila uma vez, nativo) e o estágio final usa só o JRE 25, gerado por plataforma. A conexão com o banco (URL, usuário, senha) é configurada por variáveis de ambiente.
- **Volume nomeado** `internu-pgdata` montado em **`/var/lib/postgresql`**. No Postgres 18+ o caminho mudou: **não** use `/var/lib/postgresql/data`.
- **Rede** `internu-net`. A aplicação acessa o banco pelo host `db`.
- Healthcheck no `db` (`pg_isready`) + `depends_on` com `condition: service_healthy` + `restart: unless-stopped`.
- O `docker-compose.yml` de entrega usa **só `image:`** do Docker Hub, sem `build:` e sem bind mounts, porque o professor recebe apenas esse arquivo. As variáveis têm valores padrão, para rodar sem `.env`.
- Tags das imagens: `1.1` (usada no compose), `1.0` e `latest`, todas **multi-arquitetura** (`linux/amd64` e `linux/arm64`).

## Estrutura do repositório
```
internu/
├── CLAUDE.md
├── README.md                # como executar, imagens, roteiro de testes, aviso de sátira
├── .gitignore               # modelo Maven + .env + IDEs
├── .env.example
├── docker-compose.yml       # ENTREGA
├── database/                # → imagem internu-db
│   ├── Dockerfile
│   └── init/
│       ├── 01-schema.sql    # tabelas, restrições, índices
│       ├── 02-views.sql     # vw_lancamento, vw_resumo_mensal
│       └── 03-seed.sql      # categorias padrão + lançamentos satíricos
├── app/                     # → imagem internu-app
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── pom.xml, mvnw, .mvn/ # gerados pelo Spring Initializr
│   └── src/main/
│       ├── java/br/com/internu/
│       │   ├── InternuApplication.java
│       │   ├── model/ repository/ service/ controller/
│       └── resources/
│           ├── application.properties
│           ├── templates/   # index.html (animação + resumo), categorias/, lancamentos/, fragmentos/
│           └── static/css/  # internu.css (identidade), abertura.css (animação)
```
O roteiro de testes fica no README, na seção "Roteiro do teste de persistência".

## Modelo de dados (aprovado e implementado em `database/init/`)
**categoria**
- `id` BIGINT gerado automaticamente (PK)
- `nome` VARCHAR(50), obrigatório e único
- `tipo` VARCHAR(7), aceita só `RECEITA` ou `DESPESA`

**lancamento**
- `id` BIGINT gerado automaticamente (PK)
- `descricao` VARCHAR(120), obrigatório
- `valor` NUMERIC(12,2), obrigatório, > 0 (nunca FLOAT para dinheiro)
- `data_vencimento` DATE, obrigatório
- `data_pagamento` DATE, opcional (NULL significa não pago)
- `categoria_id` BIGINT, obrigatório, FK para `categoria` com `ON DELETE RESTRICT`
- `criado_em` TIMESTAMP, com valor padrão `now()`
- Índices em `data_vencimento` e `categoria_id`.

**Views**
- `vw_lancamento`: cada lançamento + tipo da categoria + status calculado. **PAGO** se tem `data_pagamento`; **VENCIDO** se não tem e o vencimento já passou (< `CURRENT_DATE`); **PENDENTE** nos demais casos.
- `vw_resumo_mensal`: por mês de vencimento, o total de receitas, o total de despesas, o saldo e a quantidade de lançamentos pendentes e vencidos.

**Dados iniciais (seed)**
- Receitas: Salário, Freelance, Outras receitas.
- Despesas: Moradia, Alimentação, Transporte, Saúde, Educação, Lazer, Contas e serviços, Outras despesas.
- Lançamentos satíricos com datas **relativas a `CURRENT_DATE`** no momento da criação do banco, cobrindo os três status:
  - Receita / Salário: "Bônus de integração dos sistemas laranja e roxo", R$ 5.000,00, pago
  - Receita / Freelance: "Consultoria: como explicar o InterNu para a família no Natal", R$ 1.200,00, pendente
  - Despesa / Saúde: "Terapia de casal pós-fusão", R$ 350,00, pago
  - Despesa / Moradia: "Tinta para pintar a sede de verde (ninguém quis ceder a cor)", R$ 899,90, pendente
  - Despesa / Outras despesas: "Reunião para decidir a cor do cartão (3ª rodada)", R$ 120,00, vencido
  - Despesa / Alimentação: "Coffee break da assembleia de fusão", R$ 480,00, pago
  - Despesa / Educação: "Curso intensivo: convivendo com o concorrente", R$ 299,00, pendente

## Funcionalidades (escopo)
1. Categorias: listar, criar, editar, excluir (bloquear a exclusão de categoria em uso, com mensagem amigável).
2. Lançamentos: listar, criar, editar, excluir.
3. Marcar lançamento como pago/recebido.
4. Filtros da listagem por mês/ano e por categoria.
5. Resumo do mês na home: receitas, despesas, saldo, pendentes, vencidos.
6. O banco já sobe com os dados iniciais.

Fora do escopo: login/usuários, gráficos, lançamentos recorrentes, importação de extrato.

## Identidade visual e sátira
- **Cor oficial: verde**, num tom próprio (cabeçalho, botões, links, bola final). Laranja e roxo aparecem **só** nas duas bolas da animação de abertura.
- Receitas no verde da marca e despesas em vermelho, ambas com o sinal +/−.
- **Animação da home (cerca de 3 s, CSS `@keyframes` + filtro SVG):**
  1. A bola laranja "Inter" entra pela esquerda e a roxa "Nu" pela direita.
  2. As duas orbitam em espiral; os textos ficam sempre na horizontal.
  3. Elas se fundem com efeito de gota.
  4. Nasce uma bola **verde** "InterNu", que gira uma vez.
  5. Aparece o slogan, e o resumo do mês fica logo abaixo.
  - Ter link "pular", respeitar `prefers-reduced-motion` e, opcionalmente, tocar uma vez por sessão.
- **Marcas:** só os nomes "Inter" e "Nu" em fonte neutra. Sem logotipos, sem imitar wordmarks, sem as cores oficiais exatas e sem afirmações sobre produtos ou tarifas reais.
- **Aviso fixo no rodapé e no README:** "InterNu é uma sátira acadêmica e não tem relação com o Banco Inter nem com o Nubank. Nenhum banco foi fundido durante este trabalho."

## Etapas
0. ✅ Ambiente e repositório (GitHub `eduardohasantos/internu`, público)
1. ✅ Banco: scripts SQL + Dockerfile da imagem `db`, testada sozinha (build, run com volume, consultas no `psql`, recriar o container e conferir que os dados continuam)
2. ✅ Aplicação: projeto Spring Boot (4.2.0), entidades, telas e animação (versão simples)
3. ✅ Dockerfile da aplicação (multi-stage, `eclipse-temurin:25-jdk` → `eclipse-temurin:25-jre`, usuário não root)
4. ✅ `docker-compose.yml` (testado: 3 ciclos de `down`/`up` + `stop`/`start` com os dados preservados)
5. ✅ Publicação no Docker Hub (`1.0` e `latest`, digests conferidos; na versão `1.1`, republicadas como multi-arquitetura amd64/arm64)
6. ✅ Testes de aceitação (imagens apagadas e baixadas do Docker Hub, teste do zero com volume novo, down/up com dados preservados) + README final
7. ⏭️ Preparação para a apresentação (ligar o projeto aos conceitos das aulas: containers como processos isolados, pool de threads do Tomcat, pool de conexões como semáforo, condição de corrida e locks do banco, volume como persistência)

## Decisões tomadas
- PostgreSQL 18 (o 19 saiu em 19/11/2026 e ainda é muito novo).
- Modelo de dados e textos do seed aprovados como descritos acima.
- Usuário do Docker Hub: `eduardohasantos`.
- Ordem das etapas: banco antes da aplicação, porque a aplicação valida as tabelas ao iniciar.
- Constraints com nome explícito (`pk_`, `uk_`, `ck_`, `fk_`, `idx_`); a exclusão de categoria em uso dispara `fk_lancamento_categoria`.
- Imagens multi-arquitetura (amd64 + arm64) desde a versão 1.1, porque o teste do professor num Mac Apple Silicon falhou com `no matching manifest for linux/arm64/v8`. As tags `1.0` e `latest` foram republicadas com as duas arquiteturas. Teste arm64 feito em emulação (QEMU) com rede e volume descartáveis.
