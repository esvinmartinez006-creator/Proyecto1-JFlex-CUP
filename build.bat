@echo off
cd src

echo Generando lexer...
java -jar ..\tools\jflex-full-1.9.1.jar lexer.flex

echo Generando parser...
java -jar ..\tools\java-cup-11b.jar parser.cup

echo Compilando...
javac -cp .;..\tools\java-cup-11b-runtime.jar *.java

echo Ejecutando...
java -cp .;..\tools\java-cup-11b-runtime.jar Main

pause