package cl.clubdeportivoandes.dao;

import cl.clubdeportivoandes.model.Reserva;
import java.util.List;

public interface ReservaDAO {

    List<Reserva> obtenerTodos() throws PersistenciaException;

    void insertar(Reserva reserva) throws PersistenciaException;

    void actualizar(Reserva reserva) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}