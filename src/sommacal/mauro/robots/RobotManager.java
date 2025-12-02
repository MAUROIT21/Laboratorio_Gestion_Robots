
package sommacal.mauro.robots;

import com.google.gson.*;
import excepciones.*;

import java.io.*;
import java.util.*;


public class RobotManager {
    private List<Robot> robots = new ArrayList<>();
    private final String archivoJson = "robots.json";

    public RobotManager() throws IOException {
        cargarDesdeJson();
    }

    public void agregarRobot(Robot robot) throws NumeroSerieDuplicadoException, EnergiaInvalidaException, NumeroSerieInvalidoException, IOException {
        for (Robot r : robots) {
            if (r.getNumeroSerie() == robot.getNumeroSerie()) {
                throw new NumeroSerieDuplicadoException();
            }
        }
        robots.add(robot);
        guardarEnJson();
    }

    public void eliminarRobot(int numeroSerie) throws IOException{
        robots.removeIf(r -> r.getNumeroSerie() == numeroSerie);
        guardarEnJson();
    }

    public List<Robot> getRobots() {
        return robots;
    }

    public List<Robot> getRobotsConEnergiaBaja() {
        List<Robot> filtrados = new ArrayList<>();
        for (Robot r : robots) {
            if (r.getNivelEnergia() < 20) {
                filtrados.add(r);
            }
        }
        return filtrados;
    }

    public void guardarRobotsConEnergiaBajaCSV(String archivoCsv) throws IOException {
    List<Robot> filtrados = getRobotsConEnergiaBaja();

    try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoCsv))) {
        // Cabecera del CSV
        bw.write("Nombre,NivelEnergia,NumeroSerie,Tipo,Extra");
        bw.newLine();

        for (Robot r : filtrados) {
            String tipo = (r instanceof RobotDomestico) ? "Doméstico" : "Industrial";
            String extra = "";
            if (r instanceof RobotDomestico) {
                extra = String.valueOf(((RobotDomestico) r).getCantidadTareas());
            } else if (r instanceof RobotIndustrial) {
                extra = String.valueOf(((RobotIndustrial) r).getCapacidadCarga());
            }

            // Escribir la línea en CSV
            bw.write(r.getNombre() + "," +
                     r.getNivelEnergia() + "," +
                     r.getNumeroSerie() + "," +
                     tipo + "," +
                     extra);
            bw.newLine();
        }
    }
}
    
    private void guardarEnJson() throws IOException{
        JsonArray array = new JsonArray();

        for (Robot r : robots) {
            JsonObject obj = new JsonObject();
            obj.addProperty("nombre", r.getNombre());
            obj.addProperty("nivelEnergia", r.getNivelEnergia());
            obj.addProperty("numeroSerie", r.getNumeroSerie());

            if (r instanceof RobotDomestico) {
                obj.addProperty("cantidadTareas", ((RobotDomestico) r).getCantidadTareas());
            } else if (r instanceof RobotIndustrial) {
                obj.addProperty("capacidadCarga", ((RobotIndustrial) r).getCapacidadCarga());
            }

            array.add(obj);
        }

        try (Writer writer = new FileWriter(archivoJson)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(array, writer);
        }         
    }

    private void cargarDesdeJson() throws IOException {
    try (Reader reader = new FileReader(archivoJson)) {
        JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();

        robots = new ArrayList<>();
        for (JsonElement elem : array) {
            JsonObject obj = elem.getAsJsonObject();

            String nombre = obj.get("nombre").getAsString();
            int energia = obj.get("nivelEnergia").getAsInt();
            int serie = obj.get("numeroSerie").getAsInt();

            try {
                if (obj.has("cantidadTareas")) {
                    int tareas = obj.get("cantidadTareas").getAsInt();
                    robots.add(new RobotDomestico(nombre, energia, serie, tareas));
                } else if (obj.has("capacidadCarga")) {
                    double carga = obj.get("capacidadCarga").getAsDouble();
                    robots.add(new RobotIndustrial(nombre, energia, serie, carga));
                } else {
                    throw new IOException("Objeto desconocido en JSON, no se pudo determinar el tipo.");
                }
            } catch (EnergiaInvalidaException | NumeroSerieInvalidoException e) {
                // Convertimos la excepción en IOException para que el MainController la capture
                throw new IOException("Error al crear robot desde JSON: " + e.getMessage(), e);
            }
        }
    } catch (FileNotFoundException e) {
        // Si no existe el archivo, inicializamos lista vacía
        robots = new ArrayList<>();
    }
}
    
    
}