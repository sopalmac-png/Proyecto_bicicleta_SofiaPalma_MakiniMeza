package cl.duoc.ruedalibre.controller;

import cl.duoc.ruedalibre.dao.PersistenciaException;
import cl.duoc.ruedalibre.model.Bicicleta;
import cl.duoc.ruedalibre.model.BicicletaMontana;
import cl.duoc.ruedalibre.model.BicicletaRuta;
import cl.duoc.ruedalibre.model.Cliente;
import cl.duoc.ruedalibre.repository.BicicletaRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<String> cbTalla;
    @FXML private TextField txtPrecioLista;
    @FXML private ComboBox<String> cbEstado;

    @FXML private ComboBox<String> cbSuspension;
    @FXML private ComboBox<Double> cbRodado;

    @FXML private TextField txtVelocidades;
    @FXML private ComboBox<String> cbMaterialCuadro;

    @FXML private ComboBox<Cliente> cbClienteExistente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private TextField txtCorreoCliente;

    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    private BicicletaRepository repository;
    private Bicicleta enEdicion;
    private String mensajeResultado;
    private int idClienteActual;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(BicicletaMontana.TIPO, BicicletaRuta.TIPO));
        cbTipo.setOnAction(e -> actualizarCamposPorTipo());

        cbTalla.setItems(FXCollections.observableArrayList(Bicicleta.TALLAS));
        cbEstado.setItems(FXCollections.observableArrayList(Bicicleta.ESTADOS));
        cbSuspension.setItems(FXCollections.observableArrayList(BicicletaMontana.SUSPENSIONES));
        cbRodado.setItems(FXCollections.observableArrayList(BicicletaMontana.RODADOS));
        cbMaterialCuadro.setItems(FXCollections.observableArrayList(BicicletaRuta.MATERIALES));

        cbEstado.setValue("Reservada");
        cbEstado.setDisable(true);
        actualizarCamposPorTipo();
    }

    public void inicializar(BicicletaRepository repository, Bicicleta enEdicion) {
        this.repository = repository;
        this.enEdicion = enEdicion;
        cbClienteExistente.setItems(repository.getClientes());

        if (enEdicion != null) {
            cbTipo.setValue(enEdicion.getTipo());
            cbTipo.setDisable(true);
            txtCodigo.setText(enEdicion.getCodigo());
            txtCodigo.setDisable(true);
            txtMarca.setText(enEdicion.getMarca());
            txtModelo.setText(enEdicion.getModelo());
            txtAnio.setText(String.valueOf(enEdicion.getAnio()));
            cbTalla.setValue(enEdicion.getTalla());
            txtPrecioLista.setText(String.valueOf(enEdicion.getPrecioLista()));
            cbEstado.setValue(enEdicion.getEstado());
            cbEstado.setDisable(false);

            Cliente c = enEdicion.getCliente();
            idClienteActual = c.getId();
            txtNombreCliente.setText(c.getNombreCompleto());
            txtTelefonoCliente.setText(c.getTelefono());
            txtCorreoCliente.setText(c.getCorreo());

            if (enEdicion instanceof BicicletaMontana) {
                BicicletaMontana bm = (BicicletaMontana) enEdicion;
                cbSuspension.setValue(bm.getTipoSuspension());
                cbRodado.setValue(bm.getRodado());
            } else if (enEdicion instanceof BicicletaRuta) {
                BicicletaRuta br = (BicicletaRuta) enEdicion;
                txtVelocidades.setText(String.valueOf(br.getVelocidades()));
                cbMaterialCuadro.setValue(br.getMaterialCuadro());
            }

            btnGuardar.setText("Guardar cambios");
        }
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    @FXML
    private void onSeleccionarCliente() {
        Cliente seleccionado = cbClienteExistente.getValue();
        if (seleccionado != null) {
            idClienteActual = seleccionado.getId();
            txtNombreCliente.setText(seleccionado.getNombreCompleto());
            txtTelefonoCliente.setText(seleccionado.getTelefono());
            txtCorreoCliente.setText(seleccionado.getCorreo());
        }
    }

    @FXML
    private void onLimpiarCliente() {
        idClienteActual = 0;
        cbClienteExistente.setValue(null);
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();
        txtCorreoCliente.clear();
    }

    @FXML
    private void onGuardar(ActionEvent event) {
        try {
            Bicicleta bicicleta = construirBicicleta();

            if (enEdicion == null) {
                repository.registrar(bicicleta);
                mensajeResultado = bicicleta.getCodigo() + " registrada correctamente.";
            } else {
                repository.actualizar(bicicleta);
                mensajeResultado = bicicleta.getCodigo() + " actualizada correctamente.";
            }
            cerrarVentana(event);
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar(ActionEvent event) {
        cerrarVentana(event);
    }

    private Bicicleta construirBicicleta() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de bicicleta.");
        }

        Cliente cliente = new Cliente(
                idClienteActual,
                txtNombreCliente.getText(),
                txtTelefonoCliente.getText(),
                txtCorreoCliente.getText()
        );

        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = leerEntero(txtAnio.getText(), "El anio debe ser un numero entero.");
        String talla = cbTalla.getValue();
        int precioLista = leerEntero(txtPrecioLista.getText(), "El precio de lista debe ser un numero entero.");
        String estado = cbEstado.getValue();

        if (BicicletaMontana.TIPO.equals(tipo)) {
            if (cbRodado.getValue() == null) {
                throw new IllegalArgumentException("Selecciona el rodado.");
            }
            return new BicicletaMontana(codigo, marca, modelo, anio, talla, precioLista, estado, cliente,
                    cbSuspension.getValue(), cbRodado.getValue());
        }

        int velocidades = leerEntero(txtVelocidades.getText(), "Las velocidades deben ser un numero entero.");
        return new BicicletaRuta(codigo, marca, modelo, anio, talla, precioLista, estado, cliente,
                velocidades, cbMaterialCuadro.getValue());
    }

    private void actualizarCamposPorTipo() {
        boolean esMontana = BicicletaMontana.TIPO.equals(cbTipo.getValue());
        boolean esRuta = BicicletaRuta.TIPO.equals(cbTipo.getValue());

        cbSuspension.setDisable(!esMontana);
        cbRodado.setDisable(!esMontana);
        if (!esMontana) {
            cbSuspension.setValue(null);
            cbRodado.setValue(null);
        }

        txtVelocidades.setDisable(!esRuta);
        cbMaterialCuadro.setDisable(!esRuta);
        if (!esRuta) {
            txtVelocidades.clear();
            cbMaterialCuadro.setValue(null);
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void cerrarVentana(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
