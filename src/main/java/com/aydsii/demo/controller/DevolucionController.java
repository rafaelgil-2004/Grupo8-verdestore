
package com.aydsii.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aydsii.demo.ApiResponse;
import com.aydsii.demo.model.DevolucionRespuestaDTO;
import com.aydsii.demo.service.DevolucionService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/pedidos")
public class DevolucionController {

    private final DevolucionService devolucionService;

    public DevolucionController(DevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }

    @PostMapping("/{pedidoId}/devolucion")
    @Operation(summary = "Solicitar la devolución de un pedido entregado")
    public ResponseEntity<ApiResponse<DevolucionRespuestaDTO>> solicitarDevolucion(
            @PathVariable Integer pedidoId,
            @RequestParam Integer clienteId,
            @RequestBody String motivo) {

        DevolucionRespuestaDTO respuesta =
                devolucionService.solicitarDevolucion(
                        pedidoId,
                        clienteId,
                        motivo
                );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Devolución solicitada correctamente",
                        respuesta
                )
        );
    }
}
