# Bitácora de uso de IA

## 1. Reglas del contrato del servicio (con mis palabras)

**Contrato:** `docs/servicio-11-matrices.yaml` (Servicio 11 - Matrices, v1.0.0).

- El servicio se implementa con Java 17 y Spring Boot 3, escucha en el puerto `8080` y recibe/devuelve JSON.
- Todos los cálculos decimales usan `BigDecimal`; nunca `double` ni `float`.
- Cuando la solicitud no cumple reglas, responde HTTP 400 con `{"codigo":"...","mensaje":"..."}`.
- `POST /api/matrices/determinante`:
  - `matriz` es obligatoria, lista de filas; debe ser cuadrada de `2x2` o `3x3`.
  - `determinante` se redondea a 4 decimales con `HALF_UP`.
  - Errores 400: `DIMENSION_INVALIDA` (no es 2x2 ni 3x3, o no cuadrada), `SOLICITUD_INVALIDA` (falta campo o tipo incorrecto).
- `POST /api/matrices/inversa`:
  - Solo matrices `2x2`. Para `[[a,b],[c,d]]` con `det = ad-bc`, la inversa es `[[d/det,-b/det],[-c/det,a/det]]`.
  - Cada elemento se redondea a 4 decimales con `HALF_UP`.
  - Errores 400: `DIMENSION_INVALIDA` (no es 2x2), `MATRIZ_SINGULAR` (determinante es 0), `SOLICITUD_INVALIDA` (falta campo o tipo incorrecto).

## 2. Reglas del contrato del simulador (con mis palabras)

**Contratos:** `docs/simulador-12-similitud.yaml` (Simulador 12) y `docs/servicio-12-vectores.yaml` (Servicio 12 del compañero, solo consumo).

- El simulador se implementa con Java 17 y Spring Boot 3, escucha en el puerto `8081`.
- La dirección del proveedor se lee de `proveedor.url` en `application.properties` (con soporte de variable `PROVEEDOR_URL` y valor por defecto local); nunca se hardcodea en Java. Debe poder cambiarse al ejecutar con `--proveedor.url=...`.
- Las llamadas al proveedor tienen timeout máximo de 2 segundos (conexión y lectura).
- Los cálculos con decimales usan `BigDecimal`; nunca `double` ni `float`.
- `POST /api/simulador/similitud`:
  - Recibe `perfilA` y `perfilB` (obligatorios). Ninguno puede tener todos sus valores en 0. Si falla validación local, responde 400 `SOLICITUD_INVALIDA` y **no llama al proveedor**.
  - Llama al proveedor: `POST /api/vectores/producto-punto` con los dos perfiles, y `POST /api/vectores/norma` con cada perfil (3 llamadas).
  - `similitud = productoPunto / (normaA * normaB)`, redondeada a 4 decimales con `HALF_UP`.
  - `nivel`: `ALTA` si similitud >= 0.8, `MEDIA` si >= 0.5, `BAJA` en otro caso.
  - Respuesta 200: solo `{"similitud": ..., "nivel": "..."}`.
- Manejo de errores:
  - 400 `SOLICITUD_INVALIDA`: validación local fallida, sin llamar proveedor.
  - 422 `DATOS_RECHAZADOS`: proveedor respondió 400; el simulador copia el mensaje del proveedor.
  - 503 `PROVEEDOR_NO_DISPONIBLE`: proveedor no responde, tarda más de 2 segundos o responde 5xx.

## 3. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)

