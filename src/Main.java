import java.io.FileReader;
import java.io.Reader;

public class Main {
    public static void main(String[] args) {
        try {
            Reader reader = new FileReader("input.sql");
            Lexer lexer = new Lexer(reader);
            parser p = new parser(lexer);
            p.parse();
            System.out.println("Sintaxis válida");
        } catch (Exception e) {
        
        }
    }
}