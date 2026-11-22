#!/usr/bin/env bash
cd "$(dirname "$0")/.." || exit 1
for s in ${1:-usuarios ocorrencias reservas}; do
  pkill -f "$s-service" && echo "$s-service parado"
done
