package cl.clubdeportivoandes.repository;

import cl.clubdeportivoandes.dao.PersistenciaException;
import cl.clubdeportivoandes.dao.ReservaDAO;
import cl.clubdeportivoandes.model.Reserva;
import cl.clubdeportivoandes.model.ValidacionReservaException;
import java.util.ArrayList;
import java.util.List;

public class ReservaRepository {

    private final ReservaDAO reservaDAO;

    public ReservaRepository(ReservaDAO reservaDAO) {
        if (reservaDAO == null) {
            throw new IllegalArgumentException("El DAO de reservas no puede ser nulo.");
        }
        this.reservaDAO = reservaDAO;
    }

    public List<Reserva> listarReservas() throws PersistenciaException {
        return reservaDAO.obtenerTodos();
    }

    public void registrarReserva(Reserva reserva) throws PersistenciaException, ValidacionReservaException {
        validarReserva(reserva);
        reservaDAO.insertar(reserva);
    }

    public void actualizarReserva(Reserva reserva) throws PersistenciaException, ValidacionReservaException {
        validarReserva(reserva);
        if (reserva.getId() <= 0) {
            throw new ValidacionReservaException("Debe seleccionar una reserva válida para actualizar.");
        }
        reservaDAO.actualizar(reserva);
    }

    public void eliminarReserva(int id) throws PersistenciaException, ValidacionReservaException {
        if (id <= 0) {
            throw new ValidacionReservaException("Debe seleccionar una reserva válida para eliminar.");
        }
        reservaDAO.eliminar(id);
    }

    public List<Reserva> buscarPorTexto(String filtro) throws PersistenciaException {
        List<Reserva> todas = reservaDAO.obtenerTodos();
        if (filtro == null || filtro.isBlank()) {
            return todas;
        }
        String texto = filtro.trim().toLowerCase();
        List<Reserva> filtradas = new ArrayList<>();
        for (Reserva reserva : todas) {
            boolean coincideCodigo = reserva.getCodigoReserva().toLowerCase().contains(texto);
            boolean coincideSocio = reserva.getSocio().getNombreCompleto().toLowerCase().contains(texto);
            boolean coincideRut = reserva.getSocio().getRut().toLowerCase().contains(texto);
            boolean coincideTipo = reserva.getTipo().toLowerCase().contains(texto);
            if (coincideCodigo || coincideSocio || coincideRut || coincideTipo) {
                filtradas.add(reserva);
            }
        }
        return filtradas;
    }

    public double calcularTotalRecaudado(List<Reserva> reservas) {
        double total = 0.0;
        if (reservas == null) {
            return total;
        }
        for (Reserva reserva : reservas) {
            total += reserva.calcularCosto();
        }
        return total;
    }

    private void validarReserva(Reserva reserva) throws ValidacionReservaException {
        if (reserva == null) {
            throw new ValidacionReservaException("La reserva no puede ser nula.");
        }
    }
}