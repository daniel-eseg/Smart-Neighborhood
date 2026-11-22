# Evidências (Partes III e IV)

Esta pasta é preenchida automaticamente pelos scripts. Gere as evidências na máquina da equipe antes da entrega:

| Passo | Comando (Windows) | Arquivo gerado | Evidência exigida |
|---|---|---|---|
| 1 | `scripts\rodar-testes.bat` | `testes-unitarios-saida.txt`, `surefire/<servico>/*` | Execução automatizada dos testes unitários e resultado (passou/falhou) |
| 2 | `scripts\iniciar-servicos.bat` | `inicializacao-usuarios.log`, `inicializacao-ocorrencias.log`, `inicializacao-reservas.log` | Inicialização independente dos 3 microsserviços |
| 3 | `scripts\testar-apis.bat` (com os 3 serviços rodando) | `testes-api.txt` | Consulta, cadastro/alteração, comunicação entre serviços, erros com código HTTP e falha de comunicação (503) |

No Linux/macOS, use os mesmos scripts com extensão `.sh`.

**Sugestão:** além dos arquivos, tire prints das 3 janelas mostrando `Started ...Application`, do `BUILD SUCCESS` dos testes e de algumas requisições no Postman. Salve os prints aqui em `evidencias/prints/`.
