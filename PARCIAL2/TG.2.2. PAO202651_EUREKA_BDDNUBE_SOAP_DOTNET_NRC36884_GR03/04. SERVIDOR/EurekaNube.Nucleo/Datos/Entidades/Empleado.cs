using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Empleado
{
    public string ChrEmplcodigo { get; set; } = null!;

    public string VchEmplpaterno { get; set; } = null!;

    public string VchEmplmaterno { get; set; } = null!;

    public string VchEmplnombre { get; set; } = null!;

    public string VchEmplciudad { get; set; } = null!;

    public string? VchEmpldireccion { get; set; }

    public virtual ICollection<Asignado> Asignado { get; set; } = new List<Asignado>();

    public virtual ICollection<Cuenta> Cuenta { get; set; } = new List<Cuenta>();

    public virtual ICollection<Logsession> Logsession { get; set; } = new List<Logsession>();

    public virtual ICollection<Movimiento> Movimiento { get; set; } = new List<Movimiento>();

    public virtual Usuario? Usuario { get; set; }
}
