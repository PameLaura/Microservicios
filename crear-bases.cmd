@echo off
setlocal
set "PG=C:\Program Files\PostgreSQL\17\bin\psql.exe"
set "MY=C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"
echo Se solicitaran las claves de PostgreSQL y MySQL.
"%PG%" -h localhost -U postgres -d postgres -v ON_ERROR_STOP=1 -f "%~dp0infraestructura\postgresql.sql"
if errorlevel 1 goto error
"%MY%" -h localhost -u root -p < "%~dp0infraestructura\mysql.sql"
if errorlevel 1 goto error
echo Bases preparadas.
exit /b 0
:error
echo No se completaron las bases. Revisa las credenciales y rutas.
exit /b 1
