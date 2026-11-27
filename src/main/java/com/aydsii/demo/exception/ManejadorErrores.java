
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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class ManejadorErrores {
        // línea 52: el logger tiene que ser de esta clase, no de DevolucionService
        private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<ApiResponse<Void>> manejarErrores(ResponseStatusException e) {
                String mensaje = e.getReason() != null? e.getReason(): "Error en la solicitud";
                return ResponseEntity.status(e.getStatusCode()).body(new ApiResponse<>(e.getStatusCode().value(),mensaje,null));
        }

        @ExceptionHandler({MissingServletRequestParameterException.class,MethodArgumentTypeMismatchException.class,HttpMessageNotReadableException.class})
        public ResponseEntity<ApiResponse<Void>> manejarSolicitudInvalida(Exception e) {
                log.warn("Solicitud inválida: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(400,"La solicitud contiene datos inválidos o incompletos",null));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Void>> manejarErrorInterno(Exception e) {
                log.error("Error no controlado", e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(500,"Ocurrió un error interno en el servidor",null));
        }

        @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
        public ResponseEntity<ApiResponse<Void>> manejarRutaInexistente(Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(404, "La ruta solicitada no existe", null));
        }

        @ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<ApiResponse<Void>> manejarMetodoNoPermitido(Exception e) {
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(new ApiResponse<>(405, "Método HTTP no permitido para esta ruta", null));
        }
}
