using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Agencias
{
    public long IdAgencia { get; set; }

    public string Codigo { get; set; } = null!;

    public string Nombre { get; set; } = null!;

    public string Direccion { get; set; } = null!;

    public string Ciudad { get; set; } = null!;

    public string Provincia { get; set; } = null!;

    public string? Telefono { get; set; }

    public string? Correo { get; set; }

    public decimal Latitud { get; set; }

    public decimal Longitud { get; set; }

    public string? Horario { get; set; }

    public string? Servicios { get; set; }

    public string Estado { get; set; } = null!;

    public DateTime FechaRegistro { get; set; }
}
