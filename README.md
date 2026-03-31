# bip-teste-integrado

Solução completa do desafio técnico fullstack em camadas: banco de dados, EJB, backend REST e frontend Angular.

---

## Stack

| Camada | Tecnologia |
|---|---|
| Backend | Java 17, Spring Boot 3.2.5, Maven |
| EJB | Jakarta EJB 4.0 (`@Stateless`), Jakarta Persistence 3.1 |
| Banco (testes) | H2 in-memory |
| Frontend | Angular 17+, TypeScript, SCSS |
| Documentação | Springdoc OpenAPI 2.5 (Swagger UI) |

---

## Estrutura

```
bip-teste-integrado/
├── db/
│   ├── schema.sql          — tabela BENEFICIO (ID, NOME, DESCRICAO, VALOR, ATIVO, VERSION)
│   └── seed.sql            — 2 registros iniciais (Beneficio A: R$1000, Beneficio B: R$500)
├── ejb-module/             — biblioteca JAR com entidade JPA e serviço EJB
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/example/ejb/
│       │   ├── Beneficio.java          — entidade JPA com @Version (optimistic locking)
│       │   └── BeneficioEjbService.java — EJB @Stateless com CRUD e transferência
│       └── test/java/com/example/ejb/
│           └── BeneficioEjbServiceTest.java — 14 testes unitários (JUnit 5 + Mockito)
├── backend-module/         — aplicação Spring Boot que consome o ejb-module
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/example/backend/
│       │   │   ├── BackendApplication.java
│       │   │   ├── BeneficioController.java   — REST CRUD + /transfer
│       │   │   ├── GlobalExceptionHandler.java — mapeia exceções para HTTP 422
│       │   │   └── WebConfig.java             — CORS liberado para localhost:4200
│       │   └── resources/
│       │       ├── application.properties
│       │       └── db/schema.sql + seed.sql   — inicialização do H2
│       └── test/java/com/example/backend/
│           └── BeneficioControllerTest.java   — 9 testes de integração (@SpringBootTest + H2)
└── frontend/               — aplicação Angular standalone
    └── src/app/
        ├── core/
        │   ├── models/beneficio.model.ts
        │   └── services/beneficio.service.ts  — HttpClient centralizado
        ├── features/beneficios/
        │   ├── beneficio-list/    — listagem com exclusão
        │   ├── beneficio-form/    — criação e edição
        │   └── beneficio-transfer/ — formulário de transferência
        └── app.routes.ts          — rotas: /, /novo, /editar/:id, /transferir
```

---

## Como executar

### Pre-requisitos

- Java 17+
- Maven 3.8+
- Node.js 18+ e npm

### 1. Compilar e instalar o ejb-module

```bash
cd ejb-module
mvn clean install
```

### 2. Subir o backend

```bash
cd backend-module
mvn spring-boot:run
```

O backend sobe em `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Console H2: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:beneficiodb`)

### 3. Subir o frontend

```bash
cd frontend
npm install
npm start
```

O frontend sobe em `http://localhost:4200`.

---

## API REST

Base: `/api/v1/beneficios`

| Método | Endpoint | Descrição | Status de sucesso |
|---|---|---|---|
| GET | `/` | Lista todos os benefícios | 200 |
| GET | `/{id}` | Busca por ID | 200 / 404 |
| POST | `/` | Cria novo benefício | 201 |
| PUT | `/{id}` | Atualiza benefício existente | 200 |
| DELETE | `/{id}` | Remove benefício | 204 |
| POST | `/transfer?fromId=&toId=&amount=` | Transfere valor entre benefícios | 204 |

Erros de negócio retornam `422 Unprocessable Entity` com mensagem descritiva.

---

## Correção do Bug no EJB

O método `transfer()` original tinha três problemas:

| Problema | Solução aplicada |
|---|---|
| Sem validação de null em `fromId`, `toId`, `amount` | `IllegalArgumentException` lançada antes de qualquer acesso ao banco |
| Sem validação de saldo | Verificação `from.getValor().compareTo(amount) < 0` antes do débito |
| Sem locking (race condition) | `LockModeType.PESSIMISTIC_WRITE` no `em.find()` + `@Version` na entidade |

A coluna `VERSION BIGINT DEFAULT 0` já existia no schema — foi mapeada com `@Version` na entidade `Beneficio`.

---

## Testes

### EJB (unitários)

```bash
cd ejb-module
mvn test
```

14 casos de teste cobrindo: transferência com sucesso, valores exatos, nulls, amount negativo/zero, origem/destino não encontrados, saldo insuficiente, findAll, findById, save (persist e merge), delete.

### Backend (integração)

```bash
cd backend-module
mvn test
```

9 casos de teste com `@SpringBootTest` + H2 real (sem mocks do EJB), cobrindo todos os endpoints incluindo cenários de erro.

---

## Decisões de arquitetura

- **EJB sem servidor de aplicação:** `BeneficioEjbService` mantém `@Stateless` (requisito do desafio) e adiciona `@Component` para que o Spring Boot o gerencie como bean. O `@PersistenceContext` é resolvido pelo Spring Data JPA.
- **Sem DTOs:** a entidade `Beneficio` é exposta diretamente na API, pois o projeto não exigia desacoplamento adicional.
- **H2 em memória:** usado tanto no runtime (desenvolvimento) quanto nos testes de integração, inicializado via `spring.sql.init.*` com os mesmos `schema.sql` e `seed.sql` do diretório `db/`.
- **CORS:** `WebConfig` libera `http://localhost:4200` para todos os métodos e headers, permitindo comunicação direta Angular → Spring Boot.
