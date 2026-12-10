using System;
using System.Collections.Generic;

namespace EurekaNube.Nucleo.Datos.Entidades;

public partial class UsuarioCliente
{
    public long IdUsuario { get; set; }

    public string CodigoCliente { get; set; } = null!;

    public string Username { get; set; } = null!;

    public string PasswordHash { get; set; } = null!;

    public bool Activo { get; set; }

    public int IntentosFallidos { get; set; }

    public DateTime? BloqueadoHasta { get; set; }

    public DateTime? UltimoAcceso { get; set; }

    public DateTime FechaRegistro { get; set; }

    public virtual Cliente CodigoClienteNavigation { get; set; } = null!;
}
