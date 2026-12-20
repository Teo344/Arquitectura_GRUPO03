# -Verificar "cedula clave": solo entradas y consultas del catálogo, sin modificar datos.
param([string]$Verificar)

# Entrada y salida UTF-8 para los textos en español, en PowerShell y NetBeans.
[Console]::InputEncoding = [Text.UTF8Encoding]::new($false)
[Console]::OutputEncoding = [Text.UTF8Encoding]::new($false)
$OutputEncoding = [Console]::OutputEncoding

Push-Location -LiteralPath $PSScriptRoot
try {
    if ($Verificar) {
        & mvn compile exec:java '-Dexec.mainClass=ec.edu.monster.pruebas.PruebaConsolaREST' "-Dexec.args=$Verificar"
    } else {
        & mvn compile exec:java
    }
    $consoleRunExit = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $consoleRunExit
