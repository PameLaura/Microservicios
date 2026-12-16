@echo off
setlocal
set "SERVICIO=%~1"
if "%SERVICIO%"=="" exit /b 1
if /I "%SERVICIO%"=="ms-compras" goto mysql
if /I "%SERVICIO%"=="ms-ventas" goto mysql
if /I "%SERVICIO%"=="ms-eureka-server" goto iniciar
if /I "%SERVICIO%"=="ms-gateway" goto iniciar
if /I "%SERVICIO%"=="ms-config-server" goto iniciar
if not defined PG_PASSWORD (echo Falta PG_PASSWORD & exit /b 1)
set "DB_PASSWORD=%PG_PASSWORD%"
set "DB_USER=postgres"
goto iniciar
:mysql
if not defined MYSQL_PASSWORD (echo Falta MYSQL_PASSWORD & exit /b 1)
set "DB_PASSWORD=%MYSQL_PASSWORD%"
set "DB_USER=root"
:iniciar
if not "%~2"=="" set "PORT=%~2"
cd /d "%~dp0%SERVICIO%"
if errorlevel 1 exit /b 1
set "CARPETA=target"
if exist "target-guides\%SERVICIO%-0.0.1-SNAPSHOT.jar" set "CARPETA=target-guides"
java -jar "%CARPETA%\%SERVICIO%-0.0.1-SNAPSHOT.jar"
