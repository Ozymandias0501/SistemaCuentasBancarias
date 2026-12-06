#!/bin/bash
cd "$(dirname "$0")" || exit 1

if ! command -v javac >/dev/null 2>&1; then
    echo "No se encontro javac. Instale el JDK 8 o superior."
    exit 1
fi

mkdir -p out

javac -encoding UTF-8 -d out \
    src/excepciones/DepositoInsuficienteException.java \
    src/interfaces/OperacionesCuenta.java \
    src/modelo/Titular.java \
    src/modelo/Cuenta.java \
    src/modelo/CuentaAhorro.java \
    src/modelo/CuentaCorriente.java \
    src/servicios/GestorCuentas.java \
    src/app/Consola.java \
    src/app/Main.java || { echo "Error de compilacion."; exit 1; }

java -Dfile.encoding=UTF-8 -cp out app.Main
