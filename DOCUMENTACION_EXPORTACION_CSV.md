# Documentacion de exportacion CSV

## Objetivo

Se agrego una funcionalidad para descargar un archivo fisico desde la API, con el fin de exportar el listado de inscripciones registradas.

## Endpoint implementado

`GET /api/inscripciones/exportar-csv`

## Comportamiento

- Obtiene todas las inscripciones registradas en la aplicacion.
- Genera un archivo en formato CSV.
- Devuelve la respuesta con `Content-Disposition: attachment` para forzar la descarga.
- El nombre del archivo se genera con la fecha y hora actual.

## Estructura del CSV

El archivo incluye las siguientes columnas:

- `inscripcion_id`
- `estudiante`
- `fecha_inscripcion`
- `cursos`
- `total_pagar`

En la columna `cursos` se lista cada curso asociado a la inscripcion con su identificador, nombre y costo.

## Implementacion tecnica

### Servicio

La logica de exportacion se implemento en `InscripcionService`:

- `exportarCsv()` construye el contenido CSV.
- `nombreArchivoCsv()` genera el nombre dinamico del archivo.
- Se reutiliza `obtenerTodas()` para no duplicar logica de lectura de datos.

### Controlador

Se agrego un metodo nuevo en `InscripcionController` que:

- llama al servicio de exportacion,
- configura el `Content-Type` como `text/csv`,
- agrega el header `Content-Disposition` en modo descarga,
- retorna los bytes del archivo.

### Pruebas

Se agrego una prueba de integracion que valida:

- respuesta `200 OK`,
- header `Content-Disposition`,
- tipo de contenido CSV,
- contenido basico del archivo generado.

## Como usarlo

1. Crear al menos una inscripcion.
2. Ejecutar una peticion `GET` a `/api/inscripciones/exportar-csv`.
3. Guardar la respuesta como archivo `.csv` o abrirla directamente en el navegador.

## Observaciones

- Se eligio CSV porque permite descarga directa sin agregar dependencias nuevas.
- La solucion es compatible con el perfil de pruebas usando H2.
