# Reactive Bingo API

API reativa para jogo de Bingo construída com **Spring WebFlux**, **MongoDB Reactive** e **Java 17**, desenvolvida como projeto final da Formação Programação Reativa com Spring WebFlux (DIO).

---

## 🚀 Tecnologias

| Camada | Tecnologia |
|--------|------------|
| **Linguagem** | Java 17 (Records) |
| **Framework Web** | Spring Boot 3.2 + Spring WebFlux (Reactive) |
| **Banco de Dados** | MongoDB Reactive (Spring Data MongoDB Reactive) |
| **Build** | Gradle 8.5 (Wrapper) |
| **Mapeamento** | MapStruct 1.5 (compile-time) |
| **Validação** | Bean Validation (Hibernate Validator) |
| **Documentação** | SpringDoc OpenAPI 3 (Swagger UI) |
| **Testes** | JUnit 5, Mockito, StepVerifier, Testcontainers, GreenMail, MockWebServer |
| **Dados de Teste** | JavaFaker (DataFaker) |
| **Containerização** | Docker + Docker Compose (multi-stage) |
| **Observabilidade** | Spring Boot Actuator + Micrometer |

---

## 🏗️ Arquitetura

```
src/main/java/com/dio/bingo
├── config           # Configurações (Mongo, Jackson, Rotas WebFlux)
├── document         # Documentos MongoDB (@Document, Records)
├── dto
│   ├── request      # DTOs de entrada (@Valid)
│   └── response     # DTOs de saída (Records imutáveis)
├── exception        # Hierarquia de exceções + Handlers ordenados (@Order)
├── factory          # FactoryBot para testes (JavaFaker)
├── handler          # Router Functions (Functional Endpoints)
├── mapper           # MapStruct Mappers (componentModel=spring)
├── repository       # ReactiveMongoRepository + @Query customizadas
├── service          # Regras de negócio (Mono/Flux, operadores reativos)
├── util             # Utilitários (Retry, etc.)
└── extension        # JUnit 5 Extensions (MailServer, WebServer)
```

---

## 📦 Domínio

### Entidades (Documents)

| Documento | Descrição |
|-----------|-----------|
| `PlayerDocument` | Jogador (nome, email único) |
| `RoundDocument` | Rodada de Bingo (status: WAITING → IN_PROGRESS → FINISHED) |
| `BingoCardDocument` | Cartela 5x5 com números, grid, marcações e verificação de BINGO |

### Fluxo do Jogo

```
1. POST /players              → Criar jogadores
2. POST /rounds               → Criar rodada (WAITING)
3. POST /rounds/{id}/cards    → Gerar cartelas para jogadores
4. POST /rounds/{id}/start    → Iniciar rodada (IN_PROGRESS)
5. POST /rounds/{id}/draw     → Sortear números (um por vez)
6. GET  /rounds/{id}/winners  → Verificar vencedores (BINGO!)
7. POST /rounds/{id}/finish   → Finalizar rodada (FINISHED)
```

---

## 🛠️ Como Executar

### Pré-requisitos
- Java 17+
- Docker + Docker Compose
- Gradle 8.5 (ou usar wrapper)

### Via Docker Compose (Recomendado)

```bash
# Subir toda a stack (API + MongoDB + Mailcatcher)
docker-compose up --build

# API: http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
# Mailcatcher UI: http://localhost:1080
# MongoDB: mongodb://localhost:27017
```

### Local (Desenvolvimento)

```bash
# 1. Subir apenas dependências
docker-compose up -d mongodb mailcatcher

# 2. Executar aplicação
./gradlew bootRun

# Ou com perfil de teste
./gradlew bootRun --args='--spring.profiles.active=test'
```

### Testes

```bash
# Todos os testes
./gradlew test

# Com relatório de cobertura (JaCoCo)
./gradlew jacocoTestReport
# Relatório em: build/reports/jacoco/test/html/index.html
```

---

## 📚 Endpoints (API)

### Players
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/players` | Criar jogador |
| GET | `/players` | Listar todos |
| GET | `/players/on-demand` | Busca paginada com filtros |
| GET | `/players/{id}` | Buscar por ID |
| PUT | `/players/{id}` | Atualizar |
| DELETE | `/players/{id}` | Deletar |

### Rounds
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/rounds` | Criar rodada |
| GET | `/rounds` | Listar todas |
| GET | `/rounds/on-demand` | Busca paginada com filtros |
| GET | `/rounds/{id}` | Buscar por ID |
| PUT | `/rounds/{id}` | Atualizar |
| DELETE | `/rounds/{id}` | Deletar |
| POST | `/rounds/{id}/start` | Iniciar rodada |
| POST | `/rounds/{id}/finish` | Finalizar rodada |

