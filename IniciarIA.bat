@echo off
cd /d "%~dp0"
title IA Clasificador de Intenciones
color 0A
java -jar target\transformer-ds.jar consola --ds alumno
pause
