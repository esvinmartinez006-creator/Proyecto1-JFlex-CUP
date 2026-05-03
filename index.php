<?php
$resultado = "";
$consulta = "";
$resultadoTabla = "";

if ($_SERVER["REQUEST_METHOD"] === "POST") {

    // CONSULTA MANUAL
    if (!empty($_POST["consulta"])) {

        $consulta = $_POST["consulta"];

        // Guardar lo escrito como archivo SQL principal
        file_put_contents("uploads/entrada.sql", $consulta);

        // FASE 1 y 2: analizar todo el contenido escrito
        $salida = [];
        exec("run_batch_parser.bat", $salida);
        $resultado = implode("\n", $salida);

        // FASE 3: ejecutar CREATE, INSERT, UPDATE y SELECT desde el textarea
        $salidaFase3 = [];
        exec("run_sql_file_executor.bat", $salidaFase3);
        $resultadoTabla = implode("\n", $salidaFase3);
    }

    // SUBIDA DE ARCHIVO
    if (!empty($_FILES["archivo"]["name"])) {

        $archivo = $_FILES["archivo"]["tmp_name"];
        $destino = "uploads/entrada.sql";

        move_uploaded_file($archivo, $destino);

        // Mostrar contenido del archivo en el editor
        $consulta = file_get_contents($destino);

        // FASE 1 y 2: analizar archivo completo
        $salidaArchivo = [];
        exec("run_batch_parser.bat", $salidaArchivo);
        $resultado = implode("\n", $salidaArchivo);

        // FASE 3: ejecutar SELECT del archivo
        $salidaFase3 = [];
        exec("run_sql_file_executor.bat", $salidaFase3);
        $resultadoTabla = implode("\n", $salidaFase3);
    }
}
?>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Micro SQL</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>

<h1>My Micro SQL</h1>

<div class="contenedor">

    <div class="panel">

        <h2>Editor SQL</h2>

        <form method="post" enctype="multipart/form-data">

            <textarea name="consulta" rows="12"><?php echo htmlspecialchars($consulta); ?></textarea>

            <br><br>

            <button type="submit">Ejecutar</button>

            <input type="file" name="archivo" accept=".txt,.sql">

            <button type="submit">Cargar archivo</button>

            <button type="button" onclick="limpiarEntrada()">Limpiar entrada</button>

        </form>

    </div>

    <div class="panel">

        <h2>Resultado de Análisis (Fase 1 y 2)</h2>

        <textarea rows="10" readonly><?php echo htmlspecialchars($resultado); ?></textarea>

        <h2>Fase 3 - Resultado SELECT</h2>

        <div class="resultado-ejecucion">
            <?php 
                if (!empty($resultadoTabla)) {
                    echo $resultadoTabla;
                } else {
                    echo "<p class='info-msg'>Aqui apareceran los resultados de las consultas SELECT.</p>";
                }
            ?>
        </div>

    </div>

</div>

<script>
function limpiarEntrada() {
    document.querySelector('textarea[name="consulta"]').value = "";
}
</script>

</body>
</html>