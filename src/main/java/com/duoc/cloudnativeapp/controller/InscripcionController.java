package com.duoc.cloudnativeapp.controller;

import com.duoc.cloudnativeapp.dto.InscripcionRequestDTO;
import com.duoc.cloudnativeapp.dto.InscripcionResumenDTO;
import com.duoc.cloudnativeapp.dto.ResumenS3ResponseDTO;
import com.duoc.cloudnativeapp.service.InscripcionService;
import com.duoc.cloudnativeapp.service.ResumenInscripcionS3Service;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inscripciones")
public class InscripcionController {

    private final InscripcionService inscripcionService;
    private final ResumenInscripcionS3Service resumenInscripcionS3Service;

    // Inyeccion del servicio por constructor
    public InscripcionController(InscripcionService inscripcionService,
                                 ResumenInscripcionS3Service resumenInscripcionS3Service) {
        this.inscripcionService = inscripcionService;
        this.resumenInscripcionS3Service = resumenInscripcionS3Service;
    }

    @GetMapping
    public ResponseEntity<List<InscripcionResumenDTO>> listar() {
        return ResponseEntity.ok(inscripcionService.obtenerTodas());
    }

    @PostMapping
    public ResponseEntity<InscripcionResumenDTO> crear(@Valid @RequestBody InscripcionRequestDTO inscripcionRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inscripcionService.guardar(inscripcionRequestDTO));
    }

    @GetMapping("/exportar-csv")
    public ResponseEntity<byte[]> exportarCsv() {
        byte[] archivo = inscripcionService.exportarCsv();
        String nombreArchivo = inscripcionService.nombreArchivoCsv();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header("Content-Disposition", ContentDisposition.attachment()
                        .filename(nombreArchivo)
                        .build()
                        .toString())
                .body(archivo);
    }

    @PostMapping("/{id}/resumen-s3")
    public ResponseEntity<ResumenS3ResponseDTO> subirResumen(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resumenInscripcionS3Service.subirResumen(id));
    }

    @PutMapping("/{id}/resumen-s3")
    public ResponseEntity<ResumenS3ResponseDTO> actualizarResumen(@PathVariable Long id) {
        return ResponseEntity.ok(resumenInscripcionS3Service.actualizarResumen(id));
    }

    @GetMapping("/{id}/resumen-s3")
    public ResponseEntity<byte[]> descargarResumen(@PathVariable Long id) {
        byte[] archivo = resumenInscripcionS3Service.descargarResumen(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("resumen-inscripcion-" + id + ".json")
                        .build()
                        .toString())
                .body(archivo);
    }

    @DeleteMapping("/{id}/resumen-s3")
    public ResponseEntity<ResumenS3ResponseDTO> eliminarResumen(@PathVariable Long id) {
        return ResponseEntity.ok(resumenInscripcionS3Service.eliminarResumen(id));
    }
}
