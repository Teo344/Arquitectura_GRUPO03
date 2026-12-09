using System;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Conversión de monedas (RF-09, todos los roles) y saldos del cliente en otra moneda (RF-10).
    /// La tasa la consulta el servidor; si la API externa no respondió, se muestra su aviso.
    /// </summary>
    public sealed class ConversionControlador : ControladorBase
    {
        private readonly ConversionVista vista;
        private readonly ConversionSoapService servicio;
        private readonly SesionModelo sesion;

        public ConversionControlador(ConversionVista vista, ConversionSoapService servicio, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.sesion = sesion;
        }

        public async Task ConvertirAsync(string? importe, string? origen, string? destino)
        {
            decimal valor;
            string monedaOrigen;
            string monedaDestino;
            try
            {
                valor = Validacion.ImporteConversion(importe);
                monedaOrigen = Validacion.Moneda(origen);
                monedaDestino = Validacion.Moneda(destino);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                ConversionModelo resultado = await servicio.ConvertirAsync(sesion.Token, valor, monedaOrigen, monedaDestino);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarConversion(resultado);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public async Task ConvertirSaldosAsync(string? destino)
        {
            string monedaDestino;
            try
            {
                monedaDestino = Validacion.Moneda(destino);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                SaldosConvertidosModelo resultado = await servicio.ConvertirSaldosAsync(sesion.Token, monedaDestino);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarSaldos(resultado);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        private void MostrarError(Exception error)
        {
            if (!Activo)
            {
                return;
            }
            vista.SetProcesando(false);
            if (RequiereNuevoLogin(error))
            {
                vista.VolverAlLogin(MensajeDe(error));
                return;
            }
            vista.MostrarMensaje(MensajeDe(error), true);
        }
    }
}
