package com.duoc.cloudnativeapp.dto;

public class ResumenS3ResponseDTO {

    private Long inscripcionId;
    private String bucketName;
    private String objectKey;
    private String message;

    public ResumenS3ResponseDTO() {
    }

    public ResumenS3ResponseDTO(Long inscripcionId, String bucketName, String objectKey, String message) {
        this.inscripcionId = inscripcionId;
        this.bucketName = bucketName;
        this.objectKey = objectKey;
        this.message = message;
    }

    public Long getInscripcionId() {
        return inscripcionId;
    }

    public void setInscripcionId(Long inscripcionId) {
        this.inscripcionId = inscripcionId;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getObjectKey() {
        return objectKey;
    }

    public void setObjectKey(String objectKey) {
        this.objectKey = objectKey;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
