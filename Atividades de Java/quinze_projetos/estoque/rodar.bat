@echo off
rem Compila e roda o Gerenciador de Estoque.
rem Funciona com dois cliques ou de qualquer pasta do terminal.
chcp 65001 >nul <nul

rem Vai para a pasta quinze_projetos (a pasta acima desta)
cd /d "%~dp0.."

javac -encoding UTF-8 estoque\*.java <nul
if errorlevel 1 (
    echo.
    echo Erro ao compilar. Veja a mensagem acima.
    pause
    exit /b 1
)

java -cp "estoque\lib\*;." estoque.Main
pause
