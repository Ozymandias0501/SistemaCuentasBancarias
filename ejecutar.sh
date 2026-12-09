#!/bin/bash
# Uso: bash ejecutar.sh          -> aplicacion de escritorio (Swing)
#      bash ejecutar.sh consola  -> version de consola
cd "$(dirname "$0")" || exit 1

if ! command -v javac >/dev/null 2>&1; then
    echo "No se encontro javac. Instale el JDK 8 o superior."
    exit 1
fi

CLASE=app.Main
if [ "$1" = "consola" ]; then
    CLASE=app.MainConsola
fi

mkdir -p out
javac -encoding UTF-8 -sourcepath src -d out src/app/Main.java src/app/MainConsola.java || { echo "Error de compilacion."; exit 1; }

java -Dfile.encoding=UTF-8 -cp out $CLASE
