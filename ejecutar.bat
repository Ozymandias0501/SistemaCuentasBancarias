@echo off
rem Uso: ejecutar.bat          -> aplicacion de escritorio (Swing)
rem      ejecutar.bat consola  -> version de consola
setlocal
chcp 65001 >nul
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo No se encontro javac. Instale el JDK 8 o superior y agregue su carpeta bin al PATH.
    pause
    exit /b 1
)

set CLASE=app.Main
if /i "%~1"=="consola" set CLASE=app.MainConsola

if not exist out mkdir out
javac -encoding UTF-8 -sourcepath src -d out src\app\Main.java src\app\MainConsola.java
if errorlevel 1 (
    echo.
    echo Error de compilacion. Revise los mensajes anteriores.
    pause
    exit /b 1
)

java -Dfile.encoding=UTF-8 -cp out %CLASE%
if /i "%~1"=="consola" pause
endlocal
