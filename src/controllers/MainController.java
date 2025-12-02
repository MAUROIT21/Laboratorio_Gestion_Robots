package controllers;

import sommacal.mauro.robots.RobotManager;
import sommacal.mauro.robots.Robot;
import sommacal.mauro.robots.RobotIndustrial;
import sommacal.mauro.robots.RobotDomestico;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import excepciones.*;
import java.io.IOException;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainController {

    @FXML private TableView<Robot> tablaRobots;
    @FXML private TableColumn<Robot, String> colNombre;
    @FXML private TableColumn<Robot, Integer> colEnergia;
    @FXML private TableColumn<Robot, Integer> colSerie;
    @FXML private TableColumn<Robot, String> colTipo;
    @FXML private TableColumn<Robot, String> colExtra;

    @FXML private TextField txtNombre;
    @FXML private TextField txtEnergia;
    @FXML private TextField txtSerie;
    @FXML private ComboBox<String> comboTipo;
    @FXML private TextField txtExtra;
    @FXML private Label lblExtra;

    private RobotManager manager;

    @FXML
    public void initialize() {
        
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEnergia.setCellValueFactory(new PropertyValueFactory<>("nivelEnergia"));
        colSerie.setCellValueFactory(new PropertyValueFactory<>("numeroSerie"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colExtra.setCellValueFactory(cellData -> {
            Robot r = cellData.getValue();
            if (r instanceof RobotDomestico) {
                return new ReadOnlyStringWrapper("Tareas: " + ((RobotDomestico) r).getCantidadTareas());
            } else if (r instanceof RobotIndustrial) {
                return new ReadOnlyStringWrapper("Carga: " + ((RobotIndustrial) r).getCapacidadCarga() + " kg");
            }
            return new ReadOnlyStringWrapper("");
        });

        //comboTipo.getItems().addAll("Doméstico", "Industrial");
        comboTipo.setOnAction(e -> actualizarEtiquetaExtra());

        try {
        manager = new RobotManager(); // ahora sí, dentro de try/catch
        cargarTabla();
    } catch (IOException e) {
        mostrarAlerta("Error de archivo", "No se pudo cargar el archivo JSON: " + e.getMessage());
    }

    }

    private void cargarTabla() {
        tablaRobots.setItems(FXCollections.observableArrayList(manager.getRobots()));
    }

    private void actualizarEtiquetaExtra() {
        String tipo = comboTipo.getValue();
        if ("Doméstico".equals(tipo)) {
            lblExtra.setText("Tareas:");
        } else if ("Industrial".equals(tipo)) {
            lblExtra.setText("Carga (kg):");
        } else {
            lblExtra.setText("Extra:");
        }
    }

    @FXML
    private void agregarRobot() throws IOException{
        try {
            String nombre = txtNombre.getText();
            int energia = Integer.parseInt(txtEnergia.getText());
            int serie = Integer.parseInt(txtSerie.getText());
            String tipo = comboTipo.getValue();

            Robot.validarDatos(nombre, energia, serie);

            Robot nuevo = null;
            if ("Doméstico".equals(tipo)) {
                int tareas = Integer.parseInt(txtExtra.getText());
                nuevo = new RobotDomestico(nombre, energia, serie, tareas);
            } else if ("Industrial".equals(tipo)) {
                double carga = Double.parseDouble(txtExtra.getText());
                nuevo = new RobotIndustrial(nombre, energia, serie, carga);
            }

            if (nuevo != null) {
                manager.agregarRobot(nuevo);
                cargarTabla();
                limpiarCampos();
            }

        } catch (NumeroSerieDuplicadoException | EnergiaInvalidaException | NumeroSerieInvalidoException e) {
            mostrarAlerta("Error de validación", e.getMessage());
        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "Verificá que los campos numéricos estén bien escritos.");
        }
    }

    @FXML
    private void eliminarRobot() throws IOException{
        Robot seleccionado = tablaRobots.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            manager.eliminarRobot(seleccionado.getNumeroSerie());
            cargarTabla();
        } else {
            mostrarAlerta("Selección requerida", "Seleccioná un robot para eliminar.");
        }
    }

//    @FXML
//    private void modificarRobot() {
//        Robot seleccionado = tablaRobots.getSelectionModel().getSelectedItem();
//        if (seleccionado == null) {
//            mostrarAlerta("Selección requerida", "Seleccioná un robot para modificar.");
//            return;
//        }
//
//        try {
//            String nombre = txtNombre.getText();
//            int energia = Integer.parseInt(txtEnergia.getText());
//            int serie = Integer.parseInt(txtSerie.getText());
//            String tipo = comboTipo.getValue();
//
//            Robot.validarDatos(nombre, energia, serie);
//
//            manager.eliminarRobot(seleccionado.getNumeroSerie());
//
//            Robot modificado = null;
//            if ("Doméstico".equals(tipo)) {
//                int tareas = Integer.parseInt(txtExtra.getText());
//                modificado = new RobotDomestico(nombre, energia, serie, tareas);
//            } else if ("Industrial".equals(tipo)) {
//                double carga = Double.parseDouble(txtExtra.getText());
//                modificado = new RobotIndustrial(nombre, energia, serie, carga);
//            }
//
//            if (modificado != null) {
//                manager.agregarRobot(modificado);
//                cargarTabla();
//                limpiarCampos();
//            }
//
//        } catch (NumeroSerieDuplicadoException | EnergiaInvalidaException | NumeroSerieInvalidoException e) {
//            mostrarAlerta("Error de validación", e.getMessage());
//        } catch (NumberFormatException e) {
//            mostrarAlerta("Error de formato", "Verificá que los campos numéricos estén bien escritos.");
//        }
//    }

    @FXML
    private void verEnergiaBaja() {
           try {
           // Crear nueva ventana
           Stage stage = new Stage();
           stage.setTitle("Robots con energía baja");

           // Área de texto para mostrar robots
           TextArea areaRobots = new TextArea();
           areaRobots.setEditable(false);

           StringBuilder sb = new StringBuilder();
           for (Robot r : manager.getRobotsConEnergiaBaja()) {
               sb.append(r.getNombre())
                 .append(" - Energía: ").append(r.getNivelEnergia())
                 .append(" - Serie: ").append(r.getNumeroSerie())
                 .append("\n");
           }
           areaRobots.setText(sb.toString());

           // Botón para guardar en CSV
           Button btnGuardarCsv = new Button("Guardar en CSV");
           btnGuardarCsv.setOnAction(ev -> {
               try {
                   manager.guardarRobotsConEnergiaBajaCSV("robots_baja.csv");
                   mostrarAlerta("Éxito", "Robots con energía baja guardados en robots_baja.csv");
               } catch (IOException e) {
                   mostrarAlerta("Error al guardar", e.getMessage());
               }
           });

           VBox layout = new VBox(10, areaRobots, btnGuardarCsv);
           layout.setPadding(new Insets(10));

           stage.setScene(new Scene(layout, 400, 300));
           stage.show();

       } catch (Exception e) {
           mostrarAlerta("Error", "No se pudo abrir la ventana: " + e.getMessage());
       }

    }

    @FXML
    private void mostrarTodos(){
        cargarTabla();
    }
    
    private void limpiarCampos() {
        txtNombre.clear();
        txtEnergia.clear();
        txtSerie.clear();
        txtExtra.clear();
        comboTipo.getSelectionModel().clearSelection();
        lblExtra.setText("Extra:");
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}