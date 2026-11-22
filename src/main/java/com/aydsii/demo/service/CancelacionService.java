package com.aydsii.demo.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aydsii.demo.Estados;
import com.aydsii.demo.entity.DetallePedido;
import com.aydsii.demo.entity.Pedido;
import com.aydsii.demo.model.CancelacionRespuestaDTO;
import com.aydsii.demo.repository.PedidoRepository;
import com.aydsii.demo.repository.ProductoRepository;

@Service
public class CancelacionService {

    private static final Logger log = LoggerFactory.getLogger(CancelacionService.class);

    private static final List<Estados> ESTADOS_CANCELABLES = List.of(Estados.ACEPTADO, Estados.EN_PREPARACION, Estados.LISTO);

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public CancelacionService(PedidoRepository pedidoRepository, ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional
    public CancelacionRespuestaDTO cancelarPedido(Integer pedidoId, Integer clienteId) {
        log.info("Solicitud de cancelación: pedido={}, cliente={}", pedidoId, clienteId);

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .filter(p -> p.getCliente().getId().equals(clienteId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el pedido."));

        if (!ESTADOS_CANCELABLES.contains(pedido.getEstado())) {
            log.warn("Cancelación rechazada: pedido {} en estado {}", pedidoId, pedido.getEstado());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede cancelar un pedido en estado " + pedido.getEstado() + ". Si ya fue enviado, corresponde solicitar una devolución.");
        }

        for (DetallePedido detalle : pedido.getDetalles()) {
            productoRepository.reponerStock(detalle.getProducto().getId(), detalle.getCantidad());
        }

        pedido.setEstado(Estados.CANCELADO);
        pedidoRepository.save(pedido);

        log.info("Pedido {} cancelado, stock repuesto", pedidoId);
        return new CancelacionRespuestaDTO(pedido.getId(), pedido.getEstado(), pedido.getTotal());
    }
}