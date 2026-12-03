# PulseForge — Progressive Overload & Workout Platform

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=spring&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-19-DD0031?logo=angular&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-3.4-06B6D4?logo=tailwindcss&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![ArchUnit](https://img.shields.io/badge/Architecture-ArchUnit_Verified-2563EB)

Plataforma Full-Stack para **gestão de fichas de treino e acompanhamento de sobrecarga progressiva** (volume total, tempo de descanso e estimativa de 1RM via fórmula de Epley), estruturada em **Monorepo** com **Clean Architecture** no backend e **Angular (Standalone + Signals + Tailwind CSS)** no frontend.

---

## Estrutura do Monorepo

```text
pulseforge-api/
├── backend/                  # API Spring Boot 3.3 (Java 21) em Clean Architecture
│   ├── src/main/java/com/pulseforge/
│   │   ├── core/domain/      # Entidades e cálculos de domínio puro (zero frameworks)
│   │   ├── core/usecases/    # Casos de uso + Portas de entrada/saída
│   │   └── infrastructure/   # Adapters REST (RFC 7807), JPA, Flyway, OpenAPI, Wiring
│   └── src/test/java/        # Testes de Arquitetura (ArchUnit), Domínio, UseCases e Integração
├── frontend/                 # SPA Angular 19 + Signals + Tailwind CSS (Dark Fitness UI)
└── docker-compose.yml        # PostgreSQL 16 pronto para ambiente local
```

---

## Diferenciais de Engenharia (Backend)

* **Clean Architecture Verificada por Testes (`CleanArchitectureTest`)**:
  * O pacote `core` (`domain` + `usecases`) é **100% Java puro**: o ArchUnit bloqueia qualquer import de `org.springframework..`, `jakarta..` ou `org.hibernate..`.
  * Controllers (`delivery`) e Repositórios JPA (`persistence`) dependem exclusivamente das **interfaces de porta** (`ports`), nunca das implementações concretas dos casos de uso.
* **Domínio Rico (`Workout` & `ExerciseSet`)**:
  * Agregado imutável com cálculo nativo de **Volume Total ($\text{reps} \times \text{carga}$)** e **1RM Estimado (Fórmula de Epley)**.
  * Paginação desacoplada (`PageQuery` / `PageResult`) impedindo que `org.springframework.data.domain.Page` vaze para o núcleo.
* **Tratamento Padronizado de Erros (RFC 7807 `ProblemDetail`)**:
  * `GlobalExceptionHandler` traduz falhas de Bean Validation (`400 Bad Request`), invariantes de domínio (`422 Unprocessable Entity`) e recursos ausentes (`404 Not Found`) para `application/problem+json`.
* **Persistência & Governança de Banco**:
  * Migrações SQL versionadas com **Flyway** (`V1` schema + `V2` seed de desenvolvimento), `open-in-view: false`, `ddl-auto: validate`, `@EntityGraph` e `@BatchSize` contra N+1 queries.

---

## Como Executar Localmente

### 1. Backend (Spring Boot)

**Modo rápido (H2 em modo de compatibilidade PostgreSQL + Flyway + Seed automático):**
```bash
cd backend
mvn spring-boot:run
```

**Modo PostgreSQL 16 via Docker:**
```bash
docker compose up -d
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

* **API Base URL**: `http://localhost:8080/api/v1/workouts`
* **Swagger UI (OpenAPI 3)**: `http://localhost:8080/swagger-ui.html`
* **Healthcheck**: `http://localhost:8080/actuator/health`

### 2. Frontend (Angular + Tailwind CSS)

```bash
cd frontend
npm install
npm start
```

* Acesse em `http://localhost:4200`

### 3. Executar Testes (Unitários + Integração + ArchUnit)

```bash
cd backend
mvn clean test
```
