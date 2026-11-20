package com.aydsii.demo.model;

import com.aydsii.demo.Estados;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado de la solicitud de devolución")
public record DevolucionRespuestaDTO(

        @Schema(description = "Id del pedido", example = "10")
        Integer pedidoId,

        @Schema(description = "Estado del pedido después de la solicitud", example = "EN_DEVOLUCION")
        Estados estado,

        @Schema(description = "Motivo registrado", example = "El producto llegó con una grieta")
        String motivo
) {}
