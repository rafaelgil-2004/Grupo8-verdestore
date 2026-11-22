package com.aydsii.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aydsii.demo.ApiResponse;
import com.aydsii.demo.model.CancelacionRespuestaDTO;
import com.aydsii.demo.service.CancelacionService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/pedidos")
public class CancelacionController {

    private final CancelacionService cancelacionService;

    public CancelacionController(CancelacionService cancelacionService) {
        this.cancelacionService = cancelacionService;
    }

    @PostMapping("/{pedidoId}/cancelacion")
    @Operation(summary = "Cancelar un pedido que todavía no fue enviado")
    public ResponseEntity<ApiResponse<CancelacionRespuestaDTO>> cancelarPedido(
            @PathVariable Integer pedidoId,
            @RequestParam Integer clienteId) {
        CancelacionRespuestaDTO respuesta = cancelacionService.cancelarPedido(pedidoId, clienteId);

        return ResponseEntity.ok(new ApiResponse<>(200, "Pedido cancelado correctamente", respuesta));
    }
}