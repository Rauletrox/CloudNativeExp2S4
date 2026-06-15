# Documentacion de integracion con AWS S3

## Objetivo

Se implemento el almacenamiento del resumen de una inscripcion en un bucket de AWS S3, usando como identificador principal el numero de la inscripcion.

## Estructura del archivo en S3

La clave del objeto usa el siguiente formato:

`resumenes/{id}/resumen.json`

Ejemplo:

`resumenes/15/resumen.json`

Con esto se cumple el requisito de guardar cada resumen dentro de una carpeta cuyo nombre corresponde al numero del resumen.

## Endpoints implementados

### Subir resumen

`POST /api/inscripciones/{id}/resumen-s3`

Genera el resumen desde la base de datos y lo guarda en S3.

### Actualizar resumen

`PUT /api/inscripciones/{id}/resumen-s3`

Regenera el contenido y sobrescribe el archivo existente en S3.

### Descargar resumen

`GET /api/inscripciones/{id}/resumen-s3`

Devuelve el archivo JSON como descarga.

### Eliminar resumen

`DELETE /api/inscripciones/{id}/resumen-s3`

Elimina el objeto desde el bucket.

## Archivos modificados

- `src/main/java/com/duoc/cloudnativeapp/config/AwsS3Config.java`
- `src/main/java/com/duoc/cloudnativeapp/config/S3StorageProperties.java`
- `src/main/java/com/duoc/cloudnativeapp/dto/ResumenS3ResponseDTO.java`
- `src/main/java/com/duoc/cloudnativeapp/service/ResumenInscripcionS3Service.java`
- `src/main/java/com/duoc/cloudnativeapp/controller/InscripcionController.java`
- `src/main/java/com/duoc/cloudnativeapp/service/InscripcionService.java`
- `src/main/java/com/duoc/cloudnativeapp/repository/InscripcionRepository.java`

## Configuracion necesaria

La aplicacion espera las siguientes variables de entorno:

- `AWS_REGION`
- `S3_BUCKET_NAME`

En GitHub Actions se envian al contenedor junto con las variables de Oracle.

## Flujo de uso

1. Crear una inscripcion.
2. Llamar `POST /api/inscripciones/{id}/resumen-s3`.
3. Si se corrige algun dato, llamar `PUT /api/inscripciones/{id}/resumen-s3`.
4. Descargar el archivo con `GET /api/inscripciones/{id}/resumen-s3`.
5. Borrarlo con `DELETE /api/inscripciones/{id}/resumen-s3`.

## Observaciones

- Se uso JSON porque reutiliza el DTO ya existente y evita agregar dependencias innecesarias.
- El bucket no se crea desde la aplicacion; debe existir previamente en AWS.
- La EC2 debe tener permisos para escribir, leer y borrar objetos en el bucket.
