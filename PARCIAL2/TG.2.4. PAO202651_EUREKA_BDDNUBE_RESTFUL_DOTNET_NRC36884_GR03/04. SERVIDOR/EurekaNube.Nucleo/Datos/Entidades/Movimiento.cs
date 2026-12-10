using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Movimiento
{
    public string ChrCuencodigo { get; set; } = null!;

    public int IntMovinumero { get; set; }

    public DateOnly DttMovifecha { get; set; }

    public string ChrEmplcodigo { get; set; } = null!;

    public string ChrTipocodigo { get; set; } = null!;

    public decimal DecMoviimporte { get; set; }

    public string? ChrCuenreferencia { get; set; }

    public virtual Cuenta ChrCuencodigoNavigation { get; set; } = null!;

    public virtual Cuenta? ChrCuenreferenciaNavigation { get; set; }

    public virtual Empleado ChrEmplcodigoNavigation { get; set; } = null!;

    public virtual Tipomovimiento ChrTipocodigoNavigation { get; set; } = null!;
}
