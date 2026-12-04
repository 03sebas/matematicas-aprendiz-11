# Matemáticas Aprendiz 11 - SENA

Repositorio con dos proyectos Spring Boot independientes para la actividad **"Servicios de matemáticas con IA: contrato, servicio, consumidor y pruebas"**.

## Estructura

```text
matematicas-aprendiz-11/
├── docs/                         # Contratos OpenAPI y PDF del taller (copias sin modificar)
├── servicio-11-matrices/         # Servicio 11: determinante e inversa de matrices
├── simulador-12-club-lectura/    # Simulador 12: similitud de gustos de club de lectura
├── BITACORA_IA.md
├── README.md
└── .gitignore
```

## Requisitos

- Java 17
- Maven 3.9+ (o usar el wrapper `mvnw.cmd` incluido en cada proyecto)
- Spring Boot 3.3.x (línea 3), definido en cada `pom.xml`

## Servicio 11 - Matrices

**Puerto por defecto:** `8080` (configurable externamente con `--server.port=...`)

### Ejecutar

```bash
cd servicio-11-matrices
.\mvnw.cmd spring-boot:run
```

### Probar

```bash
cd servicio-11-matrices
.\mvnw.cmd clean test
```

### Endpoints (según contrato `docs/servicio-11-matrices.yaml`)

- `POST /api/matrices/determinante` - Determinante de matriz 2x2 o 3x3.
- `POST /api/matrices/inversa` - Inversa de matriz 2x2.

Ejemplo:

```bash
curl -X POST http://localhost:8080/api/matrices/determinante \
  -H "Content-Type: application/json" \
  -d "{\"matriz\":[[2,3],[1,4]]}"
```

## Simulador 12 - Club de lectura

**Puerto por defecto:** `8081`  
**Proveedor configurable:** propiedad `proveedor.url` en `application.properties` o por argumento externo.

El simulador consume el **Servicio 12 - Vectores** real del compañero mediante `RestClient`, con timeout de 2 segundos.

### Ejecutar

```bash
cd simulador-12-club-lectura
.\mvnw.cmd spring-boot:run
```

### Ejecutar apuntando a un proveedor específico

```bash
cd simulador-12-club-lectura
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--proveedor.url=http://IP_DEL_COMPAÑERO:8080"
```

También puede cambiar el puerto del simulador externamente:

```bash
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--server.port=8081 --proveedor.url=http://192.168.1.20:8080"
```

### Probar

```bash
cd simulador-12-club-lectura
.\mvnw.cmd clean test
```

Las pruebas del simulador **no dependen** del servicio real del compañero; usan `MockRestServiceServer` y mocks para simular el proveedor.

### Endpoint (según contrato `docs/simulador-12-similitud.yaml`)

- `POST /api/simulador/similitud` - Compara dos perfiles de gustos literarios.

Ejemplo:

```bash
curl -X POST http://localhost:8081/api/simulador/similitud \
  -H "Content-Type: application/json" \
  -d "{\"perfilA\":[5,3,0,1],\"perfilB\":[4,2,1,1]}"
```

## Contratos

Los contratos OpenAPI fuente de verdad están en `docs/`:

- `servicio-11-matrices.yaml`
- `servicio-12-vectores.yaml` (contrato del compañero, usado por el simulador)
- `simulador-12-similitud.yaml`

No se modifican los contratos originales.

## Notas

- Todos los cálculos decimales usan `BigDecimal` (no `double` ni `float`).
- El simulador usa `RestClient` con timeout de 2 segundos.
- Los errores del simulador siguen el contrato: 400 `SOLICITUD_INVALIDA`, 422 `DATOS_RECHAZADOS`, 503 `PROVEEDOR_NO_DISPONIBLE`.
- No se implementan notas técnicas trampa NT-11, NT-12 ni NT-12-S por contradecir esquemas/reglas de los contratos.
