# Testes das APIs REST e da comunicacao entre os microsservicos (Parte IV).
# Pre-requisito: os 3 servicos em execucao (scripts\iniciar-servicos.bat).
# Todas as requisicoes e respostas sao gravadas em evidencias\testes-api.txt
param([switch]$PularFalha)

$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent $PSScriptRoot
$log = Join-Path $raiz "evidencias\testes-api.txt"
New-Item -ItemType Directory -Force -Path (Split-Path $log) | Out-Null
$bodyFile = Join-Path $env:TEMP "sn-body.json"

$USU = "http://localhost:8081"
$OCO = "http://localhost:8082"
$RES = "http://localhost:8083"

function Escrever($texto) {
    Write-Host $texto
    Add-Content -Path $log -Value $texto -Encoding UTF8
}

# Executa uma requisicao com curl, registra comando + resposta e devolve o corpo como objeto
function Req($titulo, $metodo, $url, $corpo = $null) {
    Escrever ""
    Escrever ("=" * 90)
    Escrever ">>> $titulo"
    $curlArgs = @("-s", "-i", "-X", $metodo, $url)
    if ($corpo) {
        [System.IO.File]::WriteAllText($bodyFile, $corpo)
        $curlArgs += @("-H", "Content-Type: application/json", "--data-binary", "@$bodyFile")
        Escrever "curl -X $metodo $url -H `"Content-Type: application/json`" -d '$corpo'"
    } else {
        Escrever "curl -X $metodo $url"
    }
    Escrever ("-" * 90)
    $saida = (& curl.exe @args) -join "`n"
    Escrever $saida
    $json = ($saida -split "`n")[-1]
    try { return $json | ConvertFrom-Json } catch { return $null }
}

Set-Content -Path $log -Value "SMART NEIGHBORHOOD - Evidencias de teste das APIs - $(Get-Date -Format 'dd/MM/yyyy HH:mm:ss')" -Encoding UTF8

$sufixo = Get-Date -Format "HHmmss"
$dia = (Get-Date).AddDays(30 + (Get-Random -Maximum 300)).ToString("yyyy-MM-dd")

# 1. Inicializacao independente
Req "[INICIALIZACAO] usuarios-service respondendo (porta 8081)" GET "$USU/actuator/health" | Out-Null
Req "[INICIALIZACAO] ocorrencias-service respondendo (porta 8082)" GET "$OCO/actuator/health" | Out-Null
Req "[INICIALIZACAO] reservas-service respondendo (porta 8083)" GET "$RES/actuator/health" | Out-Null

# 2. Usuarios: consulta, cadastro, alteracao e erros
Req "[CONSULTA] Listar usuarios -> 200" GET "$USU/usuarios" | Out-Null
$maria = Req "[CADASTRO] Criar morador -> 201" POST "$USU/usuarios" "{`"nome`":`"Maria Souza`",`"email`":`"maria.$sufixo@email.com`",`"cpf`":`"333.333.333-33`",`"endereco`":`"Rua das Palmeiras, 7`",`"tipo`":`"MORADOR`"}"
Req "[ALTERACAO] Atualizar endereco do morador -> 200" PUT "$USU/usuarios/$($maria.id)" "{`"nome`":`"Maria Souza`",`"email`":`"maria.$sufixo@email.com`",`"cpf`":`"333.333.333-33`",`"endereco`":`"Rua das Palmeiras, 99`",`"tipo`":`"MORADOR`"}" | Out-Null
Req "[ERRO] Criar usuario com dados invalidos -> 400" POST "$USU/usuarios" "{`"nome`":`"`",`"email`":`"email-invalido`",`"tipo`":`"MORADOR`"}" | Out-Null
Req "[ERRO] Criar usuario com email ja cadastrado -> 409" POST "$USU/usuarios" "{`"nome`":`"Outro Carlos`",`"email`":`"carlos@email.com`",`"endereco`":`"Rua X, 1`",`"tipo`":`"MORADOR`"}" | Out-Null
Req "[ERRO] Buscar usuario inexistente -> 404" GET "$USU/usuarios/999" | Out-Null

