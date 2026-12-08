package cl.clubdeportivoandes.model;

public class Socio {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Socio(String rut, String nombreCompleto, String telefono) throws ValidacionReservaException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionReservaException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionReservaException("El RUT del socio no puede estar vacío.");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionReservaException {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new ValidacionReservaException("El nombre completo del socio es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionReservaException {
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new ValidacionReservaException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}