
package com.aydsii.demo.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aydsii.demo.Estados;
import com.aydsii.demo.PoliticasPedido;
import com.aydsii.demo.entity.Pedido;
import com.aydsii.demo.model.DevolucionRespuestaDTO;
import com.aydsii.demo.repository.PedidoRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class DevolucionService {

    private final PedidoRepository pedidoRepository;

    private static final Logger log = LoggerFactory.getLogger(DevolucionService.class);

    private final PoliticasPedido politicas = PoliticasPedido.getInstancia();

    public DevolucionService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public DevolucionRespuestaDTO solicitarDevolucion(Integer pedidoId, Integer clienteId, String motivo) {
        log.info("Solicitud de devolución: pedido={}, cliente={}", pedidoId, clienteId);

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .filter(p -> p.getCliente().getId().equals(clienteId))
                .orElseThrow(() -> {
                    log.warn("Devolución rechazada: pedido {} no existe o no es del cliente {}", pedidoId, clienteId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el pedido.");
                });

        if (pedido.getEstado() != Estados.ENTREGADO) {
            log.warn("Devolución rechazada: pedido {} en estado {}", pedidoId, pedido.getEstado());
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Solo se puede solicitar la devolución de un pedido entregado.");
        }

        if (pedido.getFechaEntrega() == null) {
            log.warn("Devolución rechazada: pedido {} sin fecha de entrega", pedidoId);
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El pedido no tiene fecha de entrega registrada.");
        }

        log.debug("Pedido {}: entregado el {}, plazo de {} días", pedidoId, pedido.getFechaEntrega(), politicas.getPlazoDevolucionDias());

        if (!politicas.estaEnPlazoDevolucion(pedido.getFechaEntrega())) {
            log.warn("Devolución rechazada: pedido {} fuera de plazo", pedidoId);
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El plazo de devolución venció: solo se puede solicitar dentro de los "
                            + politicas.getPlazoDevolucionDias() + " días posteriores a la entrega.");
        }

        if (motivo == null || motivo.isBlank()) {
            log.warn("Devolución rechazada: pedido {} sin motivo", pedidoId);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El motivo de la devolución es obligatorio.");
        }

        String motivoLimpio = motivo.trim();

        pedido.setMotivo(motivoLimpio);
        pedido.setEstado(Estados.EN_DEVOLUCION);

        pedidoRepository.save(pedido);
        
        log.info("Pedido {} pasó a EN_DEVOLUCION", pedido.getId());
        return new DevolucionRespuestaDTO(pedido.getId(),pedido.getEstado(),pedido.getMotivo());
    }
}
