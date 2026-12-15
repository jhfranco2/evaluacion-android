# Evaluación técnica Android - PRT-170

Autor: Jhoan Mateo Franco Vargas

## Ejercicio 1 - Registro fotográfico

Aplicación Android desarrollada en Java que permite:

- Capturar fotografías mediante la cámara del dispositivo.
- Visualizar y confirmar la fotografía capturada.
- Registrar nombre y descripción.
- Almacenar la ruta de la imagen en SQLite.
- Consultar el listado de fotografías registradas.
- Visualizar el detalle de cada fotografía.

## Ejercicio 2 - Consulta del clima

Aplicación Android que consume el servicio REST Open-Meteo
para consultar las condiciones meteorológicas de Bogotá.

Información presentada:

- Temperatura.
- Estado del clima.
- Humedad relativa.
- Velocidad del viento.
- Sensación térmica.
- Fecha y hora de actualización.

## Tecnologías utilizadas

- Java.
- Android Studio.
- Android SDK.
- XML Layouts.
- Gradle.
- SQLite.
- FileProvider.
- HttpURLConnection.
- JSON.
- ExecutorService.

## Requisitos

- Android 7.0 (API 24) o superior.
- Conexión a Internet para la consulta del clima.
- Android Studio para compilar el código fuente.

## Instalación

Los instaladores APK se encuentran en la carpeta APK.

También se incluye el código fuente de ambos proyectos,
que pueden abrirse independientemente en Android Studio.

Para compilar desde Windows:

    .\gradlew.bat assembleDebug

Los APK incluidos corresponden a compilaciones de depuración.
