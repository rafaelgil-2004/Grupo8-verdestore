
package com.aydsii.demo.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aydsii.demo.Estados;
import com.aydsii.demo.entity.Pedido;
import com.aydsii.demo.model.DevolucionRespuestaDTO;
import com.aydsii.demo.repository.PedidoRepository;

import java.time.LocalDateTime;

@Service
public class DevolucionService {

    private final int PLAZO_DEVOLUCION_DIAS = 14;

    private final PedidoRepository pedidoRepository;

    public DevolucionService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public DevolucionRespuestaDTO solicitarDevolucion(
            Integer pedidoId, Integer clienteId, String motivo) {

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .filter(p -> p.getCliente().getId().equals(clienteId))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el pedido."
                ));

        if (pedido.getEstado() != Estados.ENTREGADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se puede solicitar la devolución de un pedido entregado."
            );
        }

        if (pedido.getFechaEntrega() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pedido no tiene fecha de entrega registrada."
            );
        }

        LocalDateTime limite =
                pedido.getFechaEntrega().plusDays(PLAZO_DEVOLUCION_DIAS);

        if (LocalDateTime.now().isAfter(limite)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El plazo de devolución venció: solo se puede solicitar dentro de los "
                            + PLAZO_DEVOLUCION_DIAS
                            + " días posteriores a la entrega."
            );
        }

        if (motivo == null || motivo.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El motivo de la devolución es obligatorio."
            );
        }

        String motivoLimpio = motivo.trim();


        pedido.setMotivo(motivoLimpio);
        pedido.setEstado(Estados.EN_DEVOLUCION);

        pedidoRepository.save(pedido);

        return new DevolucionRespuestaDTO(
                pedido.getId(),
                pedido.getEstado(),
                pedido.getMotivo()
        );
    }
}
