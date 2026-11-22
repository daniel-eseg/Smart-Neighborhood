@echo off
REM Executa os testes das APIs (curl) e grava evidencias\testes-api.txt
REM Use "testar-apis.bat -PularFalha" para nao executar o teste de servico fora do ar.
powershell -ExecutionPolicy Bypass -File "%~dp0testar-apis.ps1" %*
pause