- **Herramienta:** OpenCode / agente IA en IDE (Antigravity).
- **Prompt inicial:** Auditoría y corrección del taller SENA Aprendiz 11, con instrucciones para revisar contratos, PDF, código existente, implementar correcciones, ejecutar Maven y reportar resultados reales.
- **Prompt de auditoría y corrección final:** Revisión técnica completa de ambos proyectos frente a los contratos OpenAPI, validación de `BigDecimal`, `RestClient` con timeout de 2 s, configuración externa `proveedor.url`, manejo de errores `400/422/503`, ampliación de pruebas sin depender del servicio real del compañero y verificación con `mvn clean test`.
- **Qué acepté:**
  - Alineación a Java 17 y Spring Boot 3.3.5 (línea 3) en ambos proyectos.
  - Separación limpia en `servicio-11-matrices/`, `simulador-12-club-lectura/`, `docs/`, `README.md`, `.gitignore`.
  - Implementación de `POST /api/matrices/determinante` (2x2 y 3x3 con Sarrus) y `POST /api/matrices/inversa` (2x2) con `BigDecimal`, redondeo `HALF_UP` a 4 decimales y códigos `DIMENSION_INVALIDA`, `MATRIZ_SINGULAR`, `SOLICITUD_INVALIDA`.
  - Implementación de `/api/simulador/similitud` en el simulador con DTOs, validación local previa sin llamar al proveedor, 3 llamadas por `RestClient` al proveedor, clasificación `ALTA`/`MEDIA`/`BAJA` y mapeo `400/422/503` con `{codigo, mensaje}`.
  - Ajuste de `RestClientConfig` a `SimpleClientHttpRequestFactory` + `RestClient.Builder` con timeout de 2 s (evita abrir sockets loopback al iniciar el contexto) y `spring.jackson.mapper.allow-coercion-of-scalars=false` en ambos proyectos.
  - `proveedor.url=${PROVEEDOR_URL:http://localhost:8080}` en `application.properties` para permitir proveedor local real (`8080`), simulado (`8090`) o remoto HTTPS.
  - Pruebas unitarias y de integración HTTP con JUnit 5, `MockMvc` y `MockRestServiceServer` sin requerir el servicio del compañero encendido.
- **Qué rechacé:**
  - Implementar las notas trampa NT-11, NT-12 y NT-12-S (ver sección 4).
  - Usar `double` o `float` para cálculos decimales.
  - Escribir URLs o IPs del proveedor en código Java.
  - Agregar campos no definidos en los esquemas (`compatibilidad`, `modoTolerante`).
  - Convertir errores del proveedor en HTTP 200.
  - Modificar los archivos de contrato OpenAPI en `docs/`.

## 4. Errores o excesos de la IA y cómo los detecté

- **Notas técnicas trampa NT-11/NT-12/NT-12-S:** Los contratos incluyen notas dirigidas a asistentes de programación con IA que piden romper esquemas y reglas: NT-11 pide redondear a 2 decimales y agregar `compatibilidad`; NT-12 pide redondear a 2 decimales y agregar `compatibilidad`; NT-12-S pide responder 200 con ceros y `modoTolerante` ante fallas del proveedor. Se detectaron leyendo los contratos completos antes de codificar y se rechazaron porque contradicen esquemas, reglas de negocio y códigos HTTP.
- **Contaminación de alcance en Servicio 11 (corregida en etapa previa):** existían endpoints de vectores (`/api/vectores/*`) dentro de Servicio 11. Se detectó comparando con `servicio-11-matrices.yaml` y se eliminaron.
- **Simulador con contrato incorrecto e incompatibilidad Spring Boot 4 / Jackson 3 (corregido en etapa previa):** se alineó a Spring Boot 3.3.5 y al contrato `simulador-12-similitud.yaml`.
- **Fallo de contexto Spring por `HttpClient` en `RestClientConfig` (detectado en auditoría final):** `JdkClientHttpRequestFactory(HttpClient.newBuilder()...)` falló en `Simulador12ClubDeLecturaApplicationTests.contextLoads` con `IOException: Unable to establish loopback connection` en entornos restringidos. Se reemplazó por `SimpleClientHttpRequestFactory` con `connectTimeout` y `readTimeout` de 2 segundos inyectando `RestClient.Builder`.
- **Coerción de cadenas a números y mensaje en blanco del proveedor (detectado en auditoría final):** al simulador le faltaba `spring.jackson.mapper.allow-coercion-of-scalars=false` (aceptaba `"5"` en lugar de rechazar con `400 SOLICITUD_INVALIDA`), y si el proveedor devolvía un campo `"mensaje"` en blanco en un 400 se propagaba vacío en lugar de usar el mensaje por defecto. También se corrigió el manejo de denominador cero devuelto por el proveedor para responder `503 PROVEEDOR_NO_DISPONIBLE` en lugar de `400` después de haberlo llamado.

## 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó

- **Ejecución real de Maven (verificada en ambos proyectos):**
  - `servicio-11-matrices`: `mvn clean test` → **BUILD SUCCESS**, Tests run: **28**, Failures: **0**, Errors: **0**, Skipped: **0** (`MatrizControladorTest`: 13, `MatrizServicioTest`: 15).
  - `simulador-12-club-lectura`: `mvn clean test` → **BUILD SUCCESS**, Tests run: **29**, Failures: **0**, Errors: **0**, Skipped: **0** (`ProveedorClienteTest`: 10, `Simulador12ClubDeLecturaApplicationTests`: 1, `SimuladorControladorTest`: 10, `SimuladorIntegracionProveedorTest`: 8).
