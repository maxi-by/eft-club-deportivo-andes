package cl.clubdeportivoandes.model;

public class ReservaSala extends Reserva {

    public static final double TARIFA_HORA_BASE = 12000.0;
    public static final double RECARGO_EQUIPAMIENTO_HORA = 3000.0;

    private String nombreSala;
    private int capacidadPersonas;
    private boolean equipamientoExtra;

    public ReservaSala(String codigoReserva, Socio socio, int duracionHoras, EstadoReserva estado,
                       String nombreSala, int capacidadPersonas, boolean equipamientoExtra)
            throws ValidacionReservaException {
        super(codigoReserva, socio, duracionHoras, estado);
        setNombreSala(nombreSala);
        setCapacidadPersonas(capacidadPersonas);
        setEquipamientoExtra(equipamientoExtra);
    }

    public String getNombreSala() {
        return nombreSala;
    }

    public void setNombreSala(String nombreSala) throws ValidacionReservaException {
        if (nombreSala == null || nombreSala.isBlank()) {
            throw new ValidacionReservaException("El nombre de la sala no puede ser nulo ni vacío.");
        }
        this.nombreSala = nombreSala.trim();
    }

    public int getCapacidadPersonas() {
        return capacidadPersonas;
    }

    public void setCapacidadPersonas(int capacidadPersonas) throws ValidacionReservaException {
        if (capacidadPersonas < 1 || capacidadPersonas > 100) {
            throw new ValidacionReservaException("La capacidad debe estar entre 1 y 100 personas.");
        }
        this.capacidadPersonas = capacidadPersonas;
    }

    public boolean isEquipamientoExtra() {
        return equipamientoExtra;
    }

    public void setEquipamientoExtra(boolean equipamientoExtra) {
        this.equipamientoExtra = equipamientoExtra;
    }

    @Override
    public double calcularCosto() {
        double costoHora = TARIFA_HORA_BASE + (equipamientoExtra ? RECARGO_EQUIPAMIENTO_HORA : 0.0);
        return costoHora * getDuracionHoras();
    }

    @Override
    public String getTipo() {
        return "Reserva Sala";
    }
}