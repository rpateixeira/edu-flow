# EduFlow — Backend

API administrativa para uma escola de educação infantil, implementada com Quarkus 4.0.1, Java 25, Hibernate ORM with Panache e H2.

## Requisitos

- JDK 25
- Maven Wrapper incluído no projeto

## Executar em desenvolvimento

```shell
./mvnw quarkus:dev
```

A API fica em `http://localhost:8080/api/v1`. O Swagger UI fica em `http://localhost:8080/q/swagger-ui`.

O banco H2 em memória é recriado na inicialização e populado por `src/main/resources/db/seed.sql`. O script contém dados fictícios básicos de unidade, salas, turmas, equipe, crianças, responsáveis, matrículas, frequência e diário. CORS está liberado apenas para `localhost:4200` e `127.0.0.1:4200`, usados pelo frontend local.

Para acesso pela rede local, `../start-lan.sh` configura automaticamente a origem adicional permitida via `EDUFLOW_LAN_ORIGIN`, usando o IP detectado e a porta 4200. Ao iniciar o backend manualmente, defina essa variável, por exemplo: `EDUFLOW_LAN_ORIGIN=http://192.168.15.4:4200 ./mvnw quarkus:dev`. Origens não configuradas continuam bloqueadas.

## Demonstração WebSocket

O endpoint `/start-websocket/{name}` envia ao cliente conectado uma notificação **fictícia** de pendência financeira. Enviar `consultar` pela mesma conexão repete a notificação; não há consulta ao banco nem identificação de aluno.

Com o backend em execução, experimente no console do navegador:

```javascript
const socket = new WebSocket('ws://localhost:8080/start-websocket/demo');
let recebidas = 0;
socket.onmessage = event => {
  console.log(JSON.parse(event.data));
  if (++recebidas === 1) socket.send('consultar');
  else socket.close();
};
```

O exemplo é apenas didático e não possui autenticação ou autorização; não o utilize para dados reais.

## Testes

```shell
./mvnw test
```

O projeto requer Java 25. Em máquinas com mais de um JDK instalado, defina `JAVA_HOME` para o JDK 25 antes de executar o wrapper.

## Organização

Os pacotes são agrupados por camada: `com.eduflow.domain` contém modelos, regras, serviços e contratos de repositório sem dependência de framework. `com.eduflow.infra` contém recursos REST, DTOs, adaptadores transacionais e implementações dos repositórios com Panache. Cada camada mantém subpacotes para os contextos `student`, `school`, `enrollment`, `attendance`, `dailyrecord` e `dashboard`.

Os adaptadores transacionais chamam serviços do domínio, que acessam dados por interfaces; as implementações de persistência mantêm os bloqueios necessários para matrícula e frequência. O domínio não utiliza entidades JPA nem objetos REST.

Os endpoints implementados seguem `../especis/backend-spec.md`. Para matrícula, frequência e ativações de turma, o backend valida as regras novamente dentro da transação; disponibilidade mostrada pelo frontend não substitui essa validação.
