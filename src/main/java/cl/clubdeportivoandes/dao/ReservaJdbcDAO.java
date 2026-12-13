package cl.clubdeportivoandes.dao;

import cl.clubdeportivoandes.conexion.ConexionBD;
import cl.clubdeportivoandes.model.*;
import java.sql.*;
import java.util.*;

public class ReservaJdbcDAO implements ReservaDAO {

    private static final String SQL_SOCIO =
            "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";
    private static final String SQL_INS_RES =
            "INSERT INTO reserva (codigo, rut_socio, tipo_reserva, duracion_horas, estado, costo_calculado) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPD_RES =
            "UPDATE reserva SET rut_socio = ?, tipo_reserva = ?, duracion_horas = ?, estado = ?, costo_calculado = ? WHERE codigo = ?";
    private static final String SQL_CANCHA =
            "INSERT INTO reserva_cancha (codigo_reserva, nombre_cancha, requiere_iluminacion) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE nombre_cancha = VALUES(nombre_cancha), requiere_iluminacion = VALUES(requiere_iluminacion)";
    private static final String SQL_SALA =
            "INSERT INTO reserva_sala (codigo_reserva, nombre_sala, capacidad_personas, equipamiento_extra) VALUES (?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE nombre_sala = VALUES(nombre_sala), capacidad_personas = VALUES(capacidad_personas), equipamiento_extra = VALUES(equipamiento_extra)";
    private static final String SQL_SEL =
            "SELECT r.codigo, r.rut_socio, s.nombre_completo, s.telefono, r.tipo_reserva, r.duracion_horas, r.estado, " +
                    "rc.nombre_cancha, rc.requiere_iluminacion, rs.nombre_sala, rs.capacidad_personas, rs.equipamiento_extra " +
                    "FROM reserva r JOIN socio s ON r.rut_socio = s.rut " +
                    "LEFT JOIN reserva_cancha rc ON r.codigo = rc.codigo_reserva " +
                    "LEFT JOIN reserva_sala rs ON r.codigo = rs.codigo_reserva";
    private static final String SQL_DEL = "DELETE FROM reserva WHERE codigo IN (?, ?)";

