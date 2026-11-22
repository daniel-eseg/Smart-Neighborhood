@echo off
REM Executa os testes unitarios (JUnit 5 + Mockito) dos 3 microsservicos
REM e salva a saida e os relatorios em evidencias\
cd /d "%~dp0.."
if not exist evidencias\surefire mkdir evidencias\surefire
powershell -ExecutionPolicy Bypass -Command "mvn -B test 2>&1 | Tee-Object -FilePath evidencias\testes-unitarios-saida.txt"
for %%S in (usuarios ocorrencias reservas) do (
  if exist %%S-service\target\surefire-reports (
    if not exist evidencias\surefire\%%S-service mkdir evidencias\surefire\%%S-service
    copy /Y %%S-service\target\surefire-reports\*.txt evidencias\surefire\%%S-service\ >nul
    copy /Y %%S-service\target\surefire-reports\*.xml evidencias\surefire\%%S-service\ >nul
  )
)
echo.
echo Saida completa: evidencias\testes-unitarios-saida.txt
echo Relatorios:     evidencias\surefire\
pause
