# Integraciones de las guías

El código incluye Config Server, Swagger, OpenFeign con Resilience4j, categorías, CORS, headers de Gateway e interceptor Angular.

## Config Server

Inicia ms-config-server desde su directorio. El perfil native lee ../config-data.
Puedes definir CONFIG_LOCATION con una URI file absoluta.
Los archivos locales contienen configuración adicional sin contraseñas.

Para usar GitHub, publica la carpeta config-data en un repositorio propio y configura el perfil git y la variable CONFIG_GIT_URI con su URL. El perfil git reemplaza el perfil predeterminado native. No se ha publicado ningún repositorio.

## Swagger

Cada servicio de negocio expone /swagger-ui/index.html en su puerto. Por ejemplo http://localhost:8081/swagger-ui/index.html.

## Feign y Resilience4j

Compras, Ventas e Inventario usan clientes Feign descubiertos mediante Eureka.
Las llamadas fallidas tienen fallback que responde con HTTP 503. El circuito abre tras alcanzar el umbral configurado.
Antes de repetir una transacción fallida, revisa su estado, inventario y caja.

## Gateway y Angular

Gateway añade X-Application a las respuestas y X-Source a las solicitudes reenviadas.
El interceptor Angular añade X-Request-Source. La URL base está en src/environments/environment.ts.
Categorías tiene CRUD en /categorias mediante Gateway.

## Arranque de la versión nueva

Los JAR actualizados están en target-guides de cada proyecto modificado.
Detén las versiones anteriores antes de iniciar las nuevas para liberar sus puertos. Usa Java 17 y configura DB_PASSWORD y DB_USER según el servicio. Config Server escucha en 7070.
