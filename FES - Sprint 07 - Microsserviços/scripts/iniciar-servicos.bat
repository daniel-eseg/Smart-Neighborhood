@echo off
REM Inicia cada microsservico em uma janela propria (execucao independente).
REM Os logs de inicializacao sao gravados em evidencias\inicializacao-*.log
cd /d "%~dp0.."
if not exist evidencias mkdir evidencias
for %%S in (usuarios ocorrencias reservas) do (
  start "%%S-service" powershell -NoExit -ExecutionPolicy Bypass -Command "cd '%cd%\%%S-service'; mvn spring-boot:run 2>&1 | Tee-Object -FilePath '..\evidencias\inicializacao-%%S.log'"
)
echo.
echo Servicos iniciando em 3 janelas separadas:
echo   usuarios-service    http://localhost:8081
echo   ocorrencias-service http://localhost:8082
echo   reservas-service    http://localhost:8083
echo Aguarde a mensagem "Started ...Application" em cada janela.
