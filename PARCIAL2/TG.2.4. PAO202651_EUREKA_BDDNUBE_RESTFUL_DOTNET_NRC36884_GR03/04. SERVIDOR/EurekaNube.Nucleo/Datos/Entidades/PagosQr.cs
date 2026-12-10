using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class PagosQr
{
    public long IdPago { get; set; }

    public string Referencia { get; set; } = null!;

    public long IdSolicitud { get; set; }

    public string CodigoCliente { get; set; } = null!;

    public string CuentaOrigen { get; set; } = null!;

    public long IdEstablecimiento { get; set; }

    public string CuentaDestino { get; set; } = null!;

    public decimal Importe { get; set; }

    public string Moneda { get; set; } = null!;

    public string Estado { get; set; } = null!;

    public string ClaveIdempotencia { get; set; } = null!;

    public int MovDebito { get; set; }

    public int MovCredito { get; set; }

    public DateTime FechaPago { get; set; }

    public virtual Cliente CodigoClienteNavigation { get; set; } = null!;

    public virtual Cuenta CuentaDestinoNavigation { get; set; } = null!;

    public virtual Cuenta CuentaOrigenNavigation { get; set; } = null!;

    public virtual Establecimientos IdEstablecimientoNavigation { get; set; } = null!;

    public virtual SolicitudesQr IdSolicitudNavigation { get; set; } = null!;
}
