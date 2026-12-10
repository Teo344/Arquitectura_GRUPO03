using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Cliente
{
    public string ChrCliecodigo { get; set; } = null!;

    public string VchCliepaterno { get; set; } = null!;

    public string VchCliematerno { get; set; } = null!;

    public string VchClienombre { get; set; } = null!;

    public string ChrCliedni { get; set; } = null!;

    public string VchClieciudad { get; set; } = null!;

    public string VchCliedireccion { get; set; } = null!;

    public string? VchClietelefono { get; set; }

    public string? VchClieemail { get; set; }

    public virtual ICollection<Cuenta> Cuenta { get; set; } = new List<Cuenta>();

    public virtual ICollection<Establecimientos> Establecimientos { get; set; } = new List<Establecimientos>();

    public virtual ICollection<PagosQr> PagosQr { get; set; } = new List<PagosQr>();

    public virtual UsuarioCliente? UsuarioCliente { get; set; }
}