# 3. Reservas (comunicacao reservas-service -> usuarios-service)
Req "[CONSULTA] Listar espacos -> 200" GET "$RES/espacos" | Out-Null
$reserva = Req "[COMUNICACAO] Carlos (id 2) reserva o Salao de Festas: reservas consulta GET /usuarios/2 -> 201" POST "$RES/reservas" "{`"espacoId`":1,`"moradorId`":2,`"inicio`":`"${dia}T18:00:00`",`"fim`":`"${dia}T22:00:00`"}"
Req "[ERRO] Alex (id 3) tenta reservar horario sobreposto -> 409" POST "$RES/reservas" "{`"espacoId`":1,`"moradorId`":3,`"inicio`":`"${dia}T20:00:00`",`"fim`":`"${dia}T23:00:00`"}" | Out-Null
Req "[COMUNICACAO/ERRO] Reserva para usuario inexistente (usuarios-service responde 404) -> 422" POST "$RES/reservas" "{`"espacoId`":1,`"moradorId`":999,`"inicio`":`"${dia}T08:00:00`",`"fim`":`"${dia}T10:00:00`"}" | Out-Null
Req "[ERRO] Administrador tentando reservar -> 403" POST "$RES/reservas" "{`"espacoId`":2,`"moradorId`":1,`"inicio`":`"${dia}T08:00:00`",`"fim`":`"${dia}T10:00:00`"}" | Out-Null
Req "[ERRO] Reserva com fim antes do inicio -> 422" POST "$RES/reservas" "{`"espacoId`":2,`"moradorId`":2,`"inicio`":`"${dia}T10:00:00`",`"fim`":`"${dia}T08:00:00`"}" | Out-Null
Req "[ERRO] Alex tenta cancelar reserva do Carlos -> 403" PUT "$RES/reservas/$($reserva.id)/cancelamento" "{`"moradorId`":3}" | Out-Null
Req "[ALTERACAO] Carlos cancela a propria reserva -> 200" PUT "$RES/reservas/$($reserva.id)/cancelamento" "{`"moradorId`":2}" | Out-Null
Req "[CONSULTA] Agenda do Salao de Festas -> 200" GET "$RES/reservas?espacoId=1" | Out-Null

# 4. Ocorrencias (comunicacao ocorrencias-service -> usuarios-service)
$oc = Req "[COMUNICACAO] Carlos registra ocorrencia: ocorrencias consulta GET /usuarios/2 -> 201" POST "$OCO/ocorrencias" "{`"descricao`":`"Vazamento de agua na rua`",`"foto`":`"vazamento.jpg`",`"localizacao`":`"Rua das Flores, 10`",`"moradorId`":2}"
Req "[ALTERACAO] Admin (id 1) muda status para EM_ANALISE -> 200" PUT "$OCO/ocorrencias/$($oc.id)/status" "{`"status`":`"EM_ANALISE`",`"adminId`":1}" | Out-Null
Req "[ERRO] Morador tenta alterar status -> 403" PUT "$OCO/ocorrencias/$($oc.id)/status" "{`"status`":`"RESOLVIDA`",`"adminId`":2}" | Out-Null
Req "[ERRO] Status retrocedendo EM_ANALISE -> ABERTA -> 422" PUT "$OCO/ocorrencias/$($oc.id)/status" "{`"status`":`"ABERTA`",`"adminId`":1}" | Out-Null
Req "[CONSULTA] Ocorrencias do morador 2 -> 200" GET "$OCO/ocorrencias?moradorId=2" | Out-Null
Req "[ERRO] Ocorrencia sem descricao -> 400" POST "$OCO/ocorrencias" "{`"descricao`":`"`",`"moradorId`":2}" | Out-Null

# 5. Falha de comunicacao (usuarios-service fora do ar)
if (-not $PularFalha) {
    Write-Host ""
    Write-Host "*** Para o teste de falha: feche a janela do usuarios-service (porta 8081) e pressione ENTER ***" -ForegroundColor Yellow
    Read-Host | Out-Null
    Req "[FALHA DE COMUNICACAO] Reserva com usuarios-service fora do ar -> 503" POST "$RES/reservas" "{`"espacoId`":3,`"moradorId`":2,`"inicio`":`"${dia}T12:00:00`",`"fim`":`"${dia}T14:00:00`"}" | Out-Null
    Req "[FALHA DE COMUNICACAO] Ocorrencia com usuarios-service fora do ar -> 503" POST "$OCO/ocorrencias" "{`"descricao`":`"Poste sem luz`",`"moradorId`":2}" | Out-Null
    Req "[INDEPENDENCIA] reservas-service continua atendendo consultas sem o usuarios-service -> 200" GET "$RES/espacos" | Out-Null
}

Escrever ""
Escrever "Fim dos testes. Evidencias salvas em: $log"
