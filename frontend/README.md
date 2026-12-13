# EduFlow — Frontend

Aplicação administrativa para gestão de uma escola de educação infantil, desenvolvida com Angular 21, PrimeNG e componentes standalone.

## Requisitos

- Node.js 20.19+, 22.12+ ou 24+
- npm
- API EduFlow disponível em `http://localhost:8080/api/v1`

## Executar localmente

```bash
npm install
npm start
```

A aplicação fica disponível em `http://localhost:4200`.

Para validar compilação e testes:

```bash
npm run build
npm test -- --watch=false
```

## Módulos

- Visão geral com indicadores e ocupação carregados do backend.
- Crianças e responsáveis, incluindo vínculo de responsáveis e perfil da criança.
- Matrículas com consulta de vagas, confirmação, histórico, transferência e cancelamento.
- Unidades, salas e turmas; equipe; frequência por sessão; diário de rotina.

As telas consomem os endpoints REST descritos em `../especis/backend-spec.md`. Erros da API são apresentados na interface; não há dados de demonstração em substituição a respostas do servidor.

## Configuração da API

A URL base fica centralizada em `src/environments/environment.ts`. Para usar outro ambiente, ajuste `apiBaseUrl`.
