package com.aydsii.demo;


public final class SistemaPagoSim {

    private static final SistemaPagoSim INSTANCIA = new SistemaPagoSim();

    private SistemaPagoSim() { }

    public static SistemaPagoSim getInstancia() {
        return INSTANCIA;
    }

    public boolean esTarjetaValida(String numTarjeta) {
        if (numTarjeta == null) {
            return false;
        }
        String digitos = numTarjeta.replaceAll("[\\s-]", "");
        if (!digitos.matches("\\d{13,19}")) {
            return false;
        }
        return true;
    }
}