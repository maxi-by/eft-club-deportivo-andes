package cl.clubdeportivoandes.model;

public abstract class Reserva implements Cobrable {

    private int id;
    private String codigoReserva;
    private Socio socio;
    private int duracionHoras;
    private EstadoReserva estado;

    public Reserva(String codigoReserva, Socio socio, int duracionHoras, EstadoReserva estado)
            throws ValidacionReservaException {
        setCodigoReserva(codigoReserva);
        setSocio(socio);
        setDuracionHoras(duracionHoras);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws ValidacionReservaException {
        if (id < 0) {
            throw new ValidacionReservaException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoReserva() {
        return codigoReserva;
    }

    public void setCodigoReserva(String codigoReserva) throws ValidacionReservaException {
        if (codigoReserva == null || codigoReserva.isBlank()) {
            throw new ValidacionReservaException("El código de reserva no puede ser nulo ni vacío.");
        }
        this.codigoReserva = codigoReserva.trim();
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) throws ValidacionReservaException {
        if (socio == null) {
            throw new ValidacionReservaException("Debe asociar un socio a la reserva.");
        }
        this.socio = socio;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) throws ValidacionReservaException {
        if (duracionHoras < 1 || duracionHoras > 8) {
            throw new ValidacionReservaException("La duración debe estar entre 1 y 8 horas.");
        }
        this.duracionHoras = duracionHoras;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) throws ValidacionReservaException {
        if (estado == null) {
            throw new ValidacionReservaException("El estado de la reserva no puede ser nulo.");
        }
        this.estado = estado;
    }

    @Override
    public abstract double calcularCosto();

    public double calcularCosto(double descuentoPorcentaje) throws ValidacionReservaException {
        if (descuentoPorcentaje < 0 || descuentoPorcentaje > 100) {
            throw new ValidacionReservaException("El descuento debe estar entre 0% y 100%.");
        }
        double base = calcularCosto();
        return base - (base * (descuentoPorcentaje / 100.0));
    }

    public abstract String getTipo();

    @Override
    public String generarResumenCobro() {
        long totalRedondeado = Math.round(calcularCosto());
        return codigoReserva + " (" + getTipo() + ") - Socio: "
                + socio.getNombreCompleto() + " - Total: $" + totalRedondeado;
    }
}