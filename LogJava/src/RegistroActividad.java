import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Registro de actividad del ERP DecaSport.
 * La aplicación de escritorio lo llama con:
 *   java -jar RegistroActividad.jar escribir <fichero> <modulo> <id> <operacion> <resultado>
 *   java -jar RegistroActividad.jar leer     <fichero> <cuantas>
 * Cada línea del fichero: fecha y hora;módulo;id;operación;resultado
 */
public class RegistroActividad {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        // Salida siempre en UTF-8, para que la aplicación lea bien las tildes
        PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);

        if (args.length < 2) {
            salida.println("ERROR uso: escribir <fichero> <modulo> <id> <operacion> <resultado> | leer <fichero> <cuantas>");
            System.exit(1);
        }

        Path fichero = Path.of(args[1]);
        try {
            if (args[0].equals("escribir") && args.length == 6) {
                escribir(fichero, args[2], args[3], args[4], args[5]);
                salida.println("OK");
            } else if (args[0].equals("leer") && args.length == 3) {
                for (String linea : leer(fichero, Integer.parseInt(args[2]))) {
                    salida.println(linea);
                }
            } else {
                salida.println("ERROR argumentos incorrectos");
                System.exit(1);
            }
        } catch (NumberFormatException e) {
            salida.println("ERROR <cuantas> tiene que ser un número");
            System.exit(1);
        } catch (IOException e) {
            salida.println("ERROR no se puede usar el fichero: " + e.getMessage());
            System.exit(2);
        }
    }

    // Añade una línea al final del fichero (lo crea si no existe)
    private static void escribir(Path fichero, String modulo, String id, String operacion, String resultado)
            throws IOException {
        String linea = LocalDateTime.now().format(FORMATO) + ";" + limpiar(modulo) + ";" + limpiar(id) + ";"
                + limpiar(operacion) + ";" + limpiar(resultado) + System.lineSeparator();
        Files.writeString(fichero, linea, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    // Devuelve las últimas 'cuantas' líneas, de la más nueva a la más antigua
    private static List<String> leer(Path fichero, int cuantas) throws IOException {
        List<String> resultado = new ArrayList<>();
        if (!Files.exists(fichero)) {
            return resultado;            // todavía no hay actividad
        }
        List<String> todas = Files.readAllLines(fichero, StandardCharsets.UTF_8);
        for (int i = todas.size() - 1; i >= 0 && resultado.size() < cuantas; i--) {
            if (!todas.get(i).isBlank()) {
                resultado.add(todas.get(i));
            }
        }
        return resultado;
    }

    // El ; separa los campos y cada entrada ocupa una línea: se quitan de los datos
    private static String limpiar(String texto) {
        return texto.replace(";", ",").replace("\r", " ").replace("\n", " ").trim();
    }
}
