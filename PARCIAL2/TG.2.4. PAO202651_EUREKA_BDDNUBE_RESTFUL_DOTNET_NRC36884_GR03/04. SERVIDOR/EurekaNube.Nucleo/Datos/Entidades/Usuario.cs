using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Usuario
{
    public string ChrEmplcodigo { get; set; } = null!;

    public string VchEmplusuario { get; set; } = null!;

    public string VchEmplclave { get; set; } = null!;

    public string VchEmplestado { get; set; } = null!;

    public string Rol { get; set; } = null!;

    public virtual Empleado ChrEmplcodigoNavigation { get; set; } = null!;
}
