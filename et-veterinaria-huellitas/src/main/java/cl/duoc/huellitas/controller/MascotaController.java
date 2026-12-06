package cl.duoc.huellitas.controller;

import cl.duoc.huellitas.dao.PersistenciaException;
import cl.duoc.huellitas.model.DatoInvalidoException;
import cl.duoc.huellitas.model.Mascota;
import cl.duoc.huellitas.repository.MascotaRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class MascotaController {

    private final MascotaRepository mascotaRepository = new MascotaRepository();

    private final ObservableList<Mascota> listaMascotas =
            FXCollections.observableArrayList();

    @FXML
    private TextField codigoField;

    @FXML
    private TextField nombreField;

    @FXML
    private ComboBox<String> especieComboBox;

    @FXML
    private TextField edadField;

    @FXML
    private TextField responsableField;

    @FXML
    private TextField telefonoField;

    @FXML
    private TableView<Mascota> mascotasTable;

    @FXML
    private TableColumn<Mascota, String> codigoColumn;

    @FXML
    private TableColumn<Mascota, String> nombreColumn;

    @FXML
    private TableColumn<Mascota, String> especieColumn;

    @FXML
    private TableColumn<Mascota, Integer> edadColumn;

    @FXML
    private TableColumn<Mascota, String> responsableColumn;

    @FXML
    private TableColumn<Mascota, String> telefonoColumn;

    @FXML
    private Label mensajeLabel;

    @FXML
    public void initialize() {

        especieComboBox.setItems(
                FXCollections.observableArrayList("Perro", "Gato")
        );

        codigoColumn.setCellValueFactory(
                new PropertyValueFactory<>("codigoMascota")
        );

        nombreColumn.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        especieColumn.setCellValueFactory(
                new PropertyValueFactory<>("especie")
        );

        edadColumn.setCellValueFactory(
                new PropertyValueFactory<>("edad")
        );

        responsableColumn.setCellValueFactory(
                new PropertyValueFactory<>("nombreResponsable")
        );

        telefonoColumn.setCellValueFactory(
                new PropertyValueFactory<>("telefono")
        );

        mascotasTable.setItems(listaMascotas);

        cargarMascotas();

        mascotasTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionada) -> {

                    if (seleccionada != null) {
                        mostrarDatos(seleccionada);
                    }
                });
    }

    private void cargarMascotas() {

        try {

            listaMascotas.setAll(
                    mascotaRepository.listarMascotas()
            );

            mensajeLabel.setText(
                    "Mascotas cargadas: " + listaMascotas.size()
            );

        } catch (PersistenciaException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al cargar mascotas",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void registrarMascota() {

        try {

            if (camposVacios()) {
                mensajeLabel.setText(
                        "Complete todos los campos."
                );
                return;
            }

            if (!edadField.getText().trim().matches("\\d+")) {
                mensajeLabel.setText(
                        "La edad debe ser un número entero."
                );
                return;
            }

            if (!nombreField.getText().trim().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {
                mensajeLabel.setText(
                        "El nombre solo debe contener letras."
                );
                return;
            }

            if (!responsableField.getText().trim().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {
                mensajeLabel.setText(
                        "El nombre del responsable solo debe contener letras."
                );
                return;
            }

            int edad = Integer.parseInt(
                    edadField.getText().trim()
            );

            if (edad < 0 || edad > 30) {
                mensajeLabel.setText(
                        "La edad debe estar entre 0 y 30 años."
                );
                return;
            }

            if (!telefonoField.getText().trim().matches("\\d{9}")) {
                mensajeLabel.setText(
                        "El teléfono debe tener 9 dígitos numéricos."
                );
                return;
            }

            Mascota mascota = new Mascota(
                    codigoField.getText().trim(),
                    nombreField.getText().trim(),
                    especieComboBox.getValue(),
                    edad,
                    responsableField.getText().trim(),
                    telefonoField.getText().trim()
            );

            mascotaRepository.registrarMascota(mascota);

            cargarMascotas();
            limpiarCampos();

            mensajeLabel.setText(
                    "Mascota registrada correctamente."
            );

        } catch (NumberFormatException e) {

            mensajeLabel.setText(
                    "La edad ingresada no es válida."
            );

        } catch (DatoInvalidoException | PersistenciaException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "No se pudo registrar la mascota",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void modificarMascota() {

        Mascota seleccionada = mascotasTable
                .getSelectionModel()
                .getSelectedItem();

        if (seleccionada == null) {
            mensajeLabel.setText(
                    "Seleccione una mascota de la tabla."
            );
            return;
        }

        try {

            if (camposVacios()) {
                mensajeLabel.setText(
                        "Complete todos los campos."
                );
                return;
            }

            if (!edadField.getText().trim().matches("\\d+")) {
                mensajeLabel.setText(
                        "La edad debe ser un número entero."
                );
                return;
            }

            int edad = Integer.parseInt(
                    edadField.getText().trim()
            );

            if (edad < 0 || edad > 30) {
                mensajeLabel.setText(
                        "La edad debe estar entre 0 y 30 años."
                );
                return;
            }

            if (!telefonoField.getText().trim().matches("\\d{9}")) {
                mensajeLabel.setText(
                        "El teléfono debe tener 9 dígitos numéricos."
                );
                return;
            }

            Mascota mascotaActualizada = new Mascota(
                    seleccionada.getCodigoMascota(),
                    nombreField.getText().trim(),
                    especieComboBox.getValue(),
                    edad,
                    responsableField.getText().trim(),
                    telefonoField.getText().trim()
            );

            mascotaRepository.actualizarMascota(
                    mascotaActualizada
            );

            cargarMascotas();
            limpiarCampos();

            mensajeLabel.setText(
                    "Mascota modificada correctamente."
            );

        } catch (NumberFormatException e) {

            mensajeLabel.setText(
                    "La edad ingresada no es válida."
            );

        } catch (DatoInvalidoException | PersistenciaException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "No se pudo modificar la mascota",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void eliminarMascota() {

        Mascota seleccionada = mascotasTable
                .getSelectionModel()
                .getSelectedItem();

        if (seleccionada == null) {
            mensajeLabel.setText(
                    "Seleccione una mascota para eliminar."
            );
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Eliminar mascota");
        confirmacion.setHeaderText(
                "¿Está seguro de eliminar esta mascota?"
        );

        confirmacion.setContentText(
                "Mascota: " + seleccionada.getNombre()
        );

        confirmacion.showAndWait().ifPresent(respuesta -> {

            if (respuesta == ButtonType.OK) {

                try {

                    mascotaRepository.eliminarMascota(
                            seleccionada.getCodigoMascota()
                    );

                    cargarMascotas();
                    limpiarCampos();

                    mensajeLabel.setText(
                            "Mascota eliminada correctamente."
                    );

                } catch (PersistenciaException e) {

                    mostrarAlerta(
                            Alert.AlertType.ERROR,
                            "No se pudo eliminar la mascota",
                            e.getMessage()
                    );
                }
            }
        });
    }

    private void mostrarDatos(Mascota mascota) {

        codigoField.setText(
                mascota.getCodigoMascota()
        );

        nombreField.setText(
                mascota.getNombre()
        );

        especieComboBox.setValue(
                mascota.getEspecie()
        );

        edadField.setText(
                String.valueOf(mascota.getEdad())
        );

        responsableField.setText(
                mascota.getNombreResponsable()
        );

        telefonoField.setText(
                mascota.getTelefono()
        );

        codigoField.setEditable(false);

        mensajeLabel.setText(
                "Mascota seleccionada: " + mascota.getNombre()
        );
    }

    @FXML
    private void limpiarCampos() {

        codigoField.clear();
        nombreField.clear();
        especieComboBox.getSelectionModel().clearSelection();
        edadField.clear();
        responsableField.clear();
        telefonoField.clear();

        codigoField.setEditable(true);

        mascotasTable.getSelectionModel().clearSelection();

        mensajeLabel.setText(
                "Formulario limpio."
        );
    }

    private boolean camposVacios() {

        return codigoField.getText().trim().isEmpty()
                || nombreField.getText().trim().isEmpty()
                || especieComboBox.getValue() == null
                || edadField.getText().trim().isEmpty()
                || responsableField.getText().trim().isEmpty()
                || telefonoField.getText().trim().isEmpty();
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