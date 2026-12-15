@echo off
rem Compila e abre a VERSAO DESKTOP (janelas) do estoque.
rem Funciona com dois cliques.
chcp 65001 >nul <nul
cd /d "%~dp0.."

javac -encoding UTF-8 estoque\*.java estoque\desktop\*.java <nul
if errorlevel 1 (
    echo.
    echo Erro ao compilar. Veja a mensagem acima.
    pause
    exit /b 1
)

rem javaw abre a janela sem deixar o terminal preso
start "" javaw -cp "estoque\lib\*;." estoque.desktop.AppDesktop
