using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Sucursal
{
    public string ChrSucucodigo { get; set; } = null!;

    public string VchSucunombre { get; set; } = null!;

    public string VchSucuciudad { get; set; } = null!;

    public string? VchSucudireccion { get; set; }

    public int IntSucucontcuenta { get; set; }

    public virtual ICollection<Asignado> Asignado { get; set; } = new List<Asignado>();

    public virtual ICollection<Cuenta> Cuenta { get; set; } = new List<Cuenta>();
}
