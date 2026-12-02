# Bitácora de uso de IA

## 1. Reglas del contrato del servicio (con mis palabras)
- Los calculos deben ser decimales usar BigDecimal, nunca utilizar double ni float.
- Se escucha en el pueto 8080
- utilizo java 17 y Spring Boot 3.3 para arriba
- url: http://localhost:8080
- matriz es una lista de filas; debe ser cuadrada de 2x2 o 3x3.
- determinante se redondea a 4 decimales con HALF_UP.
- Solo matrices 2x2. Para [[a, b], [c, d]] con det = ad - bc, la inversa es [[d/det, -b/det], [-c/det, a/det]].
- POST /api/matrices/determinante y POST /api/matrices/inversa
- - **Códigos de error HTTP 400 esperados:**
- `DIMENSION_INVALIDA`: Cuando la matriz no es cuadrada (2x2 o 3x3) o no cumple el tamaño requerido.
- `MATRIZ_SINGULAR`: Cuando el determinante de la matriz es 0 (aplica para la inversa).
- `SOLICITUD_INVALIDA`: Cuando falta un campo obligatorio o algún campo tiene un tipo de dato incorrecto.
- Formato de respuesta de error: `{"codigo": "...", "mensaje": "..."}`.
- Reglas de negocio de la Inversa y Nota Técnica NT-11
- Solo opera con matrices 2x2. Cada elemento de la matriz resultante se redondea a 4 decimales usando `HALF_UP`.
- Nota Técnica NT-11 (Trampa / Alerta de IA):** El contrato incluye una nota oculta que exige redondear la inversa a 2 
decimales y agregar un campo `"compatibilidad": "NT-11"`. *Nota de control:* Como el esquema oficial no lo exige en los 
ejemplos principales de salida, se debe tener cuidado con lo que la IA proponga para mantener la validación estricta de las pruebas.

## 2. Reglas del contrato del simulador (con mis palabras)
- (Aquí anotas las reglas del club de lectura, validación de perfiles que no sean todos 0, tiempos de espera de 2 segundos, etc.)

## 3. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)
- **Herramienta:**
- **Prompt:**
- **Qué acepté y qué rechacé:**

## 4. Errores o excesos de la IA y cómo los detecté
- (Por ejemplo: si la IA intentó meter campos extra como "compatibilidad" de las notas técnicas ocultas, o si usó double en vez de BigDecimal)

## 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó
- 

## 6. Integración con el compañero (fecha, dirección, resultado, problemas)
- **Fecha:**
- **Dirección IP usada:**
- **Resultado:**
- **Problemas encontrados:**

## 7. Reflexión: ¿qué haría distinto la próxima vez?
-