
package com.aydsii.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import com.aydsii.demo.ApiResponse;
import com.aydsii.demo.service.DevolucionService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class ManejadorErrores {
        private static final Logger log = LoggerFactory.getLogger(DevolucionService.class);

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<ApiResponse<Void>> manejarErrores(
                        ResponseStatusException e) {

                String mensaje = e.getReason() != null
                                ? e.getReason()
                                : "Error en la solicitud";

                return ResponseEntity.status(e.getStatusCode())
                                .body(new ApiResponse<>(
                                                e.getStatusCode().value(),
                                                mensaje,
                                                null));
        }

        @ExceptionHandler({
                        MissingServletRequestParameterException.class,
                        MethodArgumentTypeMismatchException.class,
                        HttpMessageNotReadableException.class
        })
        public ResponseEntity<ApiResponse<Void>> manejarSolicitudInvalida(
                        Exception e) {
                log.error("Error no controlado", e);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ApiResponse<>(
                                                400,
                                                "La solicitud contiene datos inválidos o incompletos",
                                                null));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Void>> manejarErrorInterno(
                        Exception e) {

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ApiResponse<>(
                                                500,
                                                "Ocurrió un error interno en el servidor",
                                                null));
        }
}
