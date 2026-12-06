@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo No se encontro javac. Instale el JDK 8 o superior y agregue su carpeta bin al PATH.
    pause
    exit /b 1
)

if not exist out mkdir out

javac -encoding UTF-8 -d out src\excepciones\DepositoInsuficienteException.java src\interfaces\OperacionesCuenta.java src\modelo\Titular.java src\modelo\Cuenta.java src\modelo\CuentaAhorro.java src\modelo\CuentaCorriente.java src\servicios\GestorCuentas.java src\app\Consola.java src\app\Main.java
if errorlevel 1 (
    echo.
    echo Error de compilacion. Revise los mensajes anteriores.
    pause
    exit /b 1
)

java -Dfile.encoding=UTF-8 -cp out app.Main
pause
endlocal
