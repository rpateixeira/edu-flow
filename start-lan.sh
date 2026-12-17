#!/usr/bin/env bash
set -eo pipefail

ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_PID=""
FRONTEND_PID=""
LOG_DIR="$ROOT/logs"

fail() {
  printf 'Erro: %s\n' "$*" >&2
  exit 1
}

stop_tree() {
  local pid="$1" child
  while read -r child; do
    [[ -z "$child" ]] || stop_tree "$child"
  done < <(ps -axo pid=,ppid= | awk -v parent="$pid" '$2 == parent { print $1 }')
  kill -TERM "$pid" 2>/dev/null || true
}

cleanup() {
  trap '' INT TERM
  [[ -z "$FRONTEND_PID" ]] || stop_tree "$FRONTEND_PID"
  [[ -z "$BACKEND_PID" ]] || stop_tree "$BACKEND_PID"
  [[ -z "$FRONTEND_PID" ]] || wait "$FRONTEND_PID" 2>/dev/null || true
  [[ -z "$BACKEND_PID" ]] || wait "$BACKEND_PID" 2>/dev/null || true
}

trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

if [[ -f "${NVM_DIR:-$HOME/.nvm}/nvm.sh" ]]; then
  source "${NVM_DIR:-$HOME/.nvm}/nvm.sh"
  nvm use 24.13.1 || fail 'Instale o Node 24.13.1 no nvm ou ative um Node compativel.'
fi

for tool in node npm java curl ps awk; do
  command -v "$tool" >/dev/null 2>&1 || fail "Ferramenta obrigatoria ausente: $tool"
done
node -e 'const [major, minor] = process.versions.node.split(".").map(Number);
  if (!((major === 20 && minor >= 19) || (major === 22 && minor >= 12) || major >= 24)) process.exit(1);' \
  || fail 'Ative Node 20.19+, 22.12+ ou 24+.'
JAVA_VERSION="$(java -version 2>&1)"
JAVA_MAJOR="$(printf '%s\n' "$JAVA_VERSION" | awk -F '"' '/version/ { split($2, v, "."); print v[1]; exit }')"
[[ "$JAVA_MAJOR" =~ ^[0-9]+$ && "$JAVA_MAJOR" -ge 25 ]] || fail 'O backend requer JDK 25 ou superior (confira JAVA_HOME).'
[[ -d "$ROOT/frontend/node_modules" ]] || fail 'Execute npm ci na pasta frontend antes de iniciar.'

LAN_IP="${LAN_IP:-}"
if [[ -z "$LAN_IP" ]]; then
  case "$(uname -s)" in
    Darwin)
      INTERFACE="$(route -n get default 2>/dev/null | awk '/interface:/ { print $2; exit }')"
      [[ -z "$INTERFACE" ]] || LAN_IP="$(ipconfig getifaddr "$INTERFACE" 2>/dev/null || true)"
      ;;
    Linux)
      command -v ip >/dev/null 2>&1 || fail 'Instale iproute2 ou informe LAN_IP manualmente.'
      LAN_IP="$(ip -4 route get 1.1.1.1 2>/dev/null | awk '{ for (i=1; i<=NF; i++) if ($i == "src") { print $(i+1); exit } }')"
      ;;
    *) fail 'Sistema nao suportado; use macOS ou Linux.' ;;
  esac
fi
[[ -n "$LAN_IP" ]] || fail 'IP da rede nao encontrado. Conecte ao Wi-Fi ou execute LAN_IP=192.168.x.x ./start-lan.sh.'

if command -v lsof >/dev/null 2>&1; then
  for port in 4200 8080; do
    if lsof -nP -iTCP:"$port" -sTCP:LISTEN >/dev/null 2>&1; then
      fail "Porta $port ocupada. Encerre o servico existente antes de iniciar."
    fi
  done
fi

node <<'NODE'
const net = require('node:net');
for (const port of [4200, 8080]) {
  const server = net.createServer();
  server.once('error', () => {
    console.error(`Erro: porta ${port} ocupada ou indisponivel. Encerre o servico existente antes de iniciar.`);
    process.exitCode = 1;
  });
  server.listen(port, '0.0.0.0', () => server.close());
}
NODE

mkdir -p -- "$LOG_DIR"
printf 'IP da maquina: %s\nFrontend na rede: http://%s:4200\n' "$LAN_IP" "$LAN_IP"
printf 'Iniciando... Logs: %s\n' "$LOG_DIR"
printf 'Atencao: acesso de desenvolvimento, sem autenticacao. Use apenas em rede confiavel.\n'
printf 'O backend usa banco H2 em memoria e recria os dados ao iniciar.\n'

(
  cd "$ROOT/backend"
  export EDUFLOW_LAN_ORIGIN="http://$LAN_IP:4200"
  exec ./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.address=0.0.0.0 --server.port=8080"
) >"$LOG_DIR/backend.log" 2>&1 &
BACKEND_PID=$!
(
  cd "$ROOT/frontend"
  exec node node_modules/@angular/cli/bin/ng.js serve --configuration lan --host 0.0.0.0 --port 4200
) >"$LOG_DIR/frontend.log" 2>&1 &
FRONTEND_PID=$!

wait_ready() {
  local url="$1" pid="$2" log="$3" attempt
  for ((attempt=0; attempt<180; attempt++)); do
    if ! kill -0 "$pid" 2>/dev/null; then
      tail -n 50 "$log"
      fail "Processo encerrou antes de responder: $url"
    fi
    if curl --noproxy '*' -fsS --max-time 2 "$url" >/dev/null 2>&1; then
      return
    fi
    sleep 1
  done
  tail -n 50 "$log"
  fail "Tempo esgotado aguardando: $url"
}

wait_ready http://127.0.0.1:8080/api/v1/school-units "$BACKEND_PID" "$LOG_DIR/backend.log"
wait_ready http://127.0.0.1:4200/ "$FRONTEND_PID" "$LOG_DIR/frontend.log"
wait_ready http://127.0.0.1:4200/api/v1/school-units "$FRONTEND_PID" "$LOG_DIR/frontend.log"
wait_ready "http://$LAN_IP:4200/api/v1/dashboard/overview" "$FRONTEND_PID" "$LOG_DIR/frontend.log"
printf '\nPronto! Acesse pelo Wi-Fi: http://%s:4200\n' "$LAN_IP"
printf 'Se necessario, permita conexoes de entrada na porta 4200 no firewall.\n'
printf 'Pressione Ctrl+C para encerrar frontend e backend.\n'

while kill -0 "$BACKEND_PID" 2>/dev/null && kill -0 "$FRONTEND_PID" 2>/dev/null; do
  sleep 2
done
tail -n 30 "$LOG_DIR/backend.log" "$LOG_DIR/frontend.log"
fail 'Um dos servicos encerrou.'
