package cl.duoc.playzone.controller;

import cl.duoc.playzone.model.Cliente;
import cl.duoc.playzone.model.Consola;
import cl.duoc.playzone.model.ConsolaPortatil;
import cl.duoc.playzone.model.ConsolaSobremesa;
import cl.duoc.playzone.model.EstadoConsola;
import cl.duoc.playzone.model.Marca;
import cl.duoc.playzone.model.TipoPantalla;
import cl.duoc.playzone.repository.ConsolaRepository;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class ConsolaController implements Initializable {

    private static final String FILTRO_TODOS = "Todos";

    @FXML
    private Label labelRegistro;
    @FXML
    private TextField textFieldRut;
    @FXML
    private TextField textFieldNombre;
    @FXML
    private TextField textFieldTelefono;
    @FXML
    private TextField textFieldCodigo;
    @FXML
    private ComboBox<Marca> comboBoxMarca;
    @FXML
    private TextField textFieldModelo;
    @FXML
    private TextField textFieldAnio;
    @FXML
    private TextField textFieldPrecioBase;
    @FXML
    private ComboBox<String> comboBoxTipoConsola;
    @FXML
    private TextField textFieldAlmacenamiento;
    @FXML
    private TextField textFieldControles;
    @FXML
    private TextField textFieldPantalla;
    @FXML
    private ComboBox<TipoPantalla> comboBoxTipoPantalla;
    @FXML
    private ComboBox<EstadoConsola> comboBoxEstado;
    @FXML
    private CheckBox checkBoxCertificado;
    @FXML
    private Button buttonGuardar;
    @FXML
    private Button buttonModificar;
    @FXML
    private Button buttonEliminar;
    @FXML
    private Button buttonLimpiar;
    @FXML
    private Label lblMensaje;

    @FXML
    private TextField textFieldBuscar;
    @FXML
    private Button buttonBuscar;
    @FXML
    private Button buttonListarTodo;
    @FXML
    private ComboBox<String> comboBoxFiltroTipo;

    @FXML
    private TableView<Consola> tableViewConsolas;
    @FXML
    private TableColumn<Consola, String> tableColumnCodigo;
    @FXML
    private TableColumn<Consola, String> tableColumnTipo;
    @FXML
    private TableColumn<Consola, Marca> tableColumnMarca;
    @FXML
    private TableColumn<Consola, String> tableColumnModelo;
    @FXML
    private TableColumn<Consola, String> tableColumnEstado;
    @FXML
    private TableColumn<Consola, String> tableColumnCalidad;
    @FXML
    private TableColumn<Consola, Integer> tableColumnGarantia;
    @FXML
    private TableColumn<Consola, Double> colPrecioFinal;
    @FXML
    private TableColumn<Consola, String> colCliente;

    // Consola cargada en el formulario; null cuando se está registrando una nueva
    private Consola consolaEnEdicion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        comboBoxMarca.getItems().setAll(Marca.values());
        comboBoxTipoPantalla.getItems().setAll(TipoPantalla.values());
        comboBoxEstado.getItems().setAll(EstadoConsola.values());
        comboBoxEstado.setValue(EstadoConsola.DISPONIBLE);
        comboBoxTipoConsola.getItems().setAll("SOBREMESA", "PORTATIL");

        comboBoxFiltroTipo.getItems().setAll(FILTRO_TODOS, "Sobremesa", "Portátil");
        comboBoxFiltroTipo.setValue(FILTRO_TODOS);
        comboBoxFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> cargarTabla());

        configurarCamposPorTipo(null);
        setModoEdicionCodigo(false);

        comboBoxTipoConsola.setOnAction(event -> {
            String tipo = comboBoxTipoConsola.getValue();
            configurarCamposPorTipo(tipo);
            textFieldAlmacenamiento.clear();
            textFieldControles.clear();
            textFieldPantalla.clear();
            comboBoxTipoPantalla.setValue(null);
        });

        tableViewConsolas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, seleccionada) -> {
            if (seleccionada != null) {
                cargarConsolaEnFormulario(seleccionada);
            }
        });

        tableColumnCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        tableColumnTipo.setCellValueFactory(new PropertyValueFactory<>("tipoTexto"));
        tableColumnMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        tableColumnModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        tableColumnEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        tableColumnCalidad.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().verificarCalidad() ? "Verificada" : "Pendiente"));
        tableColumnGarantia.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().calcularMesesGarantia()));
        colPrecioFinal.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().calcularPrecioFinal()));
        colPrecioFinal.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Double precio, boolean vacia) {
                super.updateItem(precio, vacia);
                setText(vacia || precio == null ? null : formatearPrecio(precio));
            }
        });
        colCliente.setCellValueFactory(cellData -> new SimpleStringProperty(textoCliente(cellData.getValue().getCliente())));

        cargarTabla();
    }

    private void setModoEdicionCodigo(boolean bloqueado) {
        textFieldCodigo.setDisable(bloqueado);
    }

    private void configurarCamposPorTipo(String tipo) {
        boolean esSobremesa = "SOBREMESA".equals(tipo);
        boolean esPortatil = "PORTATIL".equals(tipo);

        textFieldAlmacenamiento.setDisable(!esSobremesa);
        textFieldControles.setDisable(!esSobremesa);
        textFieldPantalla.setDisable(!esPortatil);
        comboBoxTipoPantalla.setDisable(!esPortatil);
    }

    private String formatearPrecio(double precio) {
        return String.format("$%,d", Math.round(precio)).replace(',', '.');
    }

    private String textoCliente(Cliente cliente) {
        if (cliente == null) {
            return "";
        }
        if (cliente.getNombreCompleto() == null) {
            return cliente.getRut();
        }
        return cliente.getNombreCompleto() + " (" + cliente.getRut() + ")";
    }

    private String textoSeguro(String texto) {
        return (texto != null) ? texto : "";
    }

    private void cargarConsolaEnFormulario(Consola c) {
        consolaEnEdicion = c;
        setModoEdicionCodigo(true);
        comboBoxEstado.setValue(c.getEstado());
        checkBoxCertificado.setSelected(c.isCertificadoRevision());
        textFieldCodigo.setText(c.getCodigo());
        comboBoxMarca.setValue(c.getMarca());
        textFieldModelo.setText(c.getModelo());
        textFieldAnio.setText(String.valueOf(c.getAnioLanzamiento()));
        textFieldPrecioBase.setText(String.valueOf(c.getPrecioBase()));

        Cliente cliente = c.getCliente();
        textFieldRut.setText(cliente != null ? textoSeguro(cliente.getRut()) : "");
        textFieldNombre.setText(cliente != null ? textoSeguro(cliente.getNombreCompleto()) : "");
        textFieldTelefono.setText(cliente != null ? textoSeguro(cliente.getTelefono()) : "");

        if (c instanceof ConsolaSobremesa cs) {
            comboBoxTipoConsola.setValue("SOBREMESA");
            configurarCamposPorTipo("SOBREMESA");
            textFieldAlmacenamiento.setText(String.valueOf(cs.getAlmacenamientoGb()));
            textFieldControles.setText(String.valueOf(cs.getControlesIncluidos()));
            textFieldPantalla.clear();
            comboBoxTipoPantalla.setValue(null);
        } else if (c instanceof ConsolaPortatil cp) {
            comboBoxTipoConsola.setValue("PORTATIL");
            configurarCamposPorTipo("PORTATIL");
            textFieldPantalla.setText(String.valueOf(cp.getTamanoPantalla()));
            comboBoxTipoPantalla.setValue(cp.getTipoPantalla());
            textFieldAlmacenamiento.clear();
            textFieldControles.clear();
        }
    }

    public boolean cargarTabla() {
        try {
            String filtro = comboBoxFiltroTipo.getValue();
            List<Consola> todas = new ConsolaRepository().obtenerConsolas();
            String busqueda = textFieldBuscar.getText().trim().toUpperCase();
            List<Consola> visibles = todas.stream()
                    .filter(c -> filtro == null || FILTRO_TODOS.equals(filtro) || c.getTipoTexto().equals(filtro))
                    .filter(c -> c.getCodigo().toUpperCase().contains(busqueda))
                    .toList();

            ObservableList<Consola> data = FXCollections.observableArrayList(visibles);
            tableViewConsolas.setItems(data);
            lblMensaje.setText("Consolas en la lista: " + data.size());
            return true;
        } catch (Exception ex) {
            mostrarMensaje(ex.getMessage());
            return false;
        }
    }

    public void limpiarFormulario() {
        consolaEnEdicion = null;
        textFieldRut.clear();
        textFieldNombre.clear();
        textFieldTelefono.clear();
        textFieldCodigo.clear();

        comboBoxMarca.getSelectionModel().clearSelection();
        textFieldModelo.clear();
        textFieldAnio.clear();
        textFieldPrecioBase.clear();

        comboBoxTipoConsola.getSelectionModel().clearSelection();

        textFieldAlmacenamiento.clear();
        textFieldControles.clear();

        textFieldPantalla.clear();
        comboBoxTipoPantalla.getSelectionModel().clearSelection();

        comboBoxEstado.setValue(EstadoConsola.DISPONIBLE);
        checkBoxCertificado.setSelected(false);

        configurarCamposPorTipo(null);
        setModoEdicionCodigo(false);

        textFieldBuscar.clear();
        comboBoxFiltroTipo.setValue(FILTRO_TODOS);

        tableViewConsolas.getSelectionModel().clearSelection();

        lblMensaje.setText("");

        textFieldRut.requestFocus();
    }

    public void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setContentText(mensaje);
        alerta.show();
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void validar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero");
        }
    }

    private double leerDecimal(TextField campo, String nombre) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(nombre + " debe ser un número");
        }
    }

    private Consola leerFormulario() {
        validar(!textFieldRut.getText().isBlank() && !textFieldNombre.getText().isBlank()
                        && !textFieldTelefono.getText().isBlank() && !textFieldCodigo.getText().isBlank()
                        && comboBoxMarca.getValue() != null && !textFieldModelo.getText().isBlank()
                        && !textFieldAnio.getText().isBlank() && !textFieldPrecioBase.getText().isBlank()
                        && comboBoxTipoConsola.getValue() != null && comboBoxEstado.getValue() != null,
                "Complete todos los campos obligatorios");

        String rut = textFieldRut.getText().trim().toUpperCase();
        String telefono = textFieldTelefono.getText().trim();
        validar(rut.matches("[0-9]{7,8}-[0-9K]"), "El RUT debe tener el formato 12345678-9");
        validar(telefono.matches("[0-9]{9}"), "El teléfono debe tener 9 dígitos");

        String codigo;
        LocalDate fechaIngreso;
        if (consolaEnEdicion != null) {
            codigo = consolaEnEdicion.getCodigo();
            fechaIngreso = consolaEnEdicion.getFechaIngreso();
        } else {
            codigo = textFieldCodigo.getText().trim().toUpperCase();
            validar(codigo.matches("[A-Z]{3}-[0-9]{3}"), "El código debe tener el formato ABC-123");
            fechaIngreso = LocalDate.now();
        }

        Marca marca = comboBoxMarca.getValue();
        String modelo = textFieldModelo.getText().trim();
        int anioLanzamiento = leerEntero(textFieldAnio, "El año");
        validar(anioLanzamiento >= 2000 && anioLanzamiento <= 2026, "El año debe estar entre 2000 y 2026");
        int precioBase = leerEntero(textFieldPrecioBase, "El precio base");
        validar(precioBase > 0, "El precio base debe ser mayor a cero");

        Cliente cliente = new Cliente(rut, textFieldNombre.getText().trim(), telefono);
        Consola consola;
        if ("SOBREMESA".equals(comboBoxTipoConsola.getValue())) {
            validar(!textFieldAlmacenamiento.getText().isBlank() && !textFieldControles.getText().isBlank(),
                    "Ingrese almacenamiento y controles");
            int almacenamientoGb = leerEntero(textFieldAlmacenamiento, "El almacenamiento");
            validar(almacenamientoGb >= 64 && almacenamientoGb <= 4000, "El almacenamiento debe estar entre 64 y 4000 GB");
            int controlesIncluidos = leerEntero(textFieldControles, "La cantidad de controles");
            validar(controlesIncluidos >= 1 && controlesIncluidos <= 4, "Los controles deben estar entre 1 y 4");
            consola = new ConsolaSobremesa(codigo, marca, modelo, anioLanzamiento, precioBase, fechaIngreso, cliente, almacenamientoGb, controlesIncluidos);
        } else {
            validar(!textFieldPantalla.getText().isBlank() && comboBoxTipoPantalla.getValue() != null,
                    "Ingrese tamaño y tipo de pantalla");
            double tamanoPantalla = leerDecimal(textFieldPantalla, "El tamaño de pantalla");
            validar(tamanoPantalla >= 3.0 && tamanoPantalla <= 10.0, "El tamaño de pantalla debe estar entre 3.0 y 10.0");
            consola = new ConsolaPortatil(codigo, marca, modelo, anioLanzamiento, precioBase, fechaIngreso, cliente, tamanoPantalla, comboBoxTipoPantalla.getValue());
        }
        consola.setEstado(comboBoxEstado.getValue());
        consola.setCertificadoRevision(checkBoxCertificado.isSelected());
        validar(consola.getEstado() != EstadoConsola.ENTREGADA || consola.verificarCalidad(),
                "No se puede entregar: falta el certificado de revisión técnica");
        return consola;
    }

    @FXML
    protected void registrarConsola() {
        if (consolaEnEdicion != null) {
            lblMensaje.setText("Está editando una consola: use Modificar, o Limpiar para registrar una nueva");
            return;
        }
        try {
            if (new ConsolaRepository().agregarConsola(leerFormulario())) {
                mostrarMensaje("CONSOLA REGISTRADA");
                limpiarFormulario();
                cargarTabla();
            } else {
                mostrarMensaje("CONSOLA NO REGISTRADA");
            }
        } catch (Exception ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    @FXML
    protected void modificarConsola() {
        if (consolaEnEdicion == null) {
            lblMensaje.setText("Seleccione o busque una consola para modificar");
            return;
        }
        try {
            if (new ConsolaRepository().modificarConsola(leerFormulario())) {
                mostrarMensaje("CONSOLA MODIFICADA");
                limpiarFormulario();
                cargarTabla();
            } else {
                mostrarMensaje("CONSOLA NO MODIFICADA");
            }
        } catch (Exception ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    @FXML
    protected void eliminarConsola() {
        if (consolaEnEdicion == null) {
            lblMensaje.setText("Seleccione o busque una consola para eliminar");
            return;
        }
        String codigo = consolaEnEdicion.getCodigo();
        if (!confirmar("¿Eliminar la consola " + codigo + " (" + consolaEnEdicion.getModelo() + ")?")) {
            return;
        }
        try {
            if (new ConsolaRepository().eliminarConsola(codigo)) {
                mostrarMensaje("CONSOLA ELIMINADA");
                limpiarFormulario();
                cargarTabla();
            } else {
                mostrarMensaje("CONSOLA NO ELIMINADA");
            }
        } catch (Exception ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    @FXML
    protected void buscarConsola() {
        if (!cargarTabla()) {
            return;
        }
        int cantidad = tableViewConsolas.getItems().size();
        if (cantidad == 0) {
            lblMensaje.setText("No hay consolas que cumplan la búsqueda y el filtro");
        } else if (cantidad == 1) {
            // Con un único resultado se carga directamente en el formulario
            tableViewConsolas.getSelectionModel().select(0);
        }
    }

    @FXML
    protected void listarTodoConsolas() {
        textFieldBuscar.clear();
        comboBoxFiltroTipo.setValue(FILTRO_TODOS);
        cargarTabla();
    }

    @FXML
    protected void limpiar() {
        limpiarFormulario();
        cargarTabla();
    }
}
