import java.io.*;
import java.util.*;
import java.util.regex.*;

public class SqlFileExecutor {

    static class Table {
        List<String> columns = new ArrayList<>();
        List<Map<String, String>> rows = new ArrayList<>();
    }

    static Map<String, Table> database = new LinkedHashMap<>();
    static final String DATA_FOLDER = "../uploads/";

    public static void main(String[] args) {
        String file = "../uploads/entrada.sql";

        if (args.length > 0) {
            file = args[0];
        }

        try {
            loadTablesFromFiles();

            String content = readFile(file);
            List<String> statements = splitStatements(content);

            System.out.println("<div class='fase3-box'>");

            for (String stmt : statements) {
                String sql = stmt.trim();

                if (sql.isEmpty()) continue;

                String lower = sql.toLowerCase();

                if (lower.startsWith("create table")) {
                    createTable(sql);
                } else if (lower.startsWith("insert into")) {
                    insertInto(sql);
                } else if (lower.startsWith("update")) {
                    updateTable(sql);
                } else if (lower.startsWith("select")) {
                    executeSelect(sql);
                }
            }

            System.out.println("</div>");

        } catch (Exception e) {
            System.out.println("<p class='error-msg'>Error en Fase 3: " + e.getMessage() + "</p>");
        }
    }

    static void loadTablesFromFiles() {
        File folder = new File(DATA_FOLDER);

        if (!folder.exists()) {
            folder.mkdirs();
            return;
        }

        File[] files = folder.listFiles();

        if (files == null) return;

        for (File file : files) {
            if (!file.getName().endsWith(".txt")) continue;
            if (file.getName().equalsIgnoreCase("entrada.sql")) continue;

            String tableName = file.getName().replace(".txt", "").toLowerCase();

            try {
                BufferedReader br = new BufferedReader(new FileReader(file));

                String header = br.readLine();
                if (header == null || header.trim().isEmpty()) {
                    br.close();
                    continue;
                }

                Table table = new Table();

                String[] cols = header.split(",");
                for (String col : cols) {
                    table.columns.add(col.trim().toLowerCase());
                }

                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;

                    String[] values = line.split(",", -1);
                    Map<String, String> row = new LinkedHashMap<>();

                    for (int i = 0; i < table.columns.size(); i++) {
                        String value = "";
                        if (i < values.length) {
                            value = values[i].trim();
                        }
                        row.put(table.columns.get(i), value);
                    }

                    table.rows.add(row);
                }

                database.put(tableName, table);
                br.close();

            } catch (Exception e) {
                System.out.println("<p class='error-msg'>Error cargando tabla " + tableName + "</p>");
            }
        }
    }

    static String readFile(String file) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(file));
        StringBuilder sb = new StringBuilder();
        String line;

        while ((line = br.readLine()) != null) {
            sb.append(line).append("\n");
        }

        br.close();
        return sb.toString();
    }

    static List<String> splitStatements(String content) {
        List<String> list = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (char c : content.toCharArray()) {
            current.append(c);
            if (c == ';') {
                list.add(current.toString());
                current = new StringBuilder();
            }
        }

        if (current.toString().trim().length() > 0) {
            list.add(current.toString());
        }

        return list;
    }

    static void createTable(String sql) {
        Pattern p = Pattern.compile("create\\s+table\\s+(\\w+)\\s*\\((.*)\\)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher m = p.matcher(removeSemicolon(sql));

        if (!m.find()) return;

        String tableName = m.group(1).trim().toLowerCase();
        String columnsText = m.group(2).trim();

        Table table = new Table();

        String[] defs = splitByComma(columnsText);

        for (String def : defs) {
            String[] parts = def.trim().split("\\s+");
            if (parts.length > 0) {
                table.columns.add(parts[0].trim().toLowerCase());
            }
        }

        database.put(tableName, table);
        saveTableToFile(tableName, table);

        System.out.println("<p class='info-msg'>Tabla creada permanentemente: " + tableName + "</p>");
    }

    static void insertInto(String sql) {
        Pattern p = Pattern.compile(
            "insert\\s+into\\s+(\\w+)\\s*\\((.*?)\\)\\s*values\\s*\\((.*?)\\)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );

        Matcher m = p.matcher(removeSemicolon(sql));

        if (!m.find()) return;

        String tableName = m.group(1).trim().toLowerCase();
        String[] cols = splitByComma(m.group(2));
        String[] vals = splitByComma(m.group(3));

        Table table = database.get(tableName);
        if (table == null) {
            System.out.println("<p class='error-msg'>Tabla no encontrada para insertar: " + tableName + "</p>");
            return;
        }

        Map<String, String> row = new LinkedHashMap<>();

        for (String col : table.columns) {
            row.put(col, "");
        }

        for (int i = 0; i < cols.length && i < vals.length; i++) {
            String col = clean(cols[i]).toLowerCase();
            String val = clean(vals[i]);
            row.put(col, val);
        }

        table.rows.add(row);
        saveTableToFile(tableName, table);

        System.out.println("<p class='info-msg'>Fila insertada en tabla: " + tableName + "</p>");
    }

    static void updateTable(String sql) {
        Pattern p = Pattern.compile(
            "update\\s+(\\w+)\\s+set\\s+(\\w+)\\s*=\\s*([^\\s]+|'[^']*')\\s+where\\s+(\\w+)\\s*=\\s*([^\\s]+|'[^']*')",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );

        Matcher m = p.matcher(removeSemicolon(sql));

        if (!m.find()) return;

        String tableName = m.group(1).toLowerCase();
        String setCol = m.group(2).toLowerCase();
        String setVal = clean(m.group(3));
        String whereCol = m.group(4).toLowerCase();
        String whereVal = clean(m.group(5));

        Table table = database.get(tableName);
        if (table == null) return;

        for (Map<String, String> row : table.rows) {
            if (row.getOrDefault(whereCol, "").equalsIgnoreCase(whereVal)) {
                row.put(setCol, setVal);
            }
        }

        saveTableToFile(tableName, table);

        System.out.println("<p class='info-msg'>Tabla actualizada permanentemente: " + tableName + "</p>");
    }

    static void saveTableToFile(String tableName, Table table) {
        try {
            FileWriter fw = new FileWriter(DATA_FOLDER + tableName + ".txt");

            fw.write(String.join(",", table.columns) + "\n");

            for (Map<String, String> row : table.rows) {
                List<String> values = new ArrayList<>();

                for (String col : table.columns) {
                    values.add(row.getOrDefault(col, ""));
                }

                fw.write(String.join(",", values) + "\n");
            }

            fw.close();

        } catch (Exception e) {
            System.out.println("<p class='error-msg'>Error guardando tabla " + tableName + "</p>");
        }
    }

    static void executeSelect(String sql) {
        String cleanSql = removeSemicolon(sql).trim();
        String lower = cleanSql.toLowerCase();

        System.out.println("<h3>Consulta ejecutada:</h3>");
        System.out.println("<pre>" + escapeHtml(sql.trim()) + "</pre>");

        if (lower.contains(" join ")) {
            executeJoinSelect(cleanSql);
            return;
        }

        Pattern countPattern = Pattern.compile("select\\s+conteo\\s*\\(\\s*\\*\\s*\\)\\s+from\\s+(\\w+)", Pattern.CASE_INSENSITIVE);
        Matcher cm = countPattern.matcher(cleanSql);

        if (cm.find()) {
            String tableName = cm.group(1).toLowerCase();
            Table table = database.get(tableName);

            System.out.println("<table class='tabla-select'>");
            System.out.println("<tr><th>conteo</th></tr>");
            System.out.println("<tr><td>" + (table == null ? 0 : table.rows.size()) + "</td></tr>");
            System.out.println("</table>");
            return;
        }

        Pattern p = Pattern.compile("select\\s+(.*?)\\s+from\\s+(\\w+)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher m = p.matcher(cleanSql);

        if (!m.find()) {
            System.out.println("<p class='error-msg'>SELECT no soportado.</p>");
            return;
        }

        String selected = m.group(1).trim();
        String tableName = m.group(2).trim().toLowerCase();

        Table table = database.get(tableName);

        if (table == null) {
            System.out.println("<p class='error-msg'>Tabla no encontrada: " + tableName + "</p>");
            return;
        }

        List<String> columnsToShow = new ArrayList<>();

        if (selected.equals("*")) {
            columnsToShow.addAll(table.columns);
        } else {
            String[] cols = splitByComma(selected);
            for (String col : cols) {
                columnsToShow.add(cleanColumn(col));
            }
        }

        printTable(columnsToShow, table.rows);
    }

    static void executeJoinSelect(String sql) {
        Pattern p = Pattern.compile(
            "select\\s+(.*?)\\s+from\\s+(\\w+)\\s+(\\w+)\\s+join\\s+(\\w+)\\s+(\\w+)\\s+on\\s*\\(\\s*(\\w+)\\.(\\w+)\\s*=\\s*(\\w+)\\.(\\w+)\\s*\\)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );

        Matcher m = p.matcher(sql);

        if (!m.find()) {
            System.out.println("<p class='error-msg'>JOIN no soportado.</p>");
            return;
        }

        String selected = m.group(1).trim();

        String tableAName = m.group(2).toLowerCase();
        String aliasA = m.group(3).toLowerCase();

        String tableBName = m.group(4).toLowerCase();
        String aliasB = m.group(5).toLowerCase();

        String leftAlias = m.group(6).toLowerCase();
        String leftCol = m.group(7).toLowerCase();
        String rightAlias = m.group(8).toLowerCase();
        String rightCol = m.group(9).toLowerCase();

        Table tableA = database.get(tableAName);
        Table tableB = database.get(tableBName);

        if (tableA == null || tableB == null) {
            System.out.println("<p class='error-msg'>Una tabla del JOIN no existe.</p>");
            return;
        }

        List<Map<String, String>> joinedRows = new ArrayList<>();

        for (Map<String, String> rowA : tableA.rows) {
            for (Map<String, String> rowB : tableB.rows) {

                String valLeft = getAliasValue(leftAlias, leftCol, aliasA, rowA, aliasB, rowB);
                String valRight = getAliasValue(rightAlias, rightCol, aliasA, rowA, aliasB, rowB);

                if (valLeft.equalsIgnoreCase(valRight)) {
                    Map<String, String> merged = new LinkedHashMap<>();

                    for (String col : tableA.columns) {
                        merged.put(aliasA + "." + col, rowA.get(col));
                    }

                    for (String col : tableB.columns) {
                        merged.put(aliasB + "." + col, rowB.get(col));
                    }

                    joinedRows.add(merged);
                }
            }
        }

        List<String> columnsToShow = new ArrayList<>();

        if (selected.equals("*")) {
            if (!joinedRows.isEmpty()) {
                columnsToShow.addAll(joinedRows.get(0).keySet());
            }
        } else {
            String[] cols = splitByComma(selected);
            for (String col : cols) {
                columnsToShow.add(cleanColumn(col));
            }
        }

        printTable(columnsToShow, joinedRows);
    }

    static String cleanColumn(String s) {
        s = s.trim().toLowerCase();
        if (s.contains(".")) {
            return s.substring(s.indexOf(".") + 1);
        }
        return s;
    }

    static String getAliasValue(String alias, String col, String aliasA, Map<String, String> rowA, String aliasB, Map<String, String> rowB) {
        if (alias.equals(aliasA)) return rowA.getOrDefault(col, "");
        if (alias.equals(aliasB)) return rowB.getOrDefault(col, "");
        return "";
    }

    static void printTable(List<String> columns, List<Map<String, String>> rows) {
        System.out.println("<table class='tabla-select'>");
        System.out.println("<tr>");

        for (String col : columns) {
            System.out.println("<th>" + escapeHtml(col) + "</th>");
        }

        System.out.println("</tr>");

        for (Map<String, String> row : rows) {
            System.out.println("<tr>");

            for (String col : columns) {
                System.out.println("<td>" + escapeHtml(row.getOrDefault(col, "")) + "</td>");
            }

            System.out.println("</tr>");
        }

        System.out.println("</table>");
    }

    static String removeSemicolon(String s) {
        return s.replaceAll(";\\s*$", "");
    }

    static String clean(String s) {
        s = s.trim();

        if (s.startsWith("'") && s.endsWith("'")) {
            s = s.substring(1, s.length() - 1);
        }

        return s;
    }

    static String[] splitByComma(String text) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;
        int paren = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c == '\'') {
                inString = !inString;
            }

            if (!inString) {
                if (c == '(') paren++;
                if (c == ')') paren--;
            }

            if (c == ',' && !inString && paren == 0) {
                parts.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }

        parts.add(current.toString().trim());

        return parts.toArray(new String[0]);
    }

    static String escapeHtml(String s) {
        if (s == null) return "";

        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}