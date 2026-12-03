# PulseForge — Progressive Overload & Workout Platform

[![PulseForge CI](https://github.com/claudioc0/pulseforge-api/actions/workflows/ci.yml/badge.svg)](https://github.com/claudioc0/pulseforge-api/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=spring&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security_6-JWT-6DB33F?logo=springsecurity&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-19-DD0031?logo=angular&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-3.4-06B6D4?logo=tailwindcss&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![ArchUnit](https://img.shields.io/badge/Architecture-ArchUnit_Verified-2563EB)

**PulseForge** é uma aplicação Full-Stack para **gestão de fichas de treino, execução de sessões ao vivo e acompanhamento de sobrecarga progressiva**, construída como projeto de engenharia em **Clean Architecture** no backend (**Spring Boot 3 / Java 21**) e interface *Studio Dark* reativa no frontend (**Angular 19 + Signals + Tailwind CSS**).

![Dashboard do PulseForge com fichas de treino, recorde pessoal, consistência e volume semanal](docs/screenshots/02-dashboard.png)

---

## Telas da Aplicação

### Acesso e Modo Demo
![Tela de login com acesso em um clique ao modo demo](docs/screenshots/01-login.png)

### Construtor de Rotinas
![Edição de uma ficha com catálogo de exercícios filtrável e volume total](docs/screenshots/05-construtor.png)

### Treino Ao Vivo
![Modo ao vivo com cronômetro de descanso e ajuste de carga](docs/screenshots/06-treino-ao-vivo.png)

### Detecção de Novos PRs
![Aviso de novos recordes pessoais após concluir a sessão](docs/screenshots/07-novo-pr.png)

### Histórico de Sessões
![Matriz de consistência de 90 dias e sessões recentes](docs/screenshots/03-historico.png)

### Recordes Pessoais
![Ranking de exercícios por 1RM estimado](docs/screenshots/04-recordes.png)

### Versão Mobile

<p align="center">
  <img src="docs/screenshots/08-mobile-dashboard.png" alt="Dashboard no celular" width="300">
  &nbsp;&nbsp;
  <img src="docs/screenshots/09-mobile-recordes.png" alt="Recordes pessoais no celular" width="300">
</p>

---

## Funcionalidades do Produto

* **Acesso Multi-Atleta & Modo Demo em 1 Clique**: cada usuário possui espaço isolado de fichas, histórico e recordes; visitantes podem entrar instantaneamente na conta de demonstração populada sem precisar preencher cadastro.
* **Construtor de Rotinas & Catálogo Padronizado**: criação e edição de fichas de treino com séries dinâmicas, filtragem rápida por grupo muscular (`CHEST`, `BACK`, `LEGS`, `SHOULDERS`, `ARMS`, `CORE`) e estimativa em tempo real do volume total planejado.
* **Modo de Execução Ao Vivo (*Live Studio*)**: cronômetro regressivo de descanso série a série, ajuste rápido de carga do dia (`-2.5 kg` / `+2.5 kg`) e registro automático da sessão concluída.
* **Motor de Métricas e Recordes Pessoais (PRs)**:
  * Cálculo automático de **1RM Estimado** via fórmula de Epley ($\text{peso} \times (1 + \text{repetições} / 30)$).
  * Detecção automática de **Personal Records (PRs)** ao superar a melhor marca histórica de qualquer exercício, exibindo o ganho líquido em `kg`.
  * Matriz de consistência dos **últimos 90 dias**, ofensiva de dias consecutivos (*streak*) e volume total levantado nos últimos 7 dias.

---

## Arquitetura do Sistema

```mermaid
flowchart LR
    subgraph Frontend["frontend/ (Angular 19 + Signals + Tailwind)"]
        UI["Bento Grid & Live Studio UI"]
        AuthInt["Functional HTTP Interceptor (Bearer JWT)"]
    end

    subgraph Backend["backend/ (Spring Boot 3.3 / Java 21)"]
        Delivery["infrastructure.delivery (REST Controllers + RFC 7807 + OpenAPI)"]
        Security["infrastructure.security (Nimbus HS256 JWT + BCrypt Adapters)"]
        UseCases["core.usecases (Use Cases + Input/Output Ports)"]
        Domain["core.domain (Workout, WorkoutSession, User, Epley 1RM & PRs)"]
        Persistence["infrastructure.persistence (Spring Data JPA Adapters + Flyway)"]
    end

    subgraph Database["Infraestrutura"]
        PG[("PostgreSQL 16 / H2")]
    end

    UI --> AuthInt
    AuthInt -->|"REST JSON (/api/v1)"| Delivery
    Delivery --> UseCases
    UseCases --> Domain
    Security -.->|"implementa portas"| UseCases
    Persistence -.->|"implementa portas"| UseCases
    Persistence --> PG
```

### Estrutura do Monorepo

```text
pulseforge-api/
├── .github/workflows/ci.yml  # Pipeline CI (Maven + ArchUnit + Angular Build)
├── backend/                  # API Spring Boot 3.3 em Clean Architecture
│   ├── src/main/java/com/pulseforge/
│   │   ├── core/
│   │   │   ├── domain/       # Entidades, Value Objects e cálculos puros (zero frameworks)
│   │   │   └── usecases/     # Casos de uso e portas (interfaces) de entrada e saída
│   │   └── infrastructure/
│   │       ├── delivery/     # Controllers REST, DTOs Jakarta Validation e GlobalExceptionHandler
│   │       ├── persistence/  # Entidades JPA, Repositórios Spring Data e Adapters
│   │       ├── security/     # Adapters de JWT (Nimbus) e Hash de Senha (BCrypt)
│   │       └── configuration/# Beans de casos de uso, SecurityFilterChain e OpenAPI
│   ├── src/main/resources/   # Perfis YAML + Migrações SQL Flyway (V1 a V5)
│   └── Dockerfile            # Build multi-stage com execução JRE 21 non-root
├── frontend/                 # SPA Angular 19 Standalone + Signals + Tailwind CSS
│   ├── src/app/core/         # Models, Services e HTTP Interceptor funcional
│   ├── nginx.conf            # Gzip, SPA fallback e proxy reverso para /api
│   └── Dockerfile            # Build Node 22 -> Nginx 1.27 Alpine
└── docker-compose.yml        # Orquestração completa (PostgreSQL 16 + Backend + Frontend)
```

---

## Principais Decisões de Engenharia (ADRs)

### 1. Clean Architecture Governada por ArchUnit (`CleanArchitectureTest`)
Em vez de depender apenas de convenção de equipe, as fronteiras arquiteturais são verificadas automaticamente a cada `mvn test`:
* `core.domain` e `core.usecases` são **100% Java 21 puro** — o ArchUnit falha o build caso qualquer classe de `org.springframework..`, `jakarta..`, `org.hibernate..` ou `com.nimbusds..` seja importada no núcleo.
* `delivery`, `persistence` e `security` são proibidos de referenciar classes concretas `*UseCase`, acoplando-se exclusivamente às interfaces em `core.usecases.ports`.
* Objetos de paginação do Spring (`Page`, `Pageable`) não vazam para o domínio; o núcleo utiliza `PageQuery` e `PageResult<T>` próprios.

### 2. Autenticação Stateless com Spring Security 6 OAuth2 Resource Server
Em lugar de bibliotecas externas de terceiros, a emissão e validação de tokens JWT (`HS256`) utiliza o módulo oficial `spring-boot-starter-oauth2-resource-server` (`NimbusJwtEncoder` / `NimbusJwtDecoder`), isolado atrás da porta `TokenProvider` em `infrastructure.security`. Todas as consultas e mutações de treinos e sessões exigem o `userId` extraído da assinatura do token, garantindo isolamento *multi-tenant*.

### 3. Contratos de Erro Padronizados (RFC 7807 `ProblemDetail`)
Erros de validação de payload (`400`), violações de invariantes de domínio (`422`), conflitos de cadastro (`409`), credenciais inválidas/ausentes (`401`) e recursos inexistentes (`404`) respondem sempre no formato `application/problem+json` via `GlobalExceptionHandler` e `AuthenticationEntryPoint`.

### 4. Governança de Persistência e Prevenção de N+1
* `spring.jpa.open-in-view: false` desativado explicitamente para evitar queries acidentais na camada de serialização HTTP.
* `spring.jpa.hibernate.ddl-auto: validate` combinado com **Flyway** garante fidelidade estrita entre entidades JPA e o schema SQL versionado.
* Uso de `@EntityGraph` em buscas unitárias e `@BatchSize(size = 25)` + `@OrderBy("setOrder ASC")` nas coleções de séries para evitar o problema de *N+1 selects* e preservar a ordem exata dos exercícios no PostgreSQL.

---

## Principais Endpoints da API (`/api/v1`)

| Método | Rota | Autenticação | Descrição |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/v1/auth/demo` | Pública | Emite JWT instantâneo para a conta Demo pré-populada |
| `POST` | `/api/v1/auth/register` | Pública | Registra novo atleta com senha em BCrypt e retorna JWT |
| `POST` | `/api/v1/auth/login` | Pública | Autentica atleta existente e retorna JWT |
| `GET` | `/api/v1/exercises` | Bearer JWT | Lista catálogo de exercícios (filtro opcional `muscleGroup`) |
| `GET` | `/api/v1/workouts` | Bearer JWT | Lista fichas de treino paginadas do atleta autenticado |
| `POST` | `/api/v1/workouts` | Bearer JWT | Cria nova ficha e calcula volume/1RM estimado |
| `GET` | `/api/v1/workouts/{id}` | Bearer JWT | Detalha uma ficha específica do atleta |
| `PUT` | `/api/v1/workouts/{id}` | Bearer JWT | Atualiza ficha existente substituindo séries ordenadas |
| `DELETE` | `/api/v1/workouts/{id}` | Bearer JWT | Remove ficha do atleta |
| `POST` | `/api/v1/sessions` | Bearer JWT | Registra sessão executada e detecta novos PRs batidos |
| `GET` | `/api/v1/analytics/summary` | Bearer JWT | Retorna ofensiva (*streak*), volume de 7 dias, datas ativas (90d) e ranking de 1RM |

* **Documentação Interativa (Swagger UI)**: `http://localhost:8080/swagger-ui.html`

---

## Como Executar o Projeto

### Opção 1 — Subir Tudo com Docker Compose (PostgreSQL 16 + API + Angular/Nginx)

```bash
docker compose up --build
```

* Aplicação Web: `http://localhost:4200`
* Swagger UI: `http://localhost:8080/swagger-ui.html`

### Opção 2 — Execução de Desenvolvimento Local (Sem Docker)

O perfil padrão do backend utiliza H2 em modo de compatibilidade PostgreSQL e executa automaticamente todas as migrações e *seeds* do Flyway:

```bash
# Terminal 1 — Backend (porta 8080)
cd backend
mvn spring-boot:run
```

```bash
# Terminal 2 — Frontend Angular (porta 4200)
cd frontend
npm install
npm start
```

### Executando a Suíte de Testes (Domínio + UseCases + Integração + ArchUnit)

```bash
cd backend
mvn clean test
```
