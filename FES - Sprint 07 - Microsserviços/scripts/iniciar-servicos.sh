#!/usr/bin/env bash
# Inicia os 3 microsservicos em segundo plano, cada um como processo independente.
cd "$(dirname "$0")/.." || exit 1
mkdir -p evidencias
for s in usuarios ocorrencias reservas; do
  (cd "$s-service" && mvn -q spring-boot:run > "../evidencias/inicializacao-$s.log" 2>&1 & echo $! > "../evidencias/.$s.pid")
done
echo "Servicos iniciando: usuarios:8081 ocorrencias:8082 reservas:8083"
echo "Logs em evidencias/inicializacao-*.log | Para parar: scripts/parar-servicos.sh"
