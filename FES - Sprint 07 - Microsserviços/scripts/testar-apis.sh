#!/usr/bin/env bash
# Testes das APIs REST e da comunicacao entre os microsservicos (Parte IV).
# Pre-requisito: os 3 servicos em execucao (scripts/iniciar-servicos.sh).
# Uso: scripts/testar-apis.sh [--pular-falha]
cd "$(dirname "$0")/.." || exit 1
mkdir -p evidencias
LOG=evidencias/testes-api.txt
USU=http://localhost:8081; OCO=http://localhost:8082; RES=http://localhost:8083

log() { echo "$1" | tee -a "$LOG"; }
ULTIMO_CORPO=""
req() { # titulo metodo url [json]
  log ""; log "$(printf '=%.0s' {1..90})"; log ">>> $1"
  if [ -n "$4" ]; then
    log "curl -X $2 $3 -H \"Content-Type: application/json\" -d '$4'"
    saida=$(curl -s -i -X "$2" "$3" -H "Content-Type: application/json" -d "$4")
  else
    log "curl -X $2 $3"
    saida=$(curl -s -i -X "$2" "$3")
  fi
  log "$(printf -- '-%.0s' {1..90})"; log "$saida"
  ULTIMO_CORPO=$(echo "$saida" | tail -n 1)
}
id_do_ultimo() { echo "$ULTIMO_CORPO" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2; }

echo "SMART NEIGHBORHOOD - Evidencias de teste das APIs - $(date '+%d/%m/%Y %H:%M:%S')" > "$LOG"
SUF=$(date +%H%M%S)
DIA=$(date -d "+$((30 + RANDOM % 300)) days" +%F 2>/dev/null || date -v+$((30 + RANDOM % 300))d +%F)

req "[INICIALIZACAO] usuarios-service (8081)" GET "$USU/actuator/health"
req "[INICIALIZACAO] ocorrencias-service (8082)" GET "$OCO/actuator/health"
req "[INICIALIZACAO] reservas-service (8083)" GET "$RES/actuator/health"

req "[CONSULTA] Listar usuarios -> 200" GET "$USU/usuarios"
req "[CADASTRO] Criar morador -> 201" POST "$USU/usuarios" "{\"nome\":\"Maria Souza\",\"email\":\"maria.$SUF@email.com\",\"cpf\":\"333.333.333-33\",\"endereco\":\"Rua das Palmeiras, 7\",\"tipo\":\"MORADOR\"}"
MARIA=$(id_do_ultimo)
req "[ALTERACAO] Atualizar endereco do morador -> 200" PUT "$USU/usuarios/$MARIA" "{\"nome\":\"Maria Souza\",\"email\":\"maria.$SUF@email.com\",\"cpf\":\"333.333.333-33\",\"endereco\":\"Rua das Palmeiras, 99\",\"tipo\":\"MORADOR\"}"
req "[ERRO] Criar usuario com dados invalidos -> 400" POST "$USU/usuarios" '{"nome":"","email":"email-invalido","tipo":"MORADOR"}'
req "[ERRO] Criar usuario com email ja cadastrado -> 409" POST "$USU/usuarios" '{"nome":"Outro Carlos","email":"carlos@email.com","endereco":"Rua X, 1","tipo":"MORADOR"}'
req "[ERRO] Buscar usuario inexistente -> 404" GET "$USU/usuarios/999"

req "[CONSULTA] Listar espacos -> 200" GET "$RES/espacos"
req "[COMUNICACAO] Carlos (id 2) reserva o Salao: reservas consulta GET /usuarios/2 -> 201" POST "$RES/reservas" "{\"espacoId\":1,\"moradorId\":2,\"inicio\":\"${DIA}T18:00:00\",\"fim\":\"${DIA}T22:00:00\"}"
RESERVA=$(id_do_ultimo)
req "[ERRO] Alex (id 3) tenta reservar horario sobreposto -> 409" POST "$RES/reservas" "{\"espacoId\":1,\"moradorId\":3,\"inicio\":\"${DIA}T20:00:00\",\"fim\":\"${DIA}T23:00:00\"}"
req "[COMUNICACAO/ERRO] Reserva para usuario inexistente -> 422" POST "$RES/reservas" "{\"espacoId\":1,\"moradorId\":999,\"inicio\":\"${DIA}T08:00:00\",\"fim\":\"${DIA}T10:00:00\"}"
req "[ERRO] Administrador tentando reservar -> 403" POST "$RES/reservas" "{\"espacoId\":2,\"moradorId\":1,\"inicio\":\"${DIA}T08:00:00\",\"fim\":\"${DIA}T10:00:00\"}"
req "[ERRO] Reserva com fim antes do inicio -> 422" POST "$RES/reservas" "{\"espacoId\":2,\"moradorId\":2,\"inicio\":\"${DIA}T10:00:00\",\"fim\":\"${DIA}T08:00:00\"}"
req "[ERRO] Alex tenta cancelar reserva do Carlos -> 403" PUT "$RES/reservas/$RESERVA/cancelamento" '{"moradorId":3}'
req "[ALTERACAO] Carlos cancela a propria reserva -> 200" PUT "$RES/reservas/$RESERVA/cancelamento" '{"moradorId":2}'
req "[CONSULTA] Agenda do Salao de Festas -> 200" GET "$RES/reservas?espacoId=1"

req "[COMUNICACAO] Carlos registra ocorrencia: ocorrencias consulta GET /usuarios/2 -> 201" POST "$OCO/ocorrencias" '{"descricao":"Vazamento de agua na rua","foto":"vazamento.jpg","localizacao":"Rua das Flores, 10","moradorId":2}'
OC=$(id_do_ultimo)
req "[ALTERACAO] Admin (id 1) muda status para EM_ANALISE -> 200" PUT "$OCO/ocorrencias/$OC/status" '{"status":"EM_ANALISE","adminId":1}'
req "[ERRO] Morador tenta alterar status -> 403" PUT "$OCO/ocorrencias/$OC/status" '{"status":"RESOLVIDA","adminId":2}'
req "[ERRO] Status retrocedendo EM_ANALISE -> ABERTA -> 422" PUT "$OCO/ocorrencias/$OC/status" '{"status":"ABERTA","adminId":1}'
req "[CONSULTA] Ocorrencias do morador 2 -> 200" GET "$OCO/ocorrencias?moradorId=2"
req "[ERRO] Ocorrencia sem descricao -> 400" POST "$OCO/ocorrencias" '{"descricao":"","moradorId":2}'

if [ "$1" != "--pular-falha" ]; then
  scripts/parar-servicos.sh usuarios; sleep 3
  req "[FALHA DE COMUNICACAO] Reserva com usuarios-service fora do ar -> 503" POST "$RES/reservas" "{\"espacoId\":3,\"moradorId\":2,\"inicio\":\"${DIA}T12:00:00\",\"fim\":\"${DIA}T14:00:00\"}"
  req "[FALHA DE COMUNICACAO] Ocorrencia com usuarios-service fora do ar -> 503" POST "$OCO/ocorrencias" '{"descricao":"Poste sem luz","moradorId":2}'
  req "[INDEPENDENCIA] reservas-service continua atendendo consultas -> 200" GET "$RES/espacos"
fi
log ""; log "Fim dos testes. Evidencias salvas em: $LOG"
