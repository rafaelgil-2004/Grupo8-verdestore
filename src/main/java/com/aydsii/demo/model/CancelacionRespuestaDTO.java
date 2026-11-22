package com.aydsii.demo.model;

import com.aydsii.demo.Estados;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado de la cancelación de un pedido")
public record CancelacionRespuestaDTO(

        @Schema(description = "Id del pedido", example = "10")
        Integer pedidoId,

        @Schema(description = "Estado del pedido después de cancelar", example = "CANCELADO")
        Estados estado,

        @Schema(description = "Monto a reembolsar al cliente", example = "18100.0")
        Double montoReembolso
) {}