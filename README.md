# EduFlow

[Português](#eduflow) | [English](#english)

O **EduFlow** é um projeto demonstrativo de gestão escolar, criado para ilustrar conceitos de desenvolvimento de APIs e sua integração com um frontend web baseado em JavaScript/TypeScript, HTML e estilos SCSS.

A aplicação simula o cadastro de crianças, responsáveis, unidades escolares, salas, turmas e profissionais, além de fluxos de matrícula, frequência, diário de rotina e indicadores em um dashboard.

## Finalidade e dados

O projeto tem finalidade exclusivamente didática e busca ilustrar conceitos de desenvolvimento de software, frameworks e arquitetura. **Não trabalha com dados sensíveis reais**: os registros de demonstração são fictícios e servem apenas para exercitar os fluxos da aplicação.

Embora as telas simulem informações como nomes, datas de nascimento e contatos, não devem ser inseridos dados pessoais reais, especialmente de crianças. A aplicação não se destina ao uso em produção nem representa uma solução de conformidade com a legislação de proteção de dados.

O banco H2 é executado em memória, recriado na inicialização e preenchido com dados fictícios pelo script `backend/src/main/resources/db/seed.sql`.

## Tecnologias

### Frontend

| Tecnologia | Versão declarada | Utilização |
| --- | --- | --- |
| Angular | 21.2.x | Componentes, rotas e formulários reativos |
| TypeScript | 5.9.x | Código da aplicação, compilado para JavaScript |
| HTML e SCSS | — | Templates e estilos da interface |
| PrimeNG | 21.1.x | Componentes visuais, tabelas, modais e combos |
| PrimeIcons e temas PrimeUIX | 7.x e 2.x | Ícones e tema visual |
| RxJS | 7.8.x | Fluxos assíncronos e integração HTTP |
| Chart.js | 4.6.x | Gráficos |
| Vitest e jsdom | 4.x e 28.x | Testes de componentes e serviços |

O ambiente de desenvolvimento utiliza Node.js e npm. O script de inicialização utiliza Node.js **24.13.1** via nvm quando disponível.

### Backend

| Tecnologia | Versão | Utilização |
| --- | --- | --- |
| **Java / JDK** | **25** | Linguagem e plataforma de execução |
| Quarkus | 4.0.1 | Framework da API |
| Quarkus REST e Jackson | Gerenciada pelo Quarkus | Endpoints REST e serialização JSON |
| Hibernate ORM com Panache | Gerenciada pelo Quarkus | Persistência e acesso aos dados |
| H2 | Gerenciada pelo Quarkus | Banco de dados em memória |
| Hibernate Validator | Gerenciada pelo Quarkus | Validação dos dados recebidos |
| SmallRye OpenAPI / Swagger UI | Gerenciada pelo Quarkus | Documentação da API |
| SmallRye Health | Gerenciada pelo Quarkus | Health checks, incluindo a conexão com o banco |
| Quarkus WebSockets | Gerenciada pelo Quarkus | Comunicação via WebSocket |
| Quarkus JUnit e REST Assured | Gerenciada pelo Quarkus | Testes automatizados e de endpoints |
| Maven Wrapper | Incluído no projeto | Build, dependências e execução |

As versões exatas das dependências do frontend são resolvidas pelo `frontend/package-lock.json`. No backend, as versões gerenciadas são definidas pela plataforma Quarkus no `backend/pom.xml`.

## Organização

```text
edu-flow/
├── backend/       # API Quarkus (artifactId: edu-bff)
├── frontend/      # Aplicação Angular
├── especis/       # Especificações e documentação dos fluxos
└── start-lan.sh   # Script auxiliar de execução em rede local
```

O backend separa regras de domínio de recursos REST, DTOs e persistência. O frontend consome a API por HTTP com mensagens JSON. As regras de negócio são verificadas no servidor, mesmo quando também existem validações na interface.

## Executar localmente

Requisitos: **JDK 25**, Node.js compatível com Angular 21 e npm.

Em um terminal, inicie o backend:

```bash
cd backend
./mvnw quarkus:dev
```

Em outro terminal, instale as dependências e inicie o frontend:

```bash
cd frontend
npm ci
npm start
```

| Recurso | Endereço |
| --- | --- |
| Frontend | http://localhost:4200 |
| API | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/q/swagger-ui |
| Health check geral | http://localhost:8080/q/health |
| Prontidão e conexão com H2 | http://localhost:8080/q/health/ready |
| Liveness | http://localhost:8080/q/health/live |

## Testes

Backend:

```bash
cd backend
./mvnw test
```

Frontend:

```bash
cd frontend
npm test -- --watch=false
```

---

## English

**EduFlow** is a demonstration school management project designed to illustrate API development concepts and integration with a web frontend built with JavaScript/TypeScript, HTML, and SCSS.

The application simulates managing children, guardians, school units, classrooms, class groups, and staff, as well as enrollment, attendance, daily activity records, and dashboard indicators.

### Purpose and data

This project is intended exclusively for educational purposes and aims to illustrate software development, frameworks, and architecture concepts. It **does not use real sensitive data**: all demonstration records are fictional and are used only to exercise application workflows.

Although the interface simulates information such as names, dates of birth, and contact details, do not enter real personal data, especially children's data. This application is not intended for production use and does not constitute a data protection compliance solution.

The H2 database runs in memory, is recreated on application startup, and is populated with fictional data from `backend/src/main/resources/db/seed.sql`.

### Technology stack

#### Frontend

| Technology | Declared version | Purpose |
| --- | --- | --- |
| Angular | 21.2.x | Components, routing, and reactive forms |
| TypeScript | 5.9.x | Application code compiled to JavaScript |
| HTML and SCSS | — | Templates and interface styling |
| PrimeNG | 21.1.x | UI components, tables, dialogs, and dropdowns |
| PrimeIcons and PrimeUIX themes | 7.x and 2.x | Icons and visual theme |
| RxJS | 7.8.x | Asynchronous flows and HTTP integration |
| Chart.js | 4.6.x | Charts |
| Vitest and jsdom | 4.x and 28.x | Component and service tests |

The development environment uses Node.js and npm. The startup script selects Node.js **24.13.1** through nvm when available.

#### Backend

| Technology | Version | Purpose |
| --- | --- | --- |
| **Java / JDK** | **25** | Programming language and runtime |
| Quarkus | 4.0.1 | API framework |
| Quarkus REST and Jackson | Managed by Quarkus | REST endpoints and JSON serialization |
| Hibernate ORM with Panache | Managed by Quarkus | Persistence and data access |
| H2 | Managed by Quarkus | In-memory database |
| Hibernate Validator | Managed by Quarkus | Request validation |
| SmallRye OpenAPI / Swagger UI | Managed by Quarkus | API documentation |
| SmallRye Health | Managed by Quarkus | Health checks, including database connectivity |
| Quarkus WebSockets | Managed by Quarkus | WebSocket communication |
| Quarkus JUnit and REST Assured | Managed by Quarkus | Automated and endpoint tests |
| Maven Wrapper | Included in the project | Build, dependency management, and execution |

Exact frontend dependency versions are resolved in `frontend/package-lock.json`. Backend dependency versions are managed by the Quarkus platform declared in `backend/pom.xml`.

### Project structure

```text
edu-flow/
├── backend/       # Quarkus API (artifactId: edu-bff)
├── frontend/      # Angular application
├── especis/       # Specifications and workflow documentation
└── start-lan.sh   # Local network startup script
```

The backend separates domain rules from REST resources, DTOs, and persistence. The frontend communicates with the API over HTTP using JSON. Business rules are validated on the server, even when the interface also performs validation.

### Running locally

Requirements: **JDK 25**, a Node.js version compatible with Angular 21, and npm.

Start the backend in one terminal:

```bash
cd backend
./mvnw quarkus:dev
```

In another terminal, install dependencies and start the frontend:

```bash
cd frontend
npm ci
npm start
```

| Resource | URL |
| --- | --- |
| Frontend | http://localhost:4200 |
| API | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/q/swagger-ui |
| Overall health | http://localhost:8080/q/health |
| Readiness and H2 connectivity | http://localhost:8080/q/health/ready |
| Liveness | http://localhost:8080/q/health/live |

### Tests

Backend:

```bash
cd backend
./mvnw test
```

Frontend:

```bash
cd frontend
npm test -- --watch=false
```
