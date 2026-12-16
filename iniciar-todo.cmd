@echo off
setlocal
if not defined PG_PASSWORD (echo Define PG_PASSWORD antes de iniciar. & exit /b 1)
if not defined MYSQL_PASSWORD (echo Define MYSQL_PASSWORD antes de iniciar. & exit /b 1)
for %%S in (ms-config-server ms-catalogo ms-eureka-server ms-gateway ms-proveedores ms-inventario ms-caja ms-compras ms-ventas) do (
  if not exist "%~dp0%%S\target\%%S-0.0.1-SNAPSHOT.jar" if not exist "%~dp0%%S\target-guides\%%S-0.0.1-SNAPSHOT.jar" (echo Compila primero %%S & exit /b 1)
)
netstat -ano | findstr /R /C:":7070 .*LISTENING" >nul
if errorlevel 1 (
  start "Config Server" cmd /k call "%~dp0ejecutar-servicio.cmd" ms-config-server
  timeout /t 12 /nobreak >nul
)
netstat -ano | findstr /R /C:":8761 .*LISTENING" >nul
if errorlevel 1 (
  start "Eureka" cmd /k call "%~dp0ejecutar-servicio.cmd" ms-eureka-server
  timeout /t 15 /nobreak >nul
)
for %%S in (ms-catalogo ms-proveedores ms-inventario ms-caja ms-compras ms-ventas ms-gateway) do (
  start "%%S" cmd /k call "%~dp0ejecutar-servicio.cmd" %%S
  timeout /t 3 /nobreak >nul
)
