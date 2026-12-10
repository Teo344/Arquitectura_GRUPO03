// Utilidades de interfaz de EurekaBank v2 (escritorio y móvil).

/** Copia un texto al portapapeles (contenido del QR, referencia de un pago). */
export async function copiar(texto) {
    try {
        await navigator.clipboard.writeText(texto);
        return true;
    } catch {
        return false;
    }
}
