using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class Logsession
{
    public int IntLogid { get; set; }

    public string ChrEmplcodigo { get; set; } = null!;

    public DateTime DttLogingreso { get; set; }

    public DateTime? DttLogsalida { get; set; }

    public string VchLogip { get; set; } = null!;

    public string VchLoghostname { get; set; } = null!;

    public virtual Empleado ChrEmplcodigoNavigation { get; set; } = null!;
}
