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

As telas consomem os endpoints REST descritos em `../especis/backend-spec.md`. Erros da API são apresentados na interface; não há dados de demonstração em substituição a respostas REST do servidor.

## Notificações WebSocket

O sino exibe a última notificação fictícia recebida do endpoint `/start-websocket/demo`. O ponto indica uma mensagem não lida; caso a conexão seja perdida, o painel oferece reconexão. A mensagem é apenas uma simulação, não uma consulta financeira.

Em desenvolvimento local, o navegador conecta diretamente ao backend na porta 8080. Ao usar `../start-lan.sh`, o frontend utiliza o proxy de WebSocket na porta 4200. A URL é configurada por `webSocketUrl` nos arquivos de ambiente. Para acesso em HTTPS, configure um endpoint com TLS e suporte a WebSocket (`wss://`), ou um proxy HTTPS que encaminhe o upgrade ao backend; o backend local não oferece TLS.

## Configuração da API

A URL base fica centralizada em `src/environments/environment.ts`. Para usar outro ambiente, ajuste `apiBaseUrl`.
