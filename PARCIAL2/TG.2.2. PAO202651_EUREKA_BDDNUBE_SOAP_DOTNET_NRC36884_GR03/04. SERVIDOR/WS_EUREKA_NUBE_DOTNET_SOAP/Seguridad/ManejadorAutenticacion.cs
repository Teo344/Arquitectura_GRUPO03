using System.Collections.ObjectModel;
using CoreWCF;
using CoreWCF.Channels;
using CoreWCF.Description;
using CoreWCF.Dispatcher;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using WS_EUREKA_NUBE_DOTNET_SOAP.Controladores;

namespace WS_EUREKA_NUBE_DOTNET_SOAP.Seguridad;

/// <summary>
/// Middleware de autenticación (equivalente del SOAPHandler de Java y del inspector de TG.1.2).
/// Lee el elemento "token" de la cabecera SOAP (sin importar su namespace), lo valida con
/// GestorToken y deja la Sesion en las propiedades del mensaje. Si falla, responde un SOAP Fault
/// con el mismo detalle ErrorServicio que generan los servicios.
/// </summary>
public class ManejadorAutenticacion : IDispatchMessageInspector
{
    /// <summary>Las fachadas la leen con OperationContext.Current.IncomingMessageProperties.</summary>
    public const string PropiedadSesion = "sesion";
    private const string ElementoToken = "token";

    public object? AfterReceiveRequest(ref Message request, IClientChannel channel, InstanceContext instanceContext)
    {
        try
        {
            request.Properties[PropiedadSesion] = GestorToken.Instancia.Validar(LeerToken(request.Headers));
        }
        catch (ExcepcionServicio e)
        {
            throw Fachada.Fault(e.Error);
        }
        return null;
    }

    public void BeforeSendReply(ref Message reply, object correlationState)
    {
    }

    /// <summary>Texto del primer encabezado "token", o null. También lo usa cerrarSesion.</summary>
    public static string? LeerToken(MessageHeaders cabeceras)
    {
        for (int i = 0; i < cabeceras.Count; i++)
        {
            if (cabeceras[i].Name == ElementoToken)
            {
                using var lector = cabeceras.GetReaderAtHeader(i);
                return lector.ReadElementContentAsString();
            }
        }
        return null;
    }
}

/// <summary>
/// Marca un servicio como protegido: registra ManejadorAutenticacion en todos sus endpoints, salvo
/// el de metadatos (?wsdl). Es el equivalente de @HandlerChain en el servidor Java.
/// </summary>
[AttributeUsage(AttributeTargets.Class)]
public class ProtegidoAttribute : Attribute, IServiceBehavior
{
    public void ApplyDispatchBehavior(ServiceDescription descripcion, ServiceHostBase host)
    {
        foreach (ChannelDispatcherBase canalBase in host.ChannelDispatchers)
        {
            if (canalBase is not ChannelDispatcher canal)
            {
                continue;
            }
            foreach (EndpointDispatcher endpoint in canal.Endpoints)
            {
                if (endpoint.ContractName != "IMetadataExchange")
                {
                    endpoint.DispatchRuntime.MessageInspectors.Add(new ManejadorAutenticacion());
                }
            }
        }
    }

    public void AddBindingParameters(ServiceDescription descripcion, ServiceHostBase host,
        Collection<ServiceEndpoint> endpoints, BindingParameterCollection parametros)
    {
    }

    public void Validate(ServiceDescription descripcion, ServiceHostBase host)
    {
    }
}
