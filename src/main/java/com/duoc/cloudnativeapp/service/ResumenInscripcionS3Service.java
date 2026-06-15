package com.duoc.cloudnativeapp.service;

import com.duoc.cloudnativeapp.config.S3StorageProperties;
import com.duoc.cloudnativeapp.dto.InscripcionResumenDTO;
import com.duoc.cloudnativeapp.dto.ResumenS3ResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import tools.jackson.databind.ObjectMapper;

@Service
public class ResumenInscripcionS3Service {

    private final InscripcionService inscripcionService;
    private final S3Client s3Client;
    private final S3StorageProperties properties;
    private final ObjectMapper objectMapper;

    public ResumenInscripcionS3Service(InscripcionService inscripcionService,
                                       S3Client s3Client,
                                       S3StorageProperties properties,
                                       ObjectMapper objectMapper) {
        this.inscripcionService = inscripcionService;
        this.s3Client = s3Client;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public ResumenS3ResponseDTO subirResumen(Long inscripcionId) {
        return guardarResumen(inscripcionId, "subido");
    }

    public ResumenS3ResponseDTO actualizarResumen(Long inscripcionId) {
        verificarResumenExiste(inscripcionId);
        return guardarResumen(inscripcionId, "actualizado");
    }

    public byte[] descargarResumen(Long inscripcionId) {
        String bucketName = obtenerBucketName();
        String objectKey = construirObjectKey(inscripcionId);

        try {
            ResponseBytes<GetObjectResponse> response = s3Client.getObjectAsBytes(
                    GetObjectRequest.builder()
                            .bucket(bucketName)
                            .key(objectKey)
                            .build()
            );
            return response.asByteArray();
        } catch (NoSuchKeyException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resumen no encontrado en S3");
        } catch (software.amazon.awssdk.services.s3.model.S3Exception exception) {
            if (exception.statusCode() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resumen no encontrado en S3");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo descargar el resumen desde S3");
        }
    }

    public ResumenS3ResponseDTO eliminarResumen(Long inscripcionId) {
        String bucketName = obtenerBucketName();
        String objectKey = construirObjectKey(inscripcionId);
        verificarResumenExiste(bucketName, objectKey);

        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build());
            return new ResumenS3ResponseDTO(inscripcionId, bucketName, objectKey, "Resumen eliminado correctamente");
        } catch (software.amazon.awssdk.services.s3.model.S3Exception exception) {
            if (exception.statusCode() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resumen no encontrado en S3");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo eliminar el resumen desde S3");
        }
    }

    private ResumenS3ResponseDTO guardarResumen(Long inscripcionId, String accion) {
        String bucketName = obtenerBucketName();
        String objectKey = construirObjectKey(inscripcionId);
        InscripcionResumenDTO resumen = inscripcionService.obtenerResumenPorId(inscripcionId);

        try {
            byte[] contenido = objectMapper.writeValueAsBytes(resumen);
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(objectKey)
                            .contentType("application/json")
                            .build(),
                    RequestBody.fromBytes(contenido)
            );
            return new ResumenS3ResponseDTO(inscripcionId, bucketName, objectKey, "Resumen " + accion + " correctamente");
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar el resumen en S3");
        }
    }

    private String construirObjectKey(Long inscripcionId) {
        return properties.getPrefix() + "/" + inscripcionId + "/resumen.json";
    }

    private void verificarResumenExiste(Long inscripcionId) {
        verificarResumenExiste(obtenerBucketName(), construirObjectKey(inscripcionId));
    }

    private void verificarResumenExiste(String bucketName, String objectKey) {
        try {
            s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build());
        } catch (NoSuchKeyException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resumen no encontrado en S3");
        } catch (software.amazon.awssdk.services.s3.model.S3Exception exception) {
            if (exception.statusCode() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resumen no encontrado en S3");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo validar el resumen en S3");
        }
    }

    private String obtenerBucketName() {
        String bucketName = properties.getBucketName();
        if (bucketName == null || bucketName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se definio el bucket de S3");
        }
        return bucketName;
    }
}
