import java.io.BufferedReader;
import java.io.FileReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

public class BatchAnalyzerPro {

    static class SentenceInfo {
        String text;
        int startLine;

        SentenceInfo(String text, int startLine) {
            this.text = text;
            this.startLine = startLine;
        }
    }

    public static void main(String[] args) {
        String fileName = "input.sql";

        if (args.length > 0) {
            fileName = args[0];
        }

        try {
            List<SentenceInfo> sentences = splitStatementsWithLines(fileName);

            if (sentences.isEmpty()) {
                System.out.println("No se encontraron sentencias para analizar.");
                return;
            }

            int count = 1;

            for (SentenceInfo sentenceInfo : sentences) {
                String sentence = sentenceInfo.text.trim();

                if (sentence.isEmpty()) {
                    continue;
                }
                String upper = sentence.toUpperCase();

if (upper.equals("GO") || upper.equals("GO;")
        || upper.startsWith("GO\n")
        || upper.startsWith("GO\r\n")
        || upper.startsWith("SET IDENTITY_INSERT")
        || upper.startsWith("DBCC CHECKIDENT")) {

    System.out.println("Sentencia " + count + " | Fila " + sentenceInfo.startLine + " | OMITIDA");
    System.out.println(sentence);
    System.out.println("Motivo: instruccion de SQL Server no evaluada por la gramatica simplificada.");
    System.out.println("--------------------------------------------------");

    count++;
    continue;
}

                if (!sentence.endsWith(";")) {
                    sentence += ";";
                }

                Lexer.resetLexicalErrors();
                parser.resetSyntaxError();

                boolean valida = true;
                List<String> erroresLexicos = new ArrayList<>();
                String errorSintactico = null;

                try {
                    Lexer lexer = new Lexer(new StringReader(sentence));
                    parser p = new parser(lexer);
                    p.parse();

                    erroresLexicos = Lexer.getLexicalErrors();
                    errorSintactico = parser.getSyntaxError();

                    if (!erroresLexicos.isEmpty() || errorSintactico != null) {
                        valida = false;
                    }

                } catch (Exception e) {
                    erroresLexicos = Lexer.getLexicalErrors();
                    errorSintactico = parser.getSyntaxError();
                    valida = false;
                }

                if (valida) {
                    System.out.println("Sentencia " + count + " | Fila " + sentenceInfo.startLine + " | VALIDA");
                    System.out.println(sentence);
                } else {
                    System.out.println("Sentencia " + count + " | Fila " + sentenceInfo.startLine + " | ERROR");
                    System.out.println(sentence);

                    for (String err : erroresLexicos) {
                        System.out.println("Detalle: " + err);
                    }

                    if (errorSintactico != null) {
                        System.out.println("Detalle: " + errorSintactico);
                    }
                }

                System.out.println("--------------------------------------------------");
                count++;
            }

        } catch (Exception e) {
            System.out.println("Error al leer archivo: " + e.getMessage());
        }
    }

    private static List<SentenceInfo> splitStatementsWithLines(String fileName) throws Exception {
        List<SentenceInfo> result = new ArrayList<>();

        BufferedReader br = new BufferedReader(new FileReader(fileName));
        StringBuilder current = new StringBuilder();

        String line;
        int currentLine = 1;
        int startLine = 1;

        while ((line = br.readLine()) != null) {
            if (!line.trim().isEmpty() && current.length() == 0) {
                startLine = currentLine;
            }

            current.append(line).append("\n");

            if (line.contains(";")) {
                result.add(new SentenceInfo(current.toString(), startLine));
                current = new StringBuilder();
            }

            currentLine++;
        }

        String restante = current.toString().trim();
        if (!restante.isEmpty()) {
            result.add(new SentenceInfo(restante, startLine));
        }

        br.close();
        return result;
    }
}
