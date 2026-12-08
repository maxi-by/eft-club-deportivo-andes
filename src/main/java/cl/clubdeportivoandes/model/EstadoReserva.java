package cl.clubdeportivoandes.model;

import java.util.Arrays;
import java.util.List;

public final class EstadoReserva {

    public static final String PENDIENTE = "Pendiente";
    public static final String CONFIRMADA = "Confirmada";
    public static final String COMPLETADA = "Completada";
    public static final String CANCELADA = "Cancelada";

    private static final List<String> ESTADOS_VALIDOS = Arrays.asList(
            PENDIENTE,
            CONFIRMADA,
            COMPLETADA,
            CANCELADA
    );

    private String valor;

    public EstadoReserva(String valor) {
        setValor(valor);
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El estado de la reserva no puede ser nulo ni vacío.");
        }
        String limpio = valor.trim();
        for (String estado : ESTADOS_VALIDOS) {
            if (estado.equalsIgnoreCase(limpio)) {
                this.valor = estado;
                return;
            }
        }
        throw new IllegalArgumentException("Estado de reserva no válido: " + valor);
    }

    public static List<String> listarEstados() {
        return ESTADOS_VALIDOS;
    }

    @Override
    public String toString() {
        return valor;
    }
}