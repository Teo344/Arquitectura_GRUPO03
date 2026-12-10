using System.Collections.Generic;
using ec.edu.monster.modelo;

namespace ec.edu.monster.vista
{
    // Parámetros de los componentes de la vista (vista/componentes/_*.cshtml), los mismos de los tags
    // del cliente web Java (WEB-INF/tags) y de los componentes Razor de TG.1.2.

    /// <summary>Campo de texto: etiqueta encima, caja de 48 de alto y ayuda debajo. Las claves se pueden mostrar u ocultar.</summary>
    public sealed record CampoVista(string Nombre, string Etiqueta, string? Valor = null, string? Marcador = null,
        string? Ayuda = null, bool Clave = false, string? ModoEntrada = null, string? Autocompletar = null,
        bool Enfocar = false, int? Maximo = null);

    /// <summary>Etiqueta pequeña. Variante: azul, cian, cian-oscuro, exito o advertencia.</summary>
    public sealed record ChipVista(string Texto, string Variante = "azul", string? Icono = null);

    /// <summary>Alerta con icono y texto; no se muestra si no hay texto.</summary>
    public sealed record AlertaVista(string? Texto, bool Error);

    /// <summary>Opción de un selector segmentado (enlace).</summary>
    public sealed record SegmentoVista(string Href, string Texto, string? Icono, bool Elegido);

    /// <summary>Tarjeta del menú: toda la tarjeta es el enlace.</summary>
    public sealed record TarjetaAccionVista(string Href, string Titulo, string Descripcion, string Icono, bool Acento = false);

    /// <summary>Fila etiqueta / valor de una ficha; la destacada usa el título H4.</summary>
    public sealed record FilaDatoVista(string Etiqueta, string? Valor, bool Destacado = false);

    /// <summary>Mensaje centrado para cuando todavía no hay datos.</summary>
    public sealed record EstadoVacioVista(string Icono, string Titulo, string Texto);

    /// <summary>Pago con QR en una lista: Ingreso para el comercio (cobro), si no, para el pagador.</summary>
    public sealed record ItemPagoVista(PagoModelo Pago, string? Enlace, bool Ingreso);

    /// <summary>Diálogo de confirmación con el resumen, Cancelar y el botón que envía el formulario.</summary>
    public sealed record ConfirmacionVista(string Titulo, IReadOnlyList<string[]> Filas, string Accion, string Cancelar,
        string TextoConfirmar, IReadOnlyDictionary<string, string?> Campos, string? Nota = null);
}