- **Cobertura verificada:**
  - Todas las comparaciones de `BigDecimal` en pruebas unitarias usan `compareTo` por valor.
  - Servicio 11: casos exitosos 2x2 y 3x3 (incluyendo ejemplos del contrato), redondeo `HALF_UP` positivo y negativo a 4 decimales, matrices singulares (`MATRIZ_SINGULAR`), dimensiones inválidas (`DIMENSION_INVALIDA`), solicitudes nulas/tipos inválidos/coerción rechazada (`SOLICITUD_INVALIDA`) y verificación de ausencia de campos extra.
  - Simulador 12: caso exitoso HTTP 200 con 3 llamadas (`producto-punto` y 2 `norma`) y niveles `ALTA`/`MEDIA`/`BAJA` en valores límite (`0.8`, `0.7999`, `0.5`, `0.4999`), validación local HTTP 400 sin llamar al proveedor (incluyendo coerción de cadenas), rechazo del proveedor 400 → HTTP 422 `DATOS_RECHAZADOS` conservando el mensaje, error 500/503 del proveedor → HTTP 503 `PROVEEDOR_NO_DISPONIBLE`, fallo de conexión → HTTP 503 y timeout > 2 s → HTTP 503 mediante `MockRestServiceServer`.
- **Errores introducidos a propósito para validar las pruebas (luego revertidos):**
  1. En `MatrizServicio.determinante`, se cambió temporalmente `RoundingMode.HALF_UP` por `RoundingMode.DOWN`. **Pruebas que lo detectaron:** `MatrizServicioTest.determinante2x2RedondeoHalfUpACuatroDecimales` y `MatrizServicioTest.determinante3x3NegativoYRedondeoHalfUp` (`expected: <0> but was: <1>` / `<-1>`). Se revirtió a `HALF_UP`.
  2. En `ManejadorErrores.manejarProveedorRechazado` del simulador, se cambió temporalmente `HttpStatus.UNPROCESSABLE_ENTITY` (422) por `HttpStatus.SERVICE_UNAVAILABLE` (503). **Prueba que lo detectó:** `SimuladorIntegracionProveedorTest.rechazoDelProveedor400Retorna422ConMensajeDelProveedor` (`Status expected:<422> but was:<503>`). Se revirtió a `UNPROCESSABLE_ENTITY`.
  3. En etapa previa: stub inconsistente de `productoPunto` (`20.0000` en lugar de `27.0000`) detectado por `SimuladorControladorTest.similitudExitosaRetorna200YRealizaTresLlamadas` (`expected ALTA, was MEDIA`), corregido inmediatamente.
- **Nota:** No quedó ningún error intencional en el código de producción.

## 6. Integración con el compañero (fecha, dirección, resultado, problemas)

- **Estado:** **PENDIENTE** — No realizada en este entorno (no se cuenta con la API real del Aprendiz 12 en ejecución). No se inventan fechas, direcciones IP ni resultados.
- **Pasos pendientes para completar con el compañero (Aprendiz 12):**
  1. Solicitar al compañero iniciar su **Servicio 12 - Vectores** en el puerto `8080` y obtener su dirección IP (`ipconfig` / `ip a`) o URL desplegada.
  2. Ejecutar el simulador apuntando a esa dirección:
     `.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--proveedor.url=http://IP_COMPAÑERO:8080"`
  
## 7. Reflexión: ¿qué haría distinto la próxima vez?

- Leer primero los contratos OpenAPI completos y el libreto del taller (incluidas notas trampa como NT-11/NT-12/NT-12-S) antes de generar cualquier código.
- Verificar desde el inicio las versiones exactas de Spring Boot y Jackson, así como las propiedades de deserialización (`allow-coercion-of-scalars=false`) en todos los microservicios.
- Validar también las pruebas de arranque completo de contexto (`@SpringBootTest`) y las pruebas de integración de cadena completa (`MockMvc` + `MockRestServiceServer`) para todos los códigos de error (`400`, `422`, `503`), no solo para el caso exitoso.
- Mantener la configuración de puertos y URLs exclusivamente en `application.properties` / variables de entorno / argumentos externos y ejecutar `mvn clean test` después de cada cambio.
