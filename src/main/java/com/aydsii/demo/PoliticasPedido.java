package com.aydsii.demo;

import java.time.LocalDateTime;
import java.util.List;

public final class PoliticasPedido {

    private static final PoliticasPedido INSTANCIA = new PoliticasPedido();

    private final int plazoDevolucionDias = 14;

    // Estados anteriores al envío: después de enviado corresponde devolución, no cancelación
    private final List<Estados> estadosCancelables =
            List.of(Estados.ACEPTADO, Estados.EN_PREPARACION, Estados.LISTO);

    private PoliticasPedido() { }

    public static PoliticasPedido getInstancia() {
        return INSTANCIA;
    }

    public boolean sePuedeCancelar(Estados estado) {
        return estadosCancelables.contains(estado);
    }

    // fechaEntrega no puede ser null: el service lo valida antes de llamar
    public boolean estaEnPlazoDevolucion(LocalDateTime fechaEntrega) {
        LocalDateTime limite = fechaEntrega.plusDays(plazoDevolucionDias);
        return !LocalDateTime.now().isAfter(limite);
    }

    public int getPlazoDevolucionDias() {
        return plazoDevolucionDias;
    }
}