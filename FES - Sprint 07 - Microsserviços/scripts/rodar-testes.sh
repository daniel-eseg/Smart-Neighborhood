#!/usr/bin/env bash
# Executa os testes unitarios dos 3 microsservicos e salva as evidencias.
cd "$(dirname "$0")/.." || exit 1
mkdir -p evidencias/surefire
mvn -B test 2>&1 | tee evidencias/testes-unitarios-saida.txt
for s in usuarios ocorrencias reservas; do
  mkdir -p "evidencias/surefire/$s-service"
  cp "$s-service"/target/surefire-reports/*.{txt,xml} "evidencias/surefire/$s-service/" 2>/dev/null
done
echo "Saida: evidencias/testes-unitarios-saida.txt | Relatorios: evidencias/surefire/"