### Cards
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/rounds/{roundId}/cards` | Gerar cartela |
| GET | `/cards/{id}` | Buscar cartela |
| GET | `/rounds/{roundId}/cards` | Cartelas da rodada |
| GET | `/players/{playerId}/cards` | Cartelas do jogador |
| POST | `/cards/{id}/mark/{number}` | Marcar número |

### Draw (Sorteio)
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/rounds/{roundId}/draw` | Sortear número |
| GET | `/rounds/{roundId}/status` | Status da rodada |
| GET | `/rounds/{roundId}/winners` | Cartelas vencedoras (BINGO) |
| GET | `/rounds/{roundId}/drawn-numbers` | Números sorteados |

---

## 🧪 Padrões de Teste

### FactoryBot (JavaFaker)
```java
// Uso nos testes
PlayerRequest request = PlayerFactory.playerRequest();
RoundDocument round = RoundFactory.roundDocumentInProgress("Nome", 10, 5, 75);
CardGenerateRequest cardReq = CardFactory.cardGenerateRequest("player-1", round);
```

### JUnit 5 Extensions
```java
@ExtendWith({MailServerExtension.class, WebServerExtension.class})
class MeuTeste {
    @MockWebServerUrl String baseUrl;  // Injeta URL do MockWebServer
    // MailFolder inbox disponível via GreenMail
}
```

### StepVerifier (Reactive Streams)
```java
StepVerifier.create(service.findById("1"))
    .assertNext(response -> assertThat(response.getName()).isEqualTo("John"))
    .verifyComplete();
```

### WebTestClient (Integration)
```java
webTestClient.post().uri("/players")
    .contentType(MediaType.APPLICATION_JSON)
    .bodyValue(request)
    .exchange()
    .expectStatus().isOk()
    .expectBody()
    .jsonPath("$.name").isEqualTo("John");
```

---

## 🐳 Docker

### Multi-stage Build
```dockerfile
# Build stage (Gradle + JDK 17)
FROM gradle:8.5-jdk17 AS builder
# ... cache de dependências, build

# Runtime stage (JRE 17 Alpine)
FROM eclipse-temurin:17-jre-alpine
# ... usuário non-root, porta 8080 + debug 5005
```

### Debug Remoto (IntelliJ/VS Code)
- Porta: **5005**
- Configuração: `Remote JVM Debug` → `localhost:5005`

---

## 📋 Validações & Regras de Negócio

| Regra | Implementação |
|-------|---------------|
| Email único | `@Email` + `findByEmail` antes de save |
| MongoDB ID válido | `@MongoId` (regex `^[0-9a-fA-F]{24}$`) |
| Cartela: números únicos | `Set` + validação `size()` |
| Cartela: range 1-N | Validação no `CardService` |
| Overlap máx 15% | `validateOverlap()` comparando cartelas existentes |
| BINGO: linha/coluna/diagonal | `checkCompletion()` em `CardService` |
| Uma cartela por jogador/rodada | `findByPlayerIdAndRoundId` |
| Sorteio só em IN_PROGRESS | Verificação de status no `DrawService` |

---

## 📧 Notificações (Email)

Envio assíncrono (fire-and-forget) com retry:
- **Winner notification** → Quando cartela completa BINGO
- **Round started** → Rodada iniciada
- **Round finished** → Rodada finalizada
- **Card generated** → Cartela criada

Configuração via `application.yml` / `application-docker.yml` (Mailcatcher para dev).

---

## 📊 Observabilidade

- **Health**: `GET /actuator/health`
- **Metrics**: `GET /actuator/metrics`
- **Prometheus**: `GET /actuator/prometheus`
- **Swagger UI**: `GET /swagger-ui.html`
- **OpenAPI Spec**: `GET /v3/api-docs`

---

## 👨‍💻 Autor

**Enzo Vieira**  
Estudante de Análise e Desenvolvimento de Sistemas (5º semestre) — UniBF  
São Paulo, Brasil

- **LinkedIn**: [linkedin.com/in/enzovieira](https://linkedin.com/in/enzovieira)
- **Email**: enzovieira.trabalho@outlook.com
- **GitHub**: [@EnzoVieira3012](https://github.com/EnzoVieira3012)

---

## 📝 Licença

Projeto educacional — Formação Programação Reativa com Spring WebFlux (DIO).

---

> *"O trabalho é a realização do possível."* — Maira Kalman