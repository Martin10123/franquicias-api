# Franchise API

API para administrar franquicias, sucursales y el stock de sus productos. Cada franquicia guarda su árbol completo: sucursales y productos viven dentro del mismo documento.

Repositorio: [Martin10123/franquicias-api](https://github.com/Martin10123/franquicias-api).

La URL pública la asigna Render al crear el servicio web. Swagger queda en `https://<servicio>.onrender.com/swagger-ui.html` y la salud en `/actuator/health`. En local, Swagger está en [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).

## Stack

Java 21, Spring Boot 4.2, WebFlux sobre Netty, Spring Data MongoDB reactivo, Bean Validation, springdoc y JaCoCo. Los tests de persistencia usan Testcontainers. La misma imagen Docker corre en local y en Render. Solo cambia `MONGODB_URI`.

Las reglas de negocio están en el agregado `Franchise`. El controlador traduce HTTP. El servicio busca, aplica una operación y guarda. `FranchiseStore` es la única clase que conoce el documento y Spring Data. El agregado no importa Spring ni BSON, y el código de producción no usa `.block()`, `.subscribe()` ni `Thread.sleep`.

El documento embebido cabe en el límite de 16 MB de MongoDB. El nombre de franquicia tiene índice único.

## Arquitectura

```mermaid
flowchart LR
  Controller[Controlador REST]
  Service[Servicio]
  Aggregate[Agregado Franquicia]
  Store[FranchiseStore]
  SpringData[ReactiveMongoRepository]
  Controller --> Service
  Service --> Aggregate
  Service --> Store
  Store --> SpringData
  Store --> Aggregate
```

## Requisitos

- Java 21
- Maven 3.9, o el wrapper incluido
- Docker, para MongoDB local y para la imagen

## Ejecutar en local

API y MongoDB juntos:

```bash
docker compose up --build
```

Solo MongoDB, y la API con Maven. Sin `SPRING_PROFILES_ACTIVE` usa el perfil `local`.

```bash
docker compose up -d mongo
./mvnw spring-boot:run
```

En Windows:

```bash
mvnw.cmd spring-boot:run
```

Salud: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health). Responde `UP` cuando MongoDB está disponible.

## Variables

| Variable | Perfil | Uso |
| --- | --- | --- |
| `MONGODB_URI` | `local` | Opcional. Si no está, usa `mongodb://localhost:27017/franchises`. |
| `MONGODB_URI` | `prod` | Obligatoria. La exige el arranque. |
| `SPRING_PROFILES_ACTIVE` | ambos | `local` en Compose. `prod` en Render. |
| `TF_VAR_atlas_public_key` | Terraform | Clave pública de la API de Atlas. |
| `TF_VAR_atlas_private_key` | Terraform | Clave privada de la API de Atlas. |
| `TF_VAR_org_id` | Terraform | Organización de Atlas. |

## Endpoints

Los identificadores son UUID en texto. El nombre es obligatorio, se recorta y admite como máximo 100 caracteres. El stock es el valor nuevo, entero y mayor o igual a 0. Un error responde `{timestamp, status, error, message, path}`: 400 si el dato no vale, 404 si el recurso no existe, 409 si el nombre de franquicia ya está usado y 500 si falla algo no previsto.

`GET /api/franchises/{id}` no forma parte del enunciado. Está para poder comprobar cada cambio.

### Crear franquicia

```bash
curl -X POST http://localhost:8080/api/franchises -H "Content-Type: application/json" -d "{\"name\":\"Franquicia Norte\"}"
```

Responde 201 con la franquicia. Un nombre vacío responde 400. Un nombre repetido responde 409.

### Agregar sucursal

```bash
curl -X POST http://localhost:8080/api/franchises/{franchiseId}/branches -H "Content-Type: application/json" -d "{\"name\":\"Sucursal Centro\"}"
```

Responde 201 con la sucursal. Si la franquicia no existe, responde 404.

### Agregar producto

```bash
curl -X POST http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/products -H "Content-Type: application/json" -d "{\"name\":\"Cafe\",\"stock\":4}"
```

Responde 201 con el producto. El stock es el valor absoluto y no puede ser negativo.

### Eliminar producto

```bash
curl -X DELETE http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}
```

Responde 204. Si el producto no existe, responde 404.

### Modificar stock

```bash
curl -X PATCH http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock -H "Content-Type: application/json" -d "{\"stock\":11}"
```

El valor reemplaza el stock anterior. Responde 200 con el producto.

### Consultar franquicia

```bash
curl http://localhost:8080/api/franchises/{franchiseId}
```

Responde 200 con la franquicia, sus sucursales y sus productos. Si no existe, responde 404.

### Producto con más stock por sucursal

```bash
curl http://localhost:8080/api/franchises/{franchiseId}/top-stock-products
```

Responde una lista con un producto por sucursal. La sucursal sin productos no aparece. Si dos productos empatan en stock, gana el nombre en orden alfabético y, si también empatan, el id. Si la franquicia no existe, responde 404.

### Cambiar nombres

```bash
curl -X PATCH http://localhost:8080/api/franchises/{franchiseId}/name -H "Content-Type: application/json" -d "{\"name\":\"Nuevo nombre\"}"
curl -X PATCH http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/name -H "Content-Type: application/json" -d "{\"name\":\"Nuevo nombre\"}"
curl -X PATCH http://localhost:8080/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name -H "Content-Type: application/json" -d "{\"name\":\"Nuevo nombre\"}"
```

Responden 200 con el recurso renombrado. Un nombre de franquicia repetido responde 409. Renombrar una franquicia con su mismo nombre no choca con el índice.

## Pruebas

```bash
./mvnw verify
```

En Windows, `mvnw.cmd verify`. Hace falta Java 21 en `JAVA_HOME` y Docker en marcha: el test de `FranchiseStore` levanta Mongo 7 con Testcontainers.

El reporte de JaCoCo queda en `target/site/jacoco/index.html`. En la última ejecución la cobertura de instrucciones fue 91,9 % (1410 de 1535) y la de líneas 93,1 % (269 de 289).

## Atlas y Render

El clúster M0 está en `infra/`. Las claves no van al repositorio.

```bash
cd infra
terraform init
terraform plan
terraform apply
terraform output -raw mongodb_uri
```

El clúster acepta `0.0.0.0/0` porque el plan gratis de Render no tiene una IP de salida fija. La contraseña del usuario de base queda en el estado de Terraform, y git ignora `*.tfstate` y `*.tfvars`.

`render.yaml` declara el servicio web Docker, el perfil `prod` y la revisión de salud en `/actuator/health`. En el panel de Render, `MONGODB_URI` recibe la salida de Terraform. El plan gratis se duerme cuando no hay tráfico. La primera petición después de eso tarda más.

## Después

Paginación de franquicias, autenticación y una lista de IP fija en Atlas cuando el cómputo de salida deje de ser compartido.
