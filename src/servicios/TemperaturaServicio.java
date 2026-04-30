package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import modelos.Temperatura;

public class TemperaturaServicio {

    // Carga datos desde CSV 
    public static List<Temperatura> getDatos(String nombreArchivo) {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("d/M/yyyy");

        try {
            var lineas = Files.lines(Paths.get(nombreArchivo));

            return lineas.skip(1)
                    .map(linea -> linea.split(","))
                    .map(partes -> new Temperatura(
                            partes[0],
                            LocalDate.parse(partes[1].trim(), formatoFecha),
                            Double.parseDouble(partes[2].trim())))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("Error al cargar datos: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public static List<String> getCiudades(List<Temperatura> datos) {
        return datos.stream()
                .map(Temperatura::getCiudad)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // Filtrar por rango de fechas
    public static List<Temperatura> filtrarPorRango(List<Temperatura> datos,
            LocalDate desde, LocalDate hasta) {
        return datos.stream()
                .filter(t -> !t.getFecha().isBefore(desde) && !t.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    // Promedio de temperatura por ciudad 
    public static Map<String, Double> getPromedioPorCiudad(List<Temperatura> datos) {
        return datos.stream()
                .collect(Collectors.groupingBy(
                        Temperatura::getCiudad,
                        Collectors.averagingDouble(Temperatura::getTemperatura)));
    }

    // Ciudad mas calurosa 
    public static Optional<Temperatura> getCiudadMasCalurosa(List<Temperatura> datos,
            LocalDate fecha) {
        return datos.stream()
                .filter(t -> t.getFecha().equals(fecha))
                .max(Comparator.comparingDouble(Temperatura::getTemperatura));
    }

    // Ciudad menos calurosa 
    public static Optional<Temperatura> getCiudadMenosCalurosa(List<Temperatura> datos,
            LocalDate fecha) {
        return datos.stream()
                .filter(t -> t.getFecha().equals(fecha))
                .min(Comparator.comparingDouble(Temperatura::getTemperatura));
    }

    // las temperaturas ordenadas de may a men
    public static List<Temperatura> getPorFecha(List<Temperatura> datos, LocalDate fecha) {
        return datos.stream()
                .filter(t -> t.getFecha().equals(fecha))
                .sorted(Comparator.comparingDouble(Temperatura::getTemperatura).reversed())
                .collect(Collectors.toList());
    }
}
