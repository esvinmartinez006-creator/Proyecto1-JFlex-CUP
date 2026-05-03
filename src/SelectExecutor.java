import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

public class SelectExecutor {

    public static void main(String[] args) {
        String query = "";

        if (args.length > 0) {
            query = args[0].trim();
        }

        try {
            ejecutarSelect(query);
        } catch (Exception e) {
            System.out.println("<p class='error-msg'>Error ejecutando SELECT: " + e.getMessage() + "</p>");
        }
    }

    private static void ejecutarSelect(String query) throws Exception {
        String consulta = query.trim();

        if (!consulta.endsWith(";")) {
            consulta += ";";
        }

        String lower = consulta.toLowerCase();

        if (!lower.startsWith("select ")) {
            System.out.println("<p class='error-msg'>Solo se permite SELECT.</p>");
            return;
        }

        if (!lower.contains(" from clientes")) {
            System.out.println("<p class='error-msg'>Solo se permite consultar la tabla clientes.</p>");
            return;
        }

        String sinPuntoComa = consulta.substring(0, consulta.length() - 1);

        String parteSelect = sinPuntoComa.substring(6, lower.indexOf(" from ")).trim();

        String condicionColumna = null;
        String condicionValor = null;

        if (lower.contains(" where ")) {
            int whereIndex = lower.indexOf(" where ");
            String condicion = sinPuntoComa.substring(whereIndex + 7).trim();

            String[] partesCondicion = condicion.split("=");

            if (partesCondicion.length == 2) {
                condicionColumna = partesCondicion[0].trim();
                condicionValor = partesCondicion[1].trim().replace("'", "");
            }
        }

        String archivo = "../uploads/clientes.txt";

        BufferedReader br = new BufferedReader(new FileReader(archivo));

        String encabezado = br.readLine();

        if (encabezado == null) {
            System.out.println("<p class='error-msg'>El archivo clientes.txt esta vacio.</p>");
            br.close();
            return;
        }

        String[] columnas = encabezado.split(",");

        List<String> columnasMostrar = new ArrayList<>();

        if (parteSelect.equals("*")) {
            columnasMostrar.addAll(Arrays.asList(columnas));
        } else {
            String[] seleccionadas = parteSelect.split(",");
            for (String col : seleccionadas) {
                columnasMostrar.add(col.trim());
            }
        }

        System.out.println("<table class='tabla-select'>");
        System.out.println("<tr>");

        for (String col : columnasMostrar) {
            System.out.println("<th>" + col + "</th>");
        }

        System.out.println("</tr>");

        String linea;

        while ((linea = br.readLine()) != null) {
            String[] datos = linea.split(",");

            Map<String, String> fila = new HashMap<>();

            for (int i = 0; i < columnas.length; i++) {
                if (i < datos.length) {
                    fila.put(columnas[i].trim(), datos[i].trim());
                }
            }

            if (condicionColumna != null) {
                String valorFila = fila.get(condicionColumna);

                if (valorFila == null || !valorFila.equalsIgnoreCase(condicionValor)) {
                    continue;
                }
            }

            System.out.println("<tr>");

            for (String col : columnasMostrar) {
                System.out.println("<td>" + fila.getOrDefault(col, "") + "</td>");
            }

            System.out.println("</tr>");
        }

        System.out.println("</table>");

        br.close();
    }
}