namespace ec.edu.monster.modelo
{
    /// <summary>Operaciones monetarias que ofrece TransaccionWS (RF-05 a RF-07).</summary>
    public enum TipoTransaccion
    {
        Deposito,
        Retiro,
        Transferencia
    }

    public static class TipoTransaccionExtensiones
    {
        public static string NombreVisible(this TipoTransaccion tipo)
        {
            return tipo switch
            {
                TipoTransaccion.Deposito => "Depósito",
                TipoTransaccion.Retiro => "Retiro",
                _ => "Transferencia"
            };
        }
    }
}
