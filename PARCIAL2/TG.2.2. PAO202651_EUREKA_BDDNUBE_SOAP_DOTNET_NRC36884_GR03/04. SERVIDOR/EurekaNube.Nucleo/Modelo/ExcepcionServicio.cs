using System.Runtime.Serialization;

namespace EurekaNube.Nucleo.Modelo;

/// <summary>
/// Excepción de negocio del núcleo. No depende del protocolo: la fachada SOAP la convierte en
/// FaultException&lt;ErrorServicio&gt; y la fachada REST en JSON con su código HTTP.
/// </summary>
public class ExcepcionServicio : Exception
{
    public CodigoError Error { get; }

    public ExcepcionServicio(CodigoError error) : base(error.Mensaje)
    {
        Error = error;
    }

    public ExcepcionServicio(CodigoError error, Exception causa) : base(error.Mensaje, causa)
    {
        Error = error;
    }

    public string Codigo => Error.Codigo;
}

/// <summary>Detalle estructurado de un error (RNF-009): el mismo formato en SOAP y en REST.</summary>
[DataContract(Name = "ErrorServicio", Namespace = Contrato.Namespace)]
public class ErrorServicio
{
    [DataMember(Name = "codigo", Order = 1)] public string Codigo { get; set; } = "";
    [DataMember(Name = "mensaje", Order = 2)] public string Mensaje { get; set; } = "";

    public ErrorServicio()
    {
    }

    public ErrorServicio(CodigoError error)
    {
        Codigo = error.Codigo;
        Mensaje = error.Mensaje;
    }
}

/// <summary>Namespace XML del contrato: el mismo de los servidores Java y de TG.1.2.</summary>
public static class Contrato
{
    public const string Namespace = "http://wservicios.controladores.monster.edu.ec/";
}
