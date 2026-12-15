@echo off
rem Roda a API SEM Docker, usando o MySQL do seu PC (rode o setup-local.sql antes).
rem Depois abra: http://localhost:8080/swagger-ui.html
cd /d "%~dp0"
chcp 65001 >nul <nul

if not exist .env (
    echo Arquivo .env nao encontrado. Copie .env.exemplo para .env e preencha.
    pause
    exit /b 1
)

rem Carrega as variaveis do .env (ignora linhas que comecam com #)
for /f "usebackq eol=# tokens=1,* delims==" %%A in (".env") do set "%%A=%%B"

rem Chama o mvnw pelo caminho completo (so pelo nome ele nao acha a propria pasta)
call "%~dp0mvnw.cmd" spring-boot:run
pause
