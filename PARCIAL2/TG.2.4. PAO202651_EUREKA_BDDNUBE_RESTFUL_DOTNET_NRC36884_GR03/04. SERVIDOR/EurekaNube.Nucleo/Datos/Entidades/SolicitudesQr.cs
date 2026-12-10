using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class SolicitudesQr
{
    public long IdSolicitud { get; set; }

    public long IdEstablecimiento { get; set; }

    public string TokenQr { get; set; } = null!;

    public decimal Importe { get; set; }

    public string Moneda { get; set; } = null!;

    public string? Concepto { get; set; }

    public DateTime FechaCreacion { get; set; }

    public DateTime FechaExpiracion { get; set; }

    public string Estado { get; set; } = null!;

    public string CreadoPor { get; set; } = null!;

    public virtual Establecimientos IdEstablecimientoNavigation { get; set; } = null!;

    public virtual PagosQr? PagosQr { get; set; }
}
