using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Establecimientos
{
    public long IdEstablecimiento { get; set; }

    public string Nombre { get; set; } = null!;

    public string Ruc { get; set; } = null!;

    public string? Direccion { get; set; }

    public string? Telefono { get; set; }

    public string? Correo { get; set; }

    public string CodigoClienteDueno { get; set; } = null!;

    public string CuentaReceptora { get; set; } = null!;

    public string Estado { get; set; } = null!;

    public DateTime FechaRegistro { get; set; }

    public virtual Cliente CodigoClienteDuenoNavigation { get; set; } = null!;

    public virtual Cuenta CuentaReceptoraNavigation { get; set; } = null!;

    public virtual ICollection<PagosQr> PagosQr { get; set; } = new List<PagosQr>();

    public virtual ICollection<SolicitudesQr> SolicitudesQr { get; set; } = new List<SolicitudesQr>();
}
