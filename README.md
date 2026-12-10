# Franchise API

API reactiva para administrar franquicias, sucursales y productos.

## Requisitos

- Java 21
- Maven 3.9, o el wrapper incluido
- Docker, para MongoDB local

## Ejecutar en local

Levantar MongoDB:

```bash
docker compose up -d
```

Arrancar la API. Sin `SPRING_PROFILES_ACTIVE` usa el perfil `local`.

```bash
./mvnw spring-boot:run
```

En Windows:

```bash
mvnw.cmd spring-boot:run
```

Salud: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health). Responde `UP` cuando MongoDB está disponible.

## Perfiles

- `local`: MongoDB en `mongodb://localhost:27017/franchises`. Se puede reemplazar con `MONGODB_URI`.
- `prod`: exige `MONGODB_URI`.

Swagger: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## Endpoints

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

Responde una lista con un producto por sucursal. La sucursal sin productos no aparece. Si dos productos empatan en stock, gana el nombre en orden alfabético. Si la franquicia no existe, responde 404.
