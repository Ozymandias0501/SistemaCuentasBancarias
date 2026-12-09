# Sistema de Administración de Cuentas Bancarias (Swing)

Aplicación de escritorio en Java 8 con interfaz gráfica Swing para administrar cuentas de ahorro y corrientes con sus titulares. Evoluciona la versión de consola del mismo proyecto (que se conserva como `app.MainConsola`). Funciona de forma local, sin servicios externos y usando solo la biblioteca estándar del JDK.

## Ejecución

Requisito: JDK 8 o superior (`javac -version`).

- Windows: doble clic en `ejecutar.bat` (o `ejecutar.bat consola` para la versión de consola).
- Linux/macOS: `bash ejecutar.sh` (o `bash ejecutar.sh consola`).

Compilación manual, desde esta carpeta:

```
mkdir out
javac -encoding UTF-8 -sourcepath src -d out src/app/Main.java src/app/MainConsola.java
java -cp out app.Main
```

En Windows use `src\app\...` y `\` en las rutas. En Visual Studio Code basta con abrir la carpeta (con la extensión de Java) y ejecutar `Main`.

## Estructura

```
src/
├── app/           Main (ventana) y MainConsola + Consola (version de consola)
├── vista/         Ventana, paneles y dialogos Swing
├── controlador/   ControladorCuentas
├── servicios/     GestorCuentas (logica de negocio y archivo)
├── modelo/        Cuenta (abstracta), CuentaAhorro, CuentaCorriente, Titular
├── interfaces/    OperacionesCuenta
└── excepciones/   DepositoInsuficienteException
datos/             cuentas.txt y copias de respaldo
docs/              documentacion tecnica y capturas
```

## Uso de la interfaz

- Pestaña **Cuentas**: tabla con todas las cuentas (ahorros en verde, corrientes en azul), búsqueda por número, detalle de la cuenta seleccionada y botones para registrar cuentas, depositar y retirar.
- Pestaña **Intereses y costos**: aplica el interés a las cuentas de ahorros y el costo operativo a las corrientes, una sola vez por periodo (mes).
- Pestaña **Estadísticas**: titulares, cuentas por tipo, saldos, promedio, mayor y menor saldo.
- La barra inferior informa la última operación y si los datos se guardaron.

Los datos se guardan automáticamente en `datos/cuentas.txt` después de cada cambio y se recuperan al iniciar (formato y migración descritos en `docs/DocumentacionTecnica.docx`).