    @Override
    public List<Reserva> obtenerTodos() throws PersistenciaException {
        List<Reserva> list = new ArrayList<>();
        try (Connection c = ConexionBD.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(SQL_SEL + " ORDER BY r.fecha_registro DESC, r.codigo ASC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException | ValidacionReservaException e) {
            throw new PersistenciaException("Error al listar reservas: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Reserva r) throws PersistenciaException {
        ejecutar(r, true);
    }

    @Override
    public void actualizar(Reserva r) throws PersistenciaException {
        ejecutar(r, false);
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String cod = String.format(Locale.ROOT, "RES-%04d", id);
        try (Connection c = ConexionBD.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(SQL_DEL)) {
            ps.setString(1, cod);
            ps.setString(2, String.valueOf(id));
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la reserva a eliminar con ID: " + id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar reserva: " + e.getMessage(), e);
        }
    }

    private void ejecutar(Reserva r, boolean nuevo) throws PersistenciaException {
        if (r == null) throw new PersistenciaException("La reserva no puede ser nula.");
        String cod = r.getCodigoReserva().trim().toUpperCase(Locale.ROOT);
        if (cod.length() > 8) {
            throw new PersistenciaException("El código de reserva no puede superar los 8 caracteres.");
        }
        try (Connection c = ConexionBD.obtenerConexion()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(SQL_SOCIO)) {
                    ps.setString(1, r.getSocio().getRut());
                    ps.setString(2, r.getSocio().getNombreCompleto());
                    ps.setString(3, r.getSocio().getTelefono());
                    ps.executeUpdate();
                }
                int filas;
                try (PreparedStatement ps = c.prepareStatement(nuevo ? SQL_INS_RES : SQL_UPD_RES)) {
                    String tipo = r instanceof ReservaCancha ? "CANCHA" : "SALA";
                    if (nuevo) {
                        ps.setString(1, cod);
                        ps.setString(2, r.getSocio().getRut());
                        ps.setString(3, tipo);
                        ps.setInt(4, r.getDuracionHoras());
                        ps.setString(5, estadoSql(r.getEstado()));
                        ps.setDouble(6, r.calcularCosto());
                    } else {
                        ps.setString(1, r.getSocio().getRut());
                        ps.setString(2, tipo);
                        ps.setInt(3, r.getDuracionHoras());
                        ps.setString(4, estadoSql(r.getEstado()));
                        ps.setDouble(5, r.calcularCosto());
                        ps.setString(6, cod);
                    }
                    filas = ps.executeUpdate();
                }
                if (!nuevo && filas == 0) throw new PersistenciaException("Reserva no encontrada: " + cod);
                guardarDetalle(c, cod, r);
                c.commit();
            } catch (Exception e) {
                try { c.rollback(); } catch (SQLException ignored) {}
                throw new PersistenciaException("Error en BD: " + e.getMessage(), e);
            } finally {
                try { c.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión: " + e.getMessage(), e);
        }
    }

    private void guardarDetalle(Connection c, String cod, Reserva r) throws SQLException {
        if (r instanceof ReservaCancha cancha) {
            try (PreparedStatement ps = c.prepareStatement(SQL_CANCHA)) {
                ps.setString(1, cod);
                ps.setString(2, cancha.getNombreCancha());
                ps.setBoolean(3, cancha.isIluminacion());
                ps.executeUpdate();
            }
        } else if (r instanceof ReservaSala sala) {
            try (PreparedStatement ps = c.prepareStatement(SQL_SALA)) {
                ps.setString(1, cod);
                ps.setString(2, sala.getNombreSala());
                ps.setInt(3, sala.getCapacidadPersonas());
                ps.setBoolean(4, sala.isEquipamientoExtra());
                ps.executeUpdate();
            }
        }
    }

    private Reserva map(ResultSet rs) throws SQLException, ValidacionReservaException {
        Socio socio = new Socio(rs.getString("rut_socio"), rs.getString("nombre_completo"), rs.getString("telefono"));
        String cod = rs.getString("codigo");
        int dur = rs.getInt("duracion_horas");
        EstadoReserva est = estadoJava(rs.getString("estado"));
        Reserva res = "CANCHA".equalsIgnoreCase(rs.getString("tipo_reserva"))
                ? new ReservaCancha(cod, socio, dur, est, rs.getString("nombre_cancha"), rs.getBoolean("requiere_iluminacion"))
                : new ReservaSala(cod, socio, dur, est, rs.getString("nombre_sala"), rs.getInt("capacidad_personas"), rs.getBoolean("equipamiento_extra"));
        String num = cod.replaceAll("\\D+", "");
        if (!num.isBlank()) {
            try { res.setId(Integer.parseInt(num)); } catch (NumberFormatException ignored) {}
        }
        return res;
    }

    private String estadoSql(EstadoReserva e) {
        if (e == null) return "Pendiente";
        String texto = String.valueOf(e).trim();
        return switch (texto.toUpperCase(Locale.ROOT)) {
            case "CONFIRMADA" -> "Confirmada";
            case "COMPLETADA" -> "Completada";
            case "CANCELADA" -> "Cancelada";
            default -> "Pendiente";
        };
    }

    private EstadoReserva estadoJava(String v) {
        String texto = (v == null || v.isBlank()) ? "Pendiente" : v.trim();
        String normalizado = switch (texto.toUpperCase(Locale.ROOT)) {
            case "CONFIRMADA" -> "Confirmada";
            case "COMPLETADA" -> "Completada";
            case "CANCELADA" -> "Cancelada";
            default -> "Pendiente";
        };
        try {
            return new EstadoReserva(normalizado);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo construir EstadoReserva: " + normalizado, ex);
        }
    }
}