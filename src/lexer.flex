%%

%class Lexer
%unicode
%cup
%line
%column

%{
    public static java.util.List<String> lexicalErrors = new java.util.ArrayList<>();

    public static void resetLexicalErrors() {
        lexicalErrors.clear();
    }

    public static java.util.List<String> getLexicalErrors() {
        return lexicalErrors;
    }

    private java_cup.runtime.Symbol symbol(int type) {
        return new java_cup.runtime.Symbol(type, yyline + 1, yycolumn + 1);
    }

    private java_cup.runtime.Symbol symbol(int type, Object value) {
        return new java_cup.runtime.Symbol(type, yyline + 1, yycolumn + 1, value);
    }
%}

LETRA = [a-zA-Z_]
DIGITO = [0-9]
ID = {LETRA}({LETRA}|{DIGITO})*
NUM = {DIGITO}+
CADENA = \'([^\\\']|\\.)*\'
ESPACIOS = [ \t\r\n]+

%%

{ESPACIOS}              { }

/* PALABRAS RESERVADAS */
"create"                { return symbol(sym.CREATE, yytext()); }
"table"                 { return symbol(sym.TABLE, yytext()); }
"select"                { return symbol(sym.SELECT, yytext()); }
"from"                  { return symbol(sym.FROM, yytext()); }
"where"                 { return symbol(sym.WHERE, yytext()); }
"update"                { return symbol(sym.UPDATE, yytext()); }
"set"                   { return symbol(sym.SET, yytext()); }
"insert"                { return symbol(sym.INSERT, yytext()); }
"into"                  { return symbol(sym.INTO, yytext()); }
"values"                { return symbol(sym.VALUES, yytext()); }
"join"                  { return symbol(sym.JOIN, yytext()); }
"on"                    { return symbol(sym.ON, yytext()); }
"as"                    { return symbol(sym.AS, yytext()); }
"group"                 { return symbol(sym.GROUP, yytext()); }
"by"                    { return symbol(sym.BY, yytext()); }

"int"                   { return symbol(sym.INT_T, yytext()); }
"varchar"               { return symbol(sym.VARCHAR_T, yytext()); }
"datetime"              { return symbol(sym.DATETIME_T, yytext()); }
"decimal"               { return symbol(sym.DECIMAL_T, yytext()); }

"conteo"                { return symbol(sym.CONTEO, yytext()); }
"sum"                   { return symbol(sym.SUM, yytext()); }

/* SIMBOLOS */
"("                     { return symbol(sym.PAR_IZQ, yytext()); }
")"                     { return symbol(sym.PAR_DER, yytext()); }
","                     { return symbol(sym.COMA, yytext()); }
";"                     { return symbol(sym.PUNTOCOMA, yytext()); }
"."                     { return symbol(sym.PUNTO, yytext()); }
"*"                     { return symbol(sym.ASTERISCO, yytext()); }
"="                     { return symbol(sym.IGUAL, yytext()); }

/* TOKENS */
{NUM}                   { return symbol(sym.NUMERO, yytext()); }
{CADENA}                { return symbol(sym.CADENA, yytext()); }
{ID}                    { return symbol(sym.ID, yytext()); }

/* ERROR LEXICO */
. {
    lexicalErrors.add(
        "Error lexico en fila " + (yyline + 1) +
        ", columna " + (yycolumn + 1) +
        ", simbolo: '" + yytext() + "'"
    );
}