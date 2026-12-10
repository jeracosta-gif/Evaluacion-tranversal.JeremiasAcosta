package cl.duoc.amestris.registro_transmutaciones_amestris.controller;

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

    private static int secuenciaAlquimista = 1;
    private static int secuenciaOperacion = 1;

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
        configurarVistaAlquimistas();
        configurarVistaOperaciones();
    }

    private void configurarVistaAlquimistas() {
        if (cbRango != null) {
            cbRango.setItems(FXCollections.observableArrayList(Alquimista.RANGOS_VALIDOS));
        }
        if (tablaAlquimistas != null) {
            colCodigoAlquimista.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoAlquimista()));
            colNombreAlquimista.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
            colRango.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRango()));
            tablaAlquimistas.setItems(ALQUIMISTAS);
        }
    }

    private void configurarVistaOperaciones() {
        if (cbTipoOperacion != null) {
            cbTipoOperacion.setItems(FXCollections.observableArrayList(
                    TransmutacionMaterial.TIPO,
                    GrabadoCirculo.TIPO
            ));
            cbTipoOperacion.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPanelesPorTipo(newVal));
            actualizarPanelesPorTipo(null);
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
    }

    private void actualizarPanelesPorTipo(String tipoSeleccionado) {
        boolean esTransmutacion = TransmutacionMaterial.TIPO.equals(tipoSeleccionado);
        boolean esGrabado = GrabadoCirculo.TIPO.equals(tipoSeleccionado);

        if (panelTransmutacion != null) {
            panelTransmutacion.setDisable(!esTransmutacion);
        }
        if (panelGrabado != null) {
            panelGrabado.setDisable(!esGrabado);
        }
    }

    @FXML
    private void onRegistrarAlquimista() {
        try {
            String codigo = generarCodigoAlquimista();
            String nombre = txtNombreAlquimista.getText();
            String rango = cbRango.getValue();

            Alquimista alquimista = new Alquimista(codigo, nombre, rango);
            ALQUIMISTAS.add(alquimista);
            limpiarFormularioAlquimista();
            mostrarMensaje(lblMensajeAlquimista, "Alquimista registrado con código " + codigo + ".");
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(lblMensajeAlquimista, ex.getMessage());
        }
    }

    @FXML
    private void onCancelarAlquimista() {
        limpiarFormularioAlquimista();
        mostrarMensaje(lblMensajeAlquimista, "");
    }

    @FXML
    private void onEliminarAlquimista() {
        Alquimista seleccionado = tablaAlquimistas.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje(lblMensajeAlquimista, "Selecciona un alquimista de la tabla.");
            return;
        }
        ALQUIMISTAS.remove(seleccionado);
        mostrarMensaje(lblMensajeAlquimista, "Alquimista eliminado.");
    }

    @FXML
    private void onRegistrarOperacion() {
        try {
            if (ALQUIMISTAS.isEmpty()) {
                mostrarMensaje(lblMensajeOperacion, "Debes registrar al menos un alquimista antes de crear una operación.");
                return;
            }

            String tipo = cbTipoOperacion.getValue();
            Alquimista alquimista = cbAlquimistaOperacion.getValue();
            String ubicacion = cbUbicacion.getValue();
            double estabilidad = Double.parseDouble(txtEstabilidad.getText().trim());
            String codigo = generarCodigoOperacion(ubicacion);

            OperacionAlquimica operacion;
            if (TransmutacionMaterial.TIPO.equals(tipo)) {
                String nombreTransmutacion = txtNombreTransmutacion.getText();
                double masaKg = Double.parseDouble(txtMasaKg.getText().trim());
                boolean cambiaEstado = chkCambioEstado.isSelected();
                String estadoFisico = cbEstadoFisico.getValue();
                int valorBase = calcularValorBaseTransmutacion(masaKg, cambiaEstado);

                operacion = new TransmutacionMaterial(
                        codigo, alquimista, ubicacion, estabilidad, valorBase,
                        nombreTransmutacion, masaKg, estadoFisico, cambiaEstado
                );
            } else if (GrabadoCirculo.TIPO.equals(tipo)) {
                int complejidad = Integer.parseInt(txtComplejidad.getText().trim());
                String materialidad = cbMaterialidad.getValue();
                int valorBase = calcularValorBaseGrabado(complejidad, materialidad);

                operacion = new GrabadoCirculo(
                        codigo, alquimista, ubicacion, estabilidad, valorBase,
                        complejidad, materialidad
                );
            } else {
                mostrarMensaje(lblMensajeOperacion, "Selecciona un tipo de operación.");
                return;
            }

            OPERACIONES.add(operacion);
            limpiarFormularioOperacion();
            mostrarMensaje(
                    lblMensajeOperacion,
                    "Operación " + codigo + " registrada. Valor base: " + operacion.getValorBase()
                            + " | Equivalente estimado: " + operacion.calcularEquivalenteEstimado()
            );
        } catch (NumberFormatException ex) {
            mostrarMensaje(lblMensajeOperacion, "Revisa los campos numéricos ingresados.");
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(lblMensajeOperacion, ex.getMessage());
        }
    }

    private int calcularValorBaseTransmutacion(double masaKg, boolean cambiaEstado) {
        double calculo = 10000.0 + (masaKg * 500.0) + (cambiaEstado ? 5000.0 : 0.0);
        return limitarValorBase((int) Math.round(calculo));
    }

    private int calcularValorBaseGrabado(int complejidad, String materialidad) {
        int extraMaterial = 0;
        if ("Metal".equalsIgnoreCase(materialidad)) {
            extraMaterial = 8000;
        } else if ("Tinta".equalsIgnoreCase(materialidad)) {
            extraMaterial = 4000;
        } else if ("Tiza".equalsIgnoreCase(materialidad)) {
            extraMaterial = 1500;
        }
        int calculo = 10000 + (complejidad * 3000) + extraMaterial;
        return limitarValorBase(calculo);
    }

    private int limitarValorBase(int valor) {
        if (valor < OperacionAlquimica.VALOR_BASE_MINIMO) {
            return OperacionAlquimica.VALOR_BASE_MINIMO;
        }
        if (valor > OperacionAlquimica.VALOR_BASE_MAXIMO) {
            return OperacionAlquimica.VALOR_BASE_MAXIMO;
        }
        return valor;
    }

    @FXML
    private void onCancelarOperacion() {
        limpiarFormularioOperacion();
        mostrarMensaje(lblMensajeOperacion, "");
    }

    @FXML
    private void onEliminarOperacion() {
        OperacionAlquimica seleccionada = tablaOperaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje(lblMensajeOperacion, "Selecciona una operación de la tabla.");
            return;
        }
        OPERACIONES.remove(seleccionada);
        mostrarMensaje(lblMensajeOperacion, "Operación eliminada.");
    }

    @FXML
    private void irAOperaciones(ActionEvent event) {
        cambiarEscena(event, RUTA_FXML_OPERACION);
    }

    @FXML
    private void irAAlquimistas(ActionEvent event) {
        cambiarEscena(event, RUTA_FXML_ALQUIMISTA);
    }

    private void cambiarEscena(ActionEvent event, String rutaFxml) {
        try {
            URL url = getClass().getResource(rutaFxml);
            if (url == null) {
                throw new IOException("No se encontró el archivo FXML: " + rutaFxml);
            }
            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException ex) {
            Label destino = lblMensajeAlquimista != null ? lblMensajeAlquimista : lblMensajeOperacion;
            mostrarMensaje(destino, "No se pudo cambiar de vista: " + ex.getMessage());
        }
    }

    private String generarCodigoAlquimista() {
        while (true) {
            String candidato = String.format("ALM-%04d", secuenciaAlquimista++);
            if (!existeCodigoAlquimista(candidato)) {
                return candidato;
            }
        }
    }

    private boolean existeCodigoAlquimista(String codigo) {
        for (Alquimista a : ALQUIMISTAS) {
            if (codigo.equalsIgnoreCase(a.getCodigoAlquimista())) {
                return true;
            }
        }
        return false;
    }

    private String generarCodigoOperacion(String ubicacion) {
        String prefijoRegion = obtenerCodigoRegion(ubicacion);
        while (true) {
            String candidato = String.format("ALQ-%s%03d", prefijoRegion, secuenciaOperacion++);
            if (!existeCodigoOperacion(candidato)) {
                return candidato;
            }
        }
    }

    private boolean existeCodigoOperacion(String codigo) {
        for (OperacionAlquimica op : OPERACIONES) {
            if (codigo.equalsIgnoreCase(op.getCodigoOperacion())) {
                return true;
            }
        }
        return false;
    }

    private String obtenerCodigoRegion(String ubicacion) {
        if (ubicacion == null) {
            return "CN";
        }
        return switch (ubicacion.trim()) {
            case "Central" -> "CN";
            case "Resembool" -> "RB";
            case "Liore" -> "LR";
            case "Briggs" -> "BR";
            default -> "AM";
        };
    }

    private void limpiarFormularioAlquimista() {
        if (txtNombreAlquimista != null) txtNombreAlquimista.clear();
        if (cbRango != null) cbRango.getSelectionModel().clearSelection();
    }

    private void limpiarFormularioOperacion() {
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
        actualizarPanelesPorTipo(null);
    }

    private void mostrarMensaje(Label label, String mensaje) {
        if (label != null) {
            label.setText(mensaje);
        }
    }
}