# Microservicio Catálogo

Gestiona productos y precios. Inventario administrará las cantidades en otro servicio.

## Abrir en IntelliJ

Abre este directorio o su `pom.xml` como proyecto Maven. Selecciona JDK 17.

## Preparar PostgreSQL

En pgAdmin crea la base con `CREATE DATABASE db_catalogo;` usando una cuenta autorizada.
La aplicación crea o actualiza la tabla al arrancar mediante Hibernate.

Configura las variables de entorno en la ejecución de IntelliJ:

- `DB_PASSWORD`: contraseña de tu usuario PostgreSQL, obligatoria.
- `DB_USER`: usuario, por defecto `postgres`.
- `DB_URL`: por defecto `jdbc:postgresql://localhost:5432/db_catalogo`.
- `EUREKA_URL`: por defecto `http://localhost:8761/eureka/`.
- `PORT`: por defecto `8081`.

Eureka aún se creará en otro paso. Mientras tanto se puede ejecutar con
`EUREKA_CLIENT_ENABLED=false` para evitar intentos de registro.
No guardes contraseñas en Git.

## Compilar y probar

Desde CMD en este directorio, configura primero la contraseña en esa sesión:

```cmd
set "DB_PASSWORD=TU_CLAVE_POSTGRES"
set "EUREKA_CLIENT_ENABLED=false"
```

Después ejecuta

```cmd
mvnw.cmd test
mvnw.cmd spring-boot:run
```

## API

| Método | Ruta | Acción |
|---|---|---|
| GET | /productos | Listar |
| GET | /productos/{id} | Buscar |
| POST | /productos | Crear |
| PUT | /productos/{id} | Actualizar |
| DELETE | /productos/{id} | Eliminar |

Ejemplo JSON para POST o PUT:

```json
{"nombre":"Teclado","descripcion":"USB","precio":80.00}
```

Por ahora prueba directamente en `http://localhost:8081/productos`.
Cuando exista el Gateway, las peticiones externas pasarán por `http://localhost:8080`.
