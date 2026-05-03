@echo off
cd /d "%~dp0src"
java -cp .;..\tools\java-cup-11b-runtime.jar BatchAnalyzerPro "..\uploads\entrada.sql"