# EduFlow

O **EduFlow** é um projeto demonstrativo de gestão escolar, criado para ilustrar conceitos de desenvolvimento de APIs e sua integração com um frontend web baseado em JavaScript/TypeScript, HTML e estilos SCSS.

A aplicação simula o cadastro de crianças, responsáveis, unidades escolares, salas, turmas e profissionais, além de fluxos de matrícula, frequência, diário de rotina e indicadores em um dashboard.

## Finalidade e dados

O projeto tem finalidade exclusivamente didática e **não trabalha com dados sensíveis reais**. Os registros de demonstração são fictícios e servem apenas para exercitar os fluxos da aplicação.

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
