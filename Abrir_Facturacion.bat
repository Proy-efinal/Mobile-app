@echo off
cd /d "%~dp0"
java -jar Facturacion.jar
if errorlevel 1 echo Necesitas Java 17 o mas instalado. Descargalo en https://adoptium.net
pause
