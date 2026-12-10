using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Cuenta
{
    public string ChrCuencodigo { get; set; } = null!;

    public string ChrMonecodigo { get; set; } = null!;

    public string ChrSucucodigo { get; set; } = null!;

    public string ChrEmplcreacuenta { get; set; } = null!;

    public string ChrCliecodigo { get; set; } = null!;

    public decimal DecCuensaldo { get; set; }

    public DateOnly DttCuenfechacreacion { get; set; }

    public string VchCuenestado { get; set; } = null!;

    public int IntCuencontmov { get; set; }

    public string ChrCuenclave { get; set; } = null!;

    public virtual Cliente ChrCliecodigoNavigation { get; set; } = null!;

    public virtual Empleado ChrEmplcreacuentaNavigation { get; set; } = null!;

    public virtual Moneda ChrMonecodigoNavigation { get; set; } = null!;

    public virtual Sucursal ChrSucucodigoNavigation { get; set; } = null!;

    public virtual Establecimientos? Establecimientos { get; set; }

    public virtual ICollection<Movimiento> MovimientoChrCuencodigoNavigation { get; set; } = new List<Movimiento>();

    public virtual ICollection<Movimiento> MovimientoChrCuenreferenciaNavigation { get; set; } = new List<Movimiento>();

    public virtual ICollection<PagosQr> PagosQrCuentaDestinoNavigation { get; set; } = new List<PagosQr>();

    public virtual ICollection<PagosQr> PagosQrCuentaOrigenNavigation { get; set; } = new List<PagosQr>();
}
