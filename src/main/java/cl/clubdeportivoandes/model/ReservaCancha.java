package cl.clubdeportivoandes.model;

public class ReservaCancha extends Reserva {

    public static final double TARIFA_HORA_BASE = 15000.0;
    public static final double RECARGO_ILUMINACION_HORA = 4000.0;

    private String nombreCancha;
    private boolean iluminacion;

    public ReservaCancha(String codigoReserva, Socio socio, int duracionHoras, EstadoReserva estado,
                         String nombreCancha, boolean iluminacion) throws ValidacionReservaException {
        super(codigoReserva, socio, duracionHoras, estado);
        setNombreCancha(nombreCancha);
        setIluminacion(iluminacion);
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public void setNombreCancha(String nombreCancha) throws ValidacionReservaException {
        if (nombreCancha == null || nombreCancha.isBlank()) {
            throw new ValidacionReservaException("El nombre de la cancha no puede ser nulo ni vacío.");
        }
        this.nombreCancha = nombreCancha.trim();
    }

    public boolean isIluminacion() {
        return iluminacion;
    }

    public void setIluminacion(boolean iluminacion) {
        this.iluminacion = iluminacion;
    }

    @Override
    public double calcularCosto() {
        double costoHora = TARIFA_HORA_BASE + (iluminacion ? RECARGO_ILUMINACION_HORA : 0.0);
        return costoHora * getDuracionHoras();
    }

    @Override
    public String getTipo() {
        return "Reserva Cancha";
    }
}