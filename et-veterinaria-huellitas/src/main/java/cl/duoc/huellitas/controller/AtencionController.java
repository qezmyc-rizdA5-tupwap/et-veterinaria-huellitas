
package cl.duoc.huellitas.controller;

import cl.duoc.huellitas.dao.PersistenciaException;
import cl.duoc.huellitas.model.AtencionVeterinaria;
import cl.duoc.huellitas.model.ConsultaGeneral;
import cl.duoc.huellitas.model.DatoInvalidoException;
import cl.duoc.huellitas.model.Mascota;
import cl.duoc.huellitas.model.Vacunacion;
import cl.duoc.huellitas.repository.AtencionRepository;
import cl.duoc.huellitas.repository.MascotaRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

public class AtencionController {

    @FXML private TextField codigoField;
    @FXML private TextField fechaHoraField;
    @FXML private TextField profesionalField;
    @FXML private TextField buscarAtencionField;

    @FXML private ComboBox<Mascota> mascotaComboBox;
    @FXML private ComboBox<String> tipoComboBox;
    @FXML private ComboBox<String> vacunaComboBox;

    @FXML private TextField motivoField;
    @FXML private TextField duracionField;
    @FXML private TextField dosisField;

    @FXML private VBox consultaBox;
    @FXML private VBox vacunacionBox;

    @FXML private TableView<AtencionVeterinaria> atencionesTable;

    @FXML private TableColumn<AtencionVeterinaria, String> codigoColumn;
    @FXML private TableColumn<AtencionVeterinaria, String> mascotaColumn;
    @FXML private TableColumn<AtencionVeterinaria, String> tipoColumn;
    @FXML private TableColumn<AtencionVeterinaria, String> fechaColumn;
    @FXML private TableColumn<AtencionVeterinaria, String> profesionalColumn;
    @FXML private TableColumn<AtencionVeterinaria, String> detalleColumn;
    @FXML private TableColumn<AtencionVeterinaria, String> duracionDosisColumn;
    @FXML private TableColumn<AtencionVeterinaria, String> estadoColumn;
    @FXML private TableColumn<AtencionVeterinaria, String> costoColumn;

    @FXML private Label mensajeLabel;

    private final AtencionRepository atencionRepository = new AtencionRepository();
    private final MascotaRepository mascotaRepository = new MascotaRepository();

    private final ObservableList<AtencionVeterinaria> listaAtenciones =
            FXCollections.observableArrayList();

    private FilteredList<AtencionVeterinaria> atencionesFiltradas;

    private final DateTimeFormatter formatoFecha =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @FXML
    public void initialize() {

        tipoComboBox.setItems(FXCollections.observableArrayList(
                "CONSULTA",
                "VACUNACION"
        ));

        vacunaComboBox.setItems(FXCollections.observableArrayList(
                "Antirrábica",
                "Triple felina",
                "Séxtuple canina"
        ));

        configurarColumnas();

        atencionesFiltradas = new FilteredList<>(listaAtenciones, atencion -> true);
        atencionesTable.setItems(atencionesFiltradas);

        buscarAtencionField.textProperty().addListener((observable, anterior, nuevo) -> {

            String filtro = nuevo == null
                    ? ""
                    : nuevo.trim().toLowerCase();

            atencionesFiltradas.setPredicate(atencion -> {

                if (filtro.isEmpty()) {
                    return true;
                }

                String codigo = textoSeguro(atencion.getCodigoAtencion());
                String nombreMascota = atencion.getMascota() == null
                        ? ""
                        : textoSeguro(atencion.getMascota().getNombre());

                String estado = textoSeguro(atencion.getEstado());
                String tipo = textoSeguro(atencion.getTipoAtencion());
                String profesional = textoSeguro(atencion.getProfesional());
                String fecha = textoSeguro(atencion.getFechaHora());
                String detalle = obtenerDetalle(atencion).toLowerCase();

                return codigo.contains(filtro)
                        || nombreMascota.contains(filtro)
                        || estado.contains(filtro)
                        || tipo.contains(filtro)
                        || profesional.contains(filtro)
                        || fecha.contains(filtro)
                        || detalle.contains(filtro);
            });
        });

        tipoComboBox.setOnAction(event -> cambiarFormulario());

        fechaHoraField.setText(
                LocalDateTime.now().format(formatoFecha)
        );

        cambiarFormulario();
        cargarMascotas();
        cargarAtenciones();
        generarCodigo();
    }

