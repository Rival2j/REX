/* Analizador léxico de REX */
package rex;

import java_cup.runtime.Symbol;
import rex.errores.Errores;

%%

%class Lexer
%public
%unicode
%cup
%line
%column

%{
    private Errores errores;

    public Lexer(java.io.Reader in, Errores errores) {
        this(in);
        this.errores = errores;
    }

    private Symbol token(int tipo) {
        return new Symbol(tipo, yyline + 1, yycolumn + 1, yytext());
    }

    private void error(String codigo, String mensaje) {
        errores.lexico(codigo, mensaje, yytext(), yyline + 1, yycolumn + 1);
    }

    private Symbol identificador() {
        if (yylength() > 32) {
            error("E03", "Identificador demasiado largo");
            return null;
        }
        return token(sym.ID);
    }

    private Symbol entero() {
        try {
            Long.parseLong(yytext());
        } catch (NumberFormatException e) {
            error("E08", "Entero fuera de rango");
            return null;
        }
        return token(sym.LIT_ENTERO);
    }
%}

BLANCO      = [ \t\r\n\f]+
COM_LINEA   = "//" [^\r\n]*
COM_BLOQUE  = "/*" ~"*/"
ID          = [a-z] [a-z_]*
PALABRA     = [\p{L}_] [\p{L}\p{Nd}_]*
ENTERO      = [0-9]+
REAL        = [0-9]+ "." [0-9]+
CADENA      = \" ([^\"\\\r\n] | \\.)* \" | \' ([^\'\\\r\n] | \\.)* \'
CADENA_MAL  = \" ([^\"\\\r\n] | \\.)* \\? | \' ([^\'\\\r\n] | \\.)* \\?

%%

/* Se ignoran */
{BLANCO}        { }
{COM_LINEA}     { }
{COM_BLOQUE}    { }
"/*" ([^*] | "*"+ [^*/])* "*"*       { errores.lexico("E05", "Comentario de bloque sin cerrar", "/*", yyline + 1, yycolumn + 1); }

/* Tipos de datos */
"lilint"    { return token(sym.TIPO_LIL); }
"int"       { return token(sym.TIPO_INT); }
"biggie"    { return token(sym.TIPO_BIGGIE); }
"float"     { return token(sym.TIPO_FLOAT); }
"double"    { return token(sym.TIPO_DOUBLE); }
"char"      { return token(sym.TIPO_CHAR); }
"string"    { return token(sym.TIPO_STRING); }
"bool"      { return token(sym.TIPO_BOOL); }
"void"      { return token(sym.TIPO_VOID); }
"node"      { return token(sym.TIPO_NODE); }

/* Control de flujo e instrucciones */
"if"        { return token(sym.IF); }
"else"      { return token(sym.ELSE); }
"while"     { return token(sym.WHILE); }
"for"       { return token(sym.FOR); }
"do"        { return token(sym.DO); }
"switch"    { return token(sym.SWITCH); }
"case"      { return token(sym.CASE); }
"default"   { return token(sym.DEFAULT); }
"break"     { return token(sym.BREAK); }
"continue"  { return token(sym.CONTINUE); }
"return"    { return token(sym.RETURN); }
"true"      { return token(sym.TRUE); }
"false"     { return token(sym.FALSE); }
"print"     { return token(sym.PRINT); }
"read"      { return token(sym.READ); }
"null"      { return token(sym.NULL); }

/* Identificadores (las reservadas ganan por estar antes) */
{ID}        { Symbol s = identificador(); if (s != null) return s; }
{PALABRA}   { error("E02", "Identificador mal formado"); }

/* Literales y números mal formados */
{ENTERO}    { Symbol s = entero(); if (s != null) return s; }
{REAL}      { return token(sym.LIT_REAL); }
{CADENA}    { return token(sym.LIT_CADENA); }
{CADENA_MAL} { error("E04", "Cadena sin cerrar"); }
[0-9]+ [\p{L}_] [\p{L}\p{Nd}_]*        { error("E06", "Número mal formado"); }
[0-9]+ "."                             { error("E07", "Real mal formado"); }
"." [0-9]+                             { error("E07", "Real mal formado"); }
[0-9]+ "." [0-9]* ("." [0-9]*)+        { error("E07", "Real mal formado"); }
{REAL} [\p{L}_] [\p{L}\p{Nd}_]*        { error("E07", "Real mal formado"); }

/* Operadores */
"+"     { return token(sym.OP_SUMA); }
"-"     { return token(sym.OP_RESTA); }
"*"     { return token(sym.OP_MULT); }
"/"     { return token(sym.OP_DIV); }
"%"     { return token(sym.OP_MOD); }
"**"    { return token(sym.OP_POT); }
"++"    { return token(sym.OP_INC); }
"--"    { return token(sym.OP_DEC); }
"="     { return token(sym.OP_ASIG); }
"+="    { return token(sym.OP_ASIG_SUMA); }
"-="    { return token(sym.OP_ASIG_RESTA); }
"*="    { return token(sym.OP_ASIG_MULT); }
"/="    { return token(sym.OP_ASIG_DIV); }
"%="    { return token(sym.OP_ASIG_MOD); }
"=="    { return token(sym.OP_IGUAL); }
"!="    { return token(sym.OP_DIFERENTE); }
"<"     { return token(sym.OP_MENOR); }
">"     { return token(sym.OP_MAYOR); }
"<="    { return token(sym.OP_MENOR_IGUAL); }
">="    { return token(sym.OP_MAYOR_IGUAL); }
"&&"    { return token(sym.OP_AND); }
"||"    { return token(sym.OP_OR); }
"!"     { return token(sym.OP_NOT); }
"->"    { return token(sym.OP_FLECHA); }

/* Delimitadores */
"("     { return token(sym.PAR_ABRE); }
")"     { return token(sym.PAR_CIERRA); }
"{"     { return token(sym.LLAVE_ABRE); }
"}"     { return token(sym.LLAVE_CIERRA); }
"["     { return token(sym.CORCHETE_ABRE); }
"]"     { return token(sym.CORCHETE_CIERRA); }
";"     { return token(sym.PUNTO_COMA); }
","     { return token(sym.COMA); }
":"     { return token(sym.DOS_PUNTOS); }
"."     { return token(sym.PUNTO); }

[^]     { error("E01", "Símbolo no permitido"); }

<<EOF>> { return new Symbol(sym.EOF, yyline + 1, yycolumn + 1); }
