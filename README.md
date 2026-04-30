# TemperaturasCiudades - UDEA Tecnicas de Programacion

## Estructura
```
TemperaturasCiudades/
├── .vscode/
│   └── settings.json          <- configuracion VS Code (ya incluido)
├── lib/
│   └── (pon aqui el JAR)      <- jfreechart-1.5.4.jar
├── src/
│   ├── App.java
│   ├── FrmTemperaturas.java
│   ├── modelos/
│   │   └── Temperatura.java
│   ├── servicios/
│   │   └── TemperaturaServicio.java
│   ├── controladores/
│   │   └── TemperaturaControlador.java
│   └── datos/
│       └── Temperaturas.csv
```

## Pasos para correr el proyecto

1. Descarga el JAR de JFreeChart desde:
   https://repo1.maven.org/maven2/org/jfree/jfreechart/1.5.4/jfreechart-1.5.4.jar

2. Pega el archivo descargado dentro de la carpeta  lib/

3. Abre la carpeta TemperaturasCiudades en VS Code

4. Presiona Ctrl+Shift+P y ejecuta:
   Java: Clean Java Language Server Workspace
   Acepta reiniciar cuando lo pida.

5. Abre App.java y presiona el boton Run (triangulo verde arriba a la derecha)

## Uso de la aplicacion
- Campo "Desde" y "Hasta": rango de fechas para la grafica de barras
- Boton "Graficar promedios": muestra temperatura promedio por ciudad en ese rango
- Campo "Fecha especifica": una fecha puntual
- Boton "Ciudad mas/menos calurosa": muestra cual ciudad fue la mas caliente y la mas fria ese dia

Formato de fechas: dd/MM/yyyy  (ejemplo: 15/01/2024)

## Datos disponibles
- Ciudades: Bogota, Medellin, Cali, Barranquilla, Bucaramanga, Cartagena, Manizales, Pereira
- Periodo: 01/01/2024 al 30/06/2024
- Total registros: 1456
