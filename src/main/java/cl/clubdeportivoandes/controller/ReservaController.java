package cl.clubdeportivoandes.controller;

import cl.clubdeportivoandes.dao.PersistenciaException;
import cl.clubdeportivoandes.dao.ReservaJdbcDAO;
import cl.clubdeportivoandes.model.EstadoReserva;
import cl.clubdeportivoandes.model.Reserva;
import cl.clubdeportivoandes.model.ReservaCancha;
import cl.clubdeportivoandes.model.ReservaSala;
import cl.clubdeportivoandes.model.Socio;
import cl.clubdeportivoandes.model.ValidacionReservaException;
import cl.clubdeportivoandes.repository.ReservaRepository;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ReservaController {

    private static final String TIPO_CANCHA = "Reserva Cancha";
    private static final String TIPO_SALA = "Reserva Sala";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final ReservaRepository repository = new ReservaRepository(new ReservaJdbcDAO());

    @FXML private Label lblResumenCobro, lblEstadoApp;
    @FXML private TextField txtCodigo, txtRutSocio, txtNombreSocio, txtTelefonoSocio;
    @FXML private TextField txtDuracionHoras, txtNombreCancha, txtNombreSala, txtCapacidadPersonas, txtBuscar;
    @FXML private ComboBox<String> cmbTipoReserva, cmbEstado;
    @FXML private CheckBox chkIluminacion, chkEquipamientoExtra;

    @FXML private TableView<Reserva> tblReservas;
    @FXML private TableColumn<Reserva, Integer> colId, colDuracion;
    @FXML private TableColumn<Reserva, String> colCodigo, colTipo, colSocio, colEstado, colCosto, colResumen;

    private Reserva reservaEnEdicion;

    @FXML
    private void initialize() {
        cmbTipoReserva.setItems(FXCollections.observableArrayList(TIPO_CANCHA, TIPO_SALA));
        cmbTipoReserva.valueProperty().addListener((obs, oldV, newV) -> actualizarCamposPorTipo());
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "Confirmada", "Cancelada"));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoReserva()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSocio().getNombreCompleto() + " (" + c.getValue().getSocio().getRut() + ")"));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionHoras()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getValor()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatoPesos(c.getValue().calcularCosto())));
        colResumen.setCellValueFactory(c -> new SimpleStringProperty(describirReserva(c.getValue())));

        tblReservas.setPlaceholder(new Label("No hay reservas para mostrar."));
        tblReservas.getSelectionModel().selectedItemProperty().addListener((obs, oldR, newR) -> {
            if (newR != null && reservaEnEdicion == null) {
                cargarEnFormulario(newR);
            }
        });

        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, oldText, newText) -> cargarTabla(newText));
        }

        limpiarCampos();
        cargarTabla(null);
    }

    @FXML
    private void onGuardar() {
        try {
            Reserva r = construirReserva();
            repository.registrarReserva(r);
            limpiarCampos();
            cargarTabla(null);
            mostrarMensaje("Reserva " + r.getCodigoReserva() + " registrada.", "#eef5ec", "#a9cfa1", "#1e4620");
        } catch (ValidacionReservaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        Reserva sel = (reservaEnEdicion != null) ? reservaEnEdicion : tblReservas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Selecciona una reserva de la tabla para actualizar.");
            return;
        }
        try {
            Reserva r = construirReserva();
            r.setId(sel.getId());
            repository.actualizarReserva(r);
            limpiarCampos();
            cargarTabla(null);
            mostrarMensaje("Reserva " + r.getCodigoReserva() + " actualizada.", "#eef5ec", "#a9cfa1", "#1e4620");
        } catch (ValidacionReservaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Reserva sel = tblReservas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Selecciona una reserva de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarReserva(sel.getId());
            limpiarCampos();
            cargarTabla(null);
            mostrarMensaje("Reserva " + sel.getCodigoReserva() + " eliminada.", "#eef5ec", "#a9cfa1", "#1e4620");
        } catch (ValidacionReservaException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onBuscar() {
        cargarTabla(txtBuscar.getText());
    }

    @FXML
    private void onLimpiar() {
        limpiarCampos();
        txtBuscar.clear();
        mostrarMensaje("Formulario limpio.", "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void cargarTabla(String filtro) {
        try {
            List<Reserva> lista = (filtro == null || filtro.isBlank())
                    ? repository.listarReservas()
                    : repository.buscarPorTexto(filtro);
            tblReservas.setItems(FXCollections.observableArrayList(lista));
            lblResumenCobro.setText("Total recaudado: " + formatoPesos(repository.calcularTotalRecaudado(lista)));
        } catch (PersistenciaException e) {
            tblReservas.getItems().clear();
            lblResumenCobro.setText("Total recaudado: $0");
            mostrarError("Error al cargar reservas: " + e.getMessage());
        }
    }

    private Reserva construirReserva() throws ValidacionReservaException {
        String tipo = cmbTipoReserva.getValue();
        if (tipo == null || tipo.isBlank()) {
            throw new ValidacionReservaException("Selecciona un tipo de reserva.");
        }
        String estadoVal = cmbEstado.getValue();
        if (estadoVal == null || estadoVal.isBlank()) {
            throw new ValidacionReservaException("Selecciona un estado.");
        }

        Socio socio = new Socio(txtRutSocio.getText().trim(), txtNombreSocio.getText().trim(), txtTelefonoSocio.getText().trim());
        int duracion = leerEntero(txtDuracionHoras.getText(), "La duración debe ser un número entero.");
        EstadoReserva estado = new EstadoReserva(estadoVal);

        if (TIPO_SALA.equals(tipo)) {
            int cap = leerEntero(txtCapacidadPersonas.getText(), "La capacidad debe ser un número entero.");
            return new ReservaSala(txtCodigo.getText().trim(), socio, duracion, estado,
                    txtNombreSala.getText().trim(), cap, chkEquipamientoExtra.isSelected());
        }
        return new ReservaCancha(txtCodigo.getText().trim(), socio, duracion, estado,
                txtNombreCancha.getText().trim(), chkIluminacion.isSelected());
    }

    private void cargarEnFormulario(Reserva r) {
        reservaEnEdicion = r;
        cmbTipoReserva.setValue(r.getTipo());
        actualizarCamposPorTipo();
        txtCodigo.setText(r.getCodigoReserva());
        txtRutSocio.setText(r.getSocio().getRut());
        txtNombreSocio.setText(r.getSocio().getNombreCompleto());
        txtTelefonoSocio.setText(r.getSocio().getTelefono());
        txtDuracionHoras.setText(String.valueOf(r.getDuracionHoras()));
        cmbEstado.setValue(r.getEstado().getValor());

        if (r instanceof ReservaSala s) {
            txtNombreSala.setText(s.getNombreSala());
            txtCapacidadPersonas.setText(String.valueOf(s.getCapacidadPersonas()));
            chkEquipamientoExtra.setSelected(s.isEquipamientoExtra());
        } else if (r instanceof ReservaCancha c) {
            txtNombreCancha.setText(c.getNombreCancha());
            chkIluminacion.setSelected(c.isIluminacion());
        }
        mostrarMensaje("Editando reserva " + r.getCodigoReserva() + ".", "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void actualizarCamposPorTipo() {
        boolean esCancha = TIPO_CANCHA.equals(cmbTipoReserva.getValue());
        boolean esSala = TIPO_SALA.equals(cmbTipoReserva.getValue());

        txtNombreCancha.setDisable(!esCancha);
        chkIluminacion.setDisable(!esCancha);
        if (!esCancha) {
            txtNombreCancha.clear();
            chkIluminacion.setSelected(false);
        }

        txtNombreSala.setDisable(!esSala);
        txtCapacidadPersonas.setDisable(!esSala);
        chkEquipamientoExtra.setDisable(!esSala);
        if (!esSala) {
            txtNombreSala.clear();
            txtCapacidadPersonas.clear();
            chkEquipamientoExtra.setSelected(false);
        }
    }

    private void limpiarCampos() {
        reservaEnEdicion = null;
        cmbTipoReserva.setValue(TIPO_CANCHA);
        cmbEstado.setValue("Pendiente");
        for (TextField tf : List.of(txtCodigo, txtRutSocio, txtNombreSocio, txtTelefonoSocio,
                txtDuracionHoras, txtNombreCancha, txtNombreSala, txtCapacidadPersonas)) {
            tf.clear();
        }
        chkIluminacion.setSelected(false);
        chkEquipamientoExtra.setSelected(false);
        actualizarCamposPorTipo();
        tblReservas.getSelectionModel().clearSelection();
    }

    private String describirReserva(Reserva r) {
        if (r instanceof ReservaCancha cancha) {
            return cancha.getNombreCancha() + (cancha.isIluminacion() ? " (Con iluminación)" : " (Sin iluminación)");
        }
        if (r instanceof ReservaSala sala) {
            return sala.getNombreSala() + " - Cap. " + sala.getCapacidadPersonas()
                    + (sala.isEquipamientoExtra() ? " + Equipo extra" : "");
        }
        return r.toString();
    }

    private int leerEntero(String txt, String msg) {
        try {
            return Integer.parseInt(txt.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(msg);
        }
    }

    private String formatoPesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarError(String msg) {
        mostrarMensaje(msg, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String msg, String fondo, String borde, String texto) {
        lblEstadoApp.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblEstadoApp.setText(msg);
    }
}