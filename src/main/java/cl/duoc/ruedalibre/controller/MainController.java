package cl.duoc.ruedalibre.controller;

import cl.duoc.ruedalibre.dao.PersistenciaException;
import cl.duoc.ruedalibre.model.Bicicleta;
import cl.duoc.ruedalibre.model.BicicletaMontana;
import cl.duoc.ruedalibre.model.BicicletaRuta;
import cl.duoc.ruedalibre.model.Garantizable;
import cl.duoc.ruedalibre.repository.BicicletaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    private BicicletaRepository repository;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<Bicicleta> tabla;
    @FXML private TableColumn<Bicicleta, String> colCodigo;
    @FXML private TableColumn<Bicicleta, String> colTipo;
    @FXML private TableColumn<Bicicleta, String> colDetalle;
    @FXML private TableColumn<Bicicleta, String> colCliente;
    @FXML private TableColumn<Bicicleta, String> colEstado;
    @FXML private TableColumn<Bicicleta, String> colGarantia;
    @FXML private TableColumn<Bicicleta, String> colPrecio;

    @FXML private Label lblMensaje;

    private FilteredList<Bicicleta> listaFiltrada;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo() + " (" + c.getValue().getTalla() + ")"
        ));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colGarantia.setCellValueFactory(c -> {
            if (c.getValue() instanceof Garantizable) {
                Garantizable g = (Garantizable) c.getValue();
                return new SimpleStringProperty(g.calcularMesesGarantia() + " meses");
            }
            return new SimpleStringProperty("No aplica");
        });
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty("$" + Math.round(c.getValue().calcularPrecioFinal())));

        tabla.setPlaceholder(new Label("No hay bicicletas registradas."));

        cbFiltroTipo.getItems().addAll("Todos", BicicletaMontana.TIPO, BicicletaRuta.TIPO);
        cbFiltroTipo.setValue("Todos");
    }

    public void inicializar(BicicletaRepository repository) {
        this.repository = repository;

        listaFiltrada = new FilteredList<>(repository.getBicicletas(), p -> true);
        tabla.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, ant, act) -> aplicarFiltros());
        cbFiltroTipo.setOnAction(e -> aplicarFiltros());

        cargarDatos();
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Bicicleta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Error: Selecciona una bicicleta de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        Bicicleta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Error: Selecciona una bicicleta de la tabla para eliminar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminacion");
        alerta.setHeaderText("¿Eliminar bicicleta " + seleccionada.getCodigo() + "?");
        alerta.setContentText("Se eliminara el registro de la base de datos.");

        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada);
                lblMensaje.setText(seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (PersistenciaException e) {
                lblMensaje.setText("Error: " + e.getMessage());
            }
        }
    }

    private void abrirFormulario(Bicicleta enEdicion) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/ruedalibre/view/formulario-view.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializar(repository, enEdicion);

            Stage stage = new Stage();
            stage.setTitle(enEdicion == null ? "Registrar bicicleta" : "Editar bicicleta");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            String resultado = controller.getMensajeResultado();
            if (resultado != null) {
                lblMensaje.setText(resultado);
            }
        } catch (IOException e) {
            lblMensaje.setText("Error al abrir el formulario: " + e.getMessage());
        }
    }

    private void cargarDatos() {
        try {
            repository.recargar();
            lblMensaje.setText("Registros cargados: " + repository.getBicicletas().size());
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();

        listaFiltrada.setPredicate(b -> {
            boolean okTipo = "Todos".equals(tipo) || b.getTipo().equalsIgnoreCase(tipo);
            boolean okTexto = texto.isEmpty()
                    || b.getCodigo().toLowerCase().contains(texto)
                    || b.getCliente().getNombreCompleto().toLowerCase().contains(texto);
            return okTipo && okTexto;
        });
    }
}
