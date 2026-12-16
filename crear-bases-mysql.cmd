@echo off
setlocal
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -h localhost -u root -p < "%~dp0infraestructura\mysql.sql"
if errorlevel 1 (echo No se pudieron crear las bases MySQL. & exit /b 1)
echo Bases db_compras y db_ventas preparadas.