    private void configurarColumnas() {

        codigoColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        textoSeguro(cell.getValue().getCodigoAtencion())
                )
        );

        mascotaColumn.setCellValueFactory(cell -> {
            Mascota mascota = cell.getValue().getMascota();

            return new SimpleStringProperty(
                    mascota == null ? "" : textoSeguro(mascota.getNombre())
            );
        });

        tipoColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        textoSeguro(cell.getValue().getTipoAtencion())
                )
        );

        fechaColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        textoSeguro(cell.getValue().getFechaHora())
                )
        );

        profesionalColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        textoSeguro(cell.getValue().getProfesional())
                )
        );

        detalleColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        obtenerDetalle(cell.getValue())
                )
        );

        duracionDosisColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        obtenerDuracionDosis(cell.getValue())
                )
        );

        estadoColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        textoSeguro(cell.getValue().getEstado())
                )
        );

        costoColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        String.format("$%,.0f",
                                cell.getValue().calcularCosto())
                )
        );
    }

    private String obtenerDetalle(AtencionVeterinaria atencion) {

        if (atencion instanceof ConsultaGeneral) {

            ConsultaGeneral consulta = (ConsultaGeneral) atencion;

            return consulta.getMotivoConsulta();

        } else if (atencion instanceof Vacunacion) {

            Vacunacion vacunacion = (Vacunacion) atencion;

            return vacunacion.getNombreVacuna();
        }

        return "";
    }

    private String obtenerDuracionDosis(AtencionVeterinaria atencion) {

        if (atencion instanceof ConsultaGeneral) {

            ConsultaGeneral consulta = (ConsultaGeneral) atencion;

            return consulta.getDuracionMinutos() + " minutos";

        } else if (atencion instanceof Vacunacion) {

            Vacunacion vacunacion = (Vacunacion) atencion;

            return String.format("%.2f ml", vacunacion.getDosisMl());
        }

        return "";
    }

    private String textoSeguro(String texto) {

        return texto == null ? "" : texto.toLowerCase();
    }

    private void cargarMascotas() {

        try {

            ArrayList<Mascota> mascotas =
                    mascotaRepository.listarMascotas();

            mascotaComboBox.setItems(
                    FXCollections.observableArrayList(mascotas)
            );

        } catch (PersistenciaException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al cargar mascotas",
                    e.getMessage()
            );
        }
    }

    private void cargarAtenciones() {

        try {

            ArrayList<AtencionVeterinaria> atenciones =
                    atencionRepository.listarAtenciones();

            listaAtenciones.setAll(atenciones);

            generarCodigo();

        } catch (PersistenciaException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al cargar atenciones",
                    e.getMessage()
            );
        }
    }

    private void cambiarFormulario() {

        String tipo = tipoComboBox.getValue();

        boolean esConsulta = "CONSULTA".equals(tipo);

        consultaBox.setVisible(esConsulta);
        consultaBox.setManaged(esConsulta);

        vacunacionBox.setVisible("VACUNACION".equals(tipo));
        vacunacionBox.setManaged("VACUNACION".equals(tipo));
    }

    @FXML
    private void registrarAtencion() {

        try {

            if (camposComunesVacios()) {
                mostrarMensaje("Complete todos los datos generales.");
                return;
            }

            Mascota mascota = mascotaComboBox.getValue();
            String tipo = tipoComboBox.getValue();

            if (mascota == null || tipo == null) {
                mostrarMensaje("Seleccione una mascota y un tipo de atención.");
                return;
            }

            if (!profesionalField.getText().trim().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ. ]+")) {
                mensajeLabel.setText(
                        "El nombre del profesional solo debe contener letras."
                );
                return;
            }

            LocalDateTime fechaHora = LocalDateTime.parse(
                    fechaHoraField.getText().trim(),
                    formatoFecha
            );

            String fecha = fechaHora.format(formatoFecha);
            String codigo = codigoField.getText();
            String profesional = profesionalField.getText().trim();

            AtencionVeterinaria atencion;

            if ("CONSULTA".equals(tipo)) {

                if (motivoField.getText().trim().isEmpty()
                        || duracionField.getText().trim().isEmpty()) {

                    mostrarMensaje("Complete el motivo y la duración de la consulta.");
                    return;
                }

                String motivo = motivoField.getText().trim();

                if (motivo.length() > 120) {
                    mostrarMensaje("El motivo no puede superar los 120 caracteres.");
                    return;
                }

                int duracion = Integer.parseInt(
                        duracionField.getText().trim()
                );

                if (duracion < 15 || duracion > 90) {
                    mostrarMensaje("La duración debe estar entre 15 y 90 minutos.");
                    return;
                }

                atencion = new ConsultaGeneral(
                        codigo,
                        fecha,
                        profesional,
                        "AGENDADA",
                        mascota,
                        motivo,
                        duracion
                );

            } else {

                if (vacunaComboBox.getValue() == null
                        || dosisField.getText().trim().isEmpty()) {

                    mostrarMensaje("Seleccione una vacuna e ingrese la dosis.");
                    return;
                }

                double dosis = Double.parseDouble(
                        dosisField.getText().trim().replace(",", ".")
                );

                if (dosis < 0.1 || dosis > 5.0) {
                    mostrarMensaje("La dosis debe estar entre 0.1 y 5.0 ml.");
                    return;
                }

                atencion = new Vacunacion(
                        codigo,
                        fecha,
                        profesional,
                        "AGENDADA",
                        mascota,
                        vacunaComboBox.getValue(),
                        dosis
                );
            }

            atencionRepository.registrarAtencion(atencion);

            mostrarMensaje("Atención registrada correctamente.");

            limpiarFormulario();
            cargarAtenciones();

        } catch (NumberFormatException e) {

            mostrarMensaje("La duración y la dosis deben contener números válidos.");

        } catch (java.time.format.DateTimeParseException e) {

            mostrarMensaje("La fecha debe tener el formato AAAA-MM-DD HH:MM:SS.");

        } catch (DatoInvalidoException | PersistenciaException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "No se pudo registrar",
                    e.getMessage()
            );
        }
    }

    private boolean camposComunesVacios() {

        return fechaHoraField.getText().trim().isEmpty()
                || profesionalField.getText().trim().isEmpty();
    }

    @FXML
    private void cambiarEstado() {

        AtencionVeterinaria seleccionada =
                atencionesTable.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarMensaje("Seleccione una atención de la tabla.");
            return;
        }

        ArrayList<String> estados = new ArrayList<>(
                Arrays.asList("AGENDADA", "EN ATENCION", "FINALIZADA")
        );

        ChoiceDialog<String> dialogo =
                new ChoiceDialog<>(seleccionada.getEstado(), estados);

        dialogo.setTitle("Cambiar estado");
        dialogo.setHeaderText("Actualizar estado de la atención");
        dialogo.setContentText("Seleccione el nuevo estado:");

        Optional<String> resultado = dialogo.showAndWait();

        resultado.ifPresent(estado -> {

            try {

                atencionRepository.actualizarEstadoAtencion(
                        seleccionada.getCodigoAtencion(),
                        estado
                );

                mostrarMensaje("Estado actualizado correctamente.");
                cargarAtenciones();

            } catch (PersistenciaException e) {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error al actualizar",
                        e.getMessage()
                );
            }
        });
    }

    @FXML
    private void eliminarAtencion() {

        AtencionVeterinaria seleccionada =
                atencionesTable.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarMensaje("Seleccione una atención para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Eliminar atención");
        confirmacion.setHeaderText("¿Está seguro de eliminar esta atención?");
        confirmacion.setContentText(
                "Código: " + seleccionada.getCodigoAtencion()
        );

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent()
                && resultado.get() == ButtonType.OK) {

            try {

                atencionRepository.eliminarAtencion(
                        seleccionada.getCodigoAtencion()
                );

                mostrarMensaje("Atención eliminada correctamente.");
                cargarAtenciones();

            } catch (PersistenciaException e) {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error al eliminar",
                        e.getMessage()
                );
            }
        }
    }

    @FXML
    private void abrirMascotas() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/huellitas/mascotas-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("Gestión de mascotas");
            ventana.setScene(new Scene(root));
            ventana.setMinWidth(800);
            ventana.setMinHeight(550);

            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            cargarMascotas();

        } catch (IOException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al abrir mascotas",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void limpiarFormulario() {

        profesionalField.clear();
        motivoField.clear();
        duracionField.clear();
        dosisField.clear();

        mascotaComboBox.getSelectionModel().clearSelection();
        tipoComboBox.getSelectionModel().clearSelection();
        vacunaComboBox.getSelectionModel().clearSelection();

        fechaHoraField.setText(
                LocalDateTime.now().format(formatoFecha)
        );

        cambiarFormulario();
        generarCodigo();

        mostrarMensaje("Formulario limpio.");
    }

    private void generarCodigo() {

        int anio = LocalDateTime.now().getYear();
        int mayor = 0;

        for (AtencionVeterinaria atencion : listaAtenciones) {

            String codigo = atencion.getCodigoAtencion();

            if (codigo != null && codigo.startsWith("AT-" + anio + "-")) {

                try {

                    int numero = Integer.parseInt(
                            codigo.substring(codigo.lastIndexOf("-") + 1)
                    );

                    if (numero > mayor) {
                        mayor = numero;
                    }

                } catch (NumberFormatException ignored) {
                    // Ignora códigos que no tengan el formato esperado.
                }
            }
        }

        codigoField.setText(
                String.format("AT-%d-%04d", anio, mayor + 1)
        );
    }

    private void mostrarMensaje(String mensaje) {

        mensajeLabel.setText(mensaje);
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
