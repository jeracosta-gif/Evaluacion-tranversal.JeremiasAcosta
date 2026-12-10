package cl.duoc.amestris.registro_transmutaciones_amestris.controller;

import cl.duoc.amestris.registro_transmutaciones_amestris.dao.ValidAmestrisException;
import cl.duoc.amestris.registro_transmutaciones_amestris.model.Alquimista;
import cl.duoc.amestris.registro_transmutaciones_amestris.model.GrabadoCirculo;
import cl.duoc.amestris.registro_transmutaciones_amestris.model.OperacionAlquimica;
import cl.duoc.amestris.registro_transmutaciones_amestris.model.TransmutacionMaterial;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainController {

    private static final String RUTA_FXML_ALQUIMISTA =
            "/cl/duoc/amestris/registro_transmutaciones_amestris/Alquimista.fxml";
    private static final String RUTA_FXML_OPERACION =
            "/cl/duoc/amestris/registro_transmutaciones_amestris/OperacionAlquimica.fxml";

    private static final ObservableList<Alquimista> ALQUIMISTAS = FXCollections.observableArrayList();
    private static final ObservableList<OperacionAlquimica> OPERACIONES = FXCollections.observableArrayList();

    private static int contadorAlquimista = 1;
    private static int contadorOperacion = 1;

    @FXML private TextField txtNombreAlquimista;
    @FXML private ComboBox<String> cbRango;
    @FXML private TableView<Alquimista> tablaAlquimistas;
    @FXML private TableColumn<Alquimista, String> colCodigoAlquimista;
    @FXML private TableColumn<Alquimista, String> colNombreAlquimista;
    @FXML private TableColumn<Alquimista, String> colRango;
    @FXML private Label lblMensajeAlquimista;

    @FXML private ComboBox<String> cbTipoOperacion;
    @FXML private ComboBox<Alquimista> cbAlquimistaOperacion;
    @FXML private ComboBox<String> cbUbicacion;
    @FXML private TextField txtEstabilidad;

    @FXML private TitledPane panelTransmutacion;
    @FXML private TextField txtNombreTransmutacion;
    @FXML private TextField txtMasaKg;
    @FXML private CheckBox chkCambioEstado;
    @FXML private ComboBox<String> cbEstadoFisico;

    @FXML private TitledPane panelGrabado;
    @FXML private TextField txtComplejidad;
    @FXML private ComboBox<String> cbMaterialidad;

    @FXML private TableView<OperacionAlquimica> tablaOperaciones;
    @FXML private TableColumn<OperacionAlquimica, String> colCodigoOperacion;
    @FXML private TableColumn<OperacionAlquimica, String> colTipoOperacion;
    @FXML private TableColumn<OperacionAlquimica, String> colAlquimistaOperacion;
    @FXML private TableColumn<OperacionAlquimica, String> colUbicacionOperacion;
    @FXML private TableColumn<OperacionAlquimica, String> colEstabilidadOperacion;
    @FXML private TableColumn<OperacionAlquimica, String> colValorBaseOperacion;
    @FXML private Label lblMensajeOperacion;

    @FXML
    public void initialize() {
        if (cbRango != null) {
            cbRango.setItems(FXCollections.observableArrayList(Alquimista.RANGOS_VALIDOS));
        }
        if (tablaAlquimistas != null) {
            colCodigoAlquimista.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoAlquimista()));
            colNombreAlquimista.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
            colRango.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRango()));
            tablaAlquimistas.setItems(ALQUIMISTAS);
        }

        if (cbTipoOperacion != null) {
            cbTipoOperacion.setItems(FXCollections.observableArrayList(
                    TransmutacionMaterial.TIPO,
                    GrabadoCirculo.TIPO
            ));
            cbTipoOperacion.valueProperty().addListener((obs, anterior, actual) -> actualizarPaneles());
        }
        if (cbAlquimistaOperacion != null) {
            cbAlquimistaOperacion.setItems(ALQUIMISTAS);
        }
        if (cbUbicacion != null) {
            cbUbicacion.setItems(FXCollections.observableArrayList(OperacionAlquimica.UBICACIONES_VALIDAS));
        }
        if (cbEstadoFisico != null) {
            cbEstadoFisico.setItems(FXCollections.observableArrayList(TransmutacionMaterial.ESTADOS_FISICOS));
        }
        if (cbMaterialidad != null) {
            cbMaterialidad.setItems(FXCollections.observableArrayList(GrabadoCirculo.MATERIALIDADES_VALIDAS));
        }
        if (tablaOperaciones != null) {
            colCodigoOperacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoOperacion()));
            colTipoOperacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
            colAlquimistaOperacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlquimista().getNombreCompleto()));
            colUbicacionOperacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUbicacion()));
            colEstabilidadOperacion.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getFactorEstabilidad())));
            colValorBaseOperacion.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getValorBase())));
            tablaOperaciones.setItems(OPERACIONES);
        }

        actualizarPaneles();
    }

    @FXML
    private void onRegistrarAlquimista() {
        try {
            String codigo = String.format("ALM-%04d", contadorAlquimista++);
            String nombre = txtNombreAlquimista.getText();
            String rango = cbRango.getValue();

            Alquimista alquimista = new Alquimista(codigo, nombre, rango);
            ALQUIMISTAS.add(alquimista);
            limpiarAlquimista();
            lblMensajeAlquimista.setText("Alquimista registrado: " + codigo);
        } catch (IllegalArgumentException e) {
            lblMensajeAlquimista.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelarAlquimista() {
        limpiarAlquimista();
        lblMensajeAlquimista.setText("");
    }

    @FXML
    private void onEliminarAlquimista() {
        Alquimista seleccionado = tablaAlquimistas.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensajeAlquimista.setText("Selecciona un alquimista.");
            return;
        }
        ALQUIMISTAS.remove(seleccionado);
        lblMensajeAlquimista.setText("Alquimista eliminado.");
    }

    @FXML
    private void onRegistrarOperacion() {
        try {
            if (ALQUIMISTAS.isEmpty()) {
                lblMensajeOperacion.setText("Primero registra un alquimista.");
                return;
            }

            String tipo = cbTipoOperacion.getValue();
            Alquimista alquimista = cbAlquimistaOperacion.getValue();
            String ubicacion = cbUbicacion.getValue();
            double estabilidad = Double.parseDouble(txtEstabilidad.getText().trim());
            String codigo = String.format("ALQ-%s%03d", codigoRegion(ubicacion), contadorOperacion++);

            if (TransmutacionMaterial.TIPO.equals(tipo)) {
                String nombre = txtNombreTransmutacion.getText();
                double masa = Double.parseDouble(txtMasaKg.getText().trim());
                boolean cambiaEstado = chkCambioEstado.isSelected();
                String estadoFisico = cbEstadoFisico.getValue();
                int valorBase = (int) (10000 + masa * 500 + (cambiaEstado ? 5000 : 0));

                OperacionAlquimica op = new TransmutacionMaterial(
                        codigo, alquimista, ubicacion, estabilidad, valorBase,
                        nombre, masa, estadoFisico, cambiaEstado
                );
                OPERACIONES.add(op);
            } else if (GrabadoCirculo.TIPO.equals(tipo)) {
                int complejidad = Integer.parseInt(txtComplejidad.getText().trim());
                String materialidad = cbMaterialidad.getValue();
                int valorBase = 10000 + complejidad * 3000;

                OperacionAlquimica op = new GrabadoCirculo(
                        codigo, alquimista, ubicacion, estabilidad, valorBase,
                        complejidad, materialidad
                );
                OPERACIONES.add(op);
            } else {
                lblMensajeOperacion.setText("Selecciona un tipo de operación.");
                return;
            }

            limpiarOperacion();
            lblMensajeOperacion.setText("Operación registrada: " + codigo);
        } catch (NumberFormatException e) {
            lblMensajeOperacion.setText("Revisa los campos numéricos.");
        } catch (IllegalArgumentException | ValidAmestrisException e) {
            lblMensajeOperacion.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelarOperacion() {
        limpiarOperacion();
        lblMensajeOperacion.setText("");
    }

    @FXML
    private void onEliminarOperacion() {
        OperacionAlquimica seleccionada = tablaOperaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensajeOperacion.setText("Selecciona una operación.");
            return;
        }
        OPERACIONES.remove(seleccionada);
        lblMensajeOperacion.setText("Operación eliminada.");
    }

    @FXML
    private void irAOperaciones(ActionEvent event) {
        cambiarVista(event, RUTA_FXML_OPERACION);
    }

    @FXML
    private void irAAlquimistas(ActionEvent event) {
        cambiarVista(event, RUTA_FXML_ALQUIMISTA);
    }

    private void cambiarVista(ActionEvent event, String ruta) {
        try {
            URL url = getClass().getResource(ruta);
            Parent root = FXMLLoader.load(url);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            lblMensajeOperacion.setText("Error al cambiar de vista.");
        }
    }

    private String codigoRegion(String ubicacion) {
        if ("Central".equals(ubicacion)) return "CN";
        if ("Resembool".equals(ubicacion)) return "RB";
        if ("Liore".equals(ubicacion)) return "LR";
        if ("Briggs".equals(ubicacion)) return "BR";
        return "AM";
    }

    private void actualizarPaneles() {
        String tipo = cbTipoOperacion != null ? cbTipoOperacion.getValue() : null;
        if (panelTransmutacion != null) {
            panelTransmutacion.setDisable(!TransmutacionMaterial.TIPO.equals(tipo));
        }
        if (panelGrabado != null) {
            panelGrabado.setDisable(!GrabadoCirculo.TIPO.equals(tipo));
        }
    }

    private void limpiarAlquimista() {
        if (txtNombreAlquimista != null) txtNombreAlquimista.clear();
        if (cbRango != null) cbRango.getSelectionModel().clearSelection();
    }

    private void limpiarOperacion() {
        if (cbTipoOperacion != null) cbTipoOperacion.getSelectionModel().clearSelection();
        if (cbAlquimistaOperacion != null) cbAlquimistaOperacion.getSelectionModel().clearSelection();
        if (cbUbicacion != null) cbUbicacion.getSelectionModel().clearSelection();
        if (txtEstabilidad != null) txtEstabilidad.clear();
        if (txtNombreTransmutacion != null) txtNombreTransmutacion.clear();
        if (txtMasaKg != null) txtMasaKg.clear();
        if (chkCambioEstado != null) chkCambioEstado.setSelected(false);
        if (cbEstadoFisico != null) cbEstadoFisico.getSelectionModel().clearSelection();
        if (txtComplejidad != null) txtComplejidad.clear();
        if (cbMaterialidad != null) cbMaterialidad.getSelectionModel().clearSelection();
        actualizarPaneles();
    }
}
