@echo off
setlocal
for %%S in (ms-config-server ms-catalogo ms-eureka-server ms-gateway ms-proveedores ms-inventario ms-caja ms-compras ms-ventas) do (
  echo Compilando %%S
  call "%~dp0ms-catalogo\mvnw.cmd" -B -ntp -q -f "%~dp0%%S\pom.xml" package
  if errorlevel 1 exit /b 1
)
echo Proyectos compilados.
