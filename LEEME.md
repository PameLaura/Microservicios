# Sistema de gestión comercial

## Componentes

Catálogo (8081), Inventario (8082), Compras (8083), Ventas (8084), Caja (8085) y Proveedores (8086).
Gateway escucha en 8080 y Eureka en 8761. Compras y Ventas usan MySQL; los demás servicios de negocio usan PostgreSQL.
El frontend Angular está en la carpeta frontend.

## Preparación en Windows

1. Inicia PostgreSQL y MySQL.
2. Ejecuta crear-bases.cmd desde esta carpeta. Solicita las contraseñas de postgres y root.
3. Ejecuta compilar-todo.cmd.
4. En una ventana CMD configura las claves de tu instalación.

```cmd
set "PG_PASSWORD=TU_CLAVE_POSTGRES"
set "MYSQL_PASSWORD=TU_CLAVE_MYSQL"
iniciar-todo.cmd
```

Los scripts abren una ventana por servicio. Espera a que se registren en http://localhost:8761.
Las claves se usan en la sesión de CMD. Evita guardarlas en Git.
Si las rutas de instalación o los usuarios son distintos, adapta los scripts y la configuración correspondiente.

## Frontend

Desde la carpeta frontend ejecuta npm install y npm start.
Abre http://localhost:4200. El frontend consume el Gateway en 8080.

## Prueba de compra y venta

En Postman usa http://localhost:8080 como dirección base.

1. POST /productos con {"nombre":"Teclado","precio":80}.
2. POST /proveedores con {"nombre":"Proveedor A","documento":"12345678901"}.
3. POST /compras con {"proveedorId":1,"items":[{"productoId":1,"cantidad":5}]}.
4. POST /ventas con {"cliente":"Ana","items":[{"productoId":1,"cantidad":2}]}.
5. GET /inventario/1 debe mostrar 3 unidades si los identificadores anteriores son 1.
6. GET /caja muestra los movimientos de egreso e ingreso.

Usa los identificadores devueltos por cada POST si son diferentes.

## Balanceo

Con el sistema iniciado, ejecuta en otra ventana

```cmd
set "PG_PASSWORD=TU_CLAVE_POSTGRES"
ejecutar-servicio.cmd ms-catalogo 8087
```

Espera a que Eureka registre ambas instancias. Repite GET /productos/1 a través del Gateway y observa los puertos en las consolas de Catálogo.

## Exposición

Explica primero Entity, Repository, Service y Controller de Catálogo. Luego muestra el registro en Eureka, las rutas del Gateway y los cambios de stock y caja durante cada operación.

## Límites

La coordinación es una implementación académica síncrona. Si una llamada queda incierta, la operación puede quedar en REQUIERE_REVISION. Revisa stock y caja antes de repetirla. No existe una transacción distribuida atómica ni recuperación automática ante caídas.
Para compras se usa el precio de Catálogo como costo unitario de ejemplo. Clientes se representan mediante un nombre en Ventas.
