"""Genera specs/secuencia/TG22 y TG24 (diagramas de secuencia de EurekaBank v2 .NET con la BDD en la nube) para
ds_detalle.vbs.

Fuente:
- Los nombres de archivo salen del ECUD .NET (uml_tg2/ecud_tg2net.py) con CU_ cambiado por DS_, igual que en casos de
  uso y actividad. Hay uno por cada caso principal (ECUD1-23, un RF cada uno) y uno por cada caso extendido de error
  (ECUD28-36). Los incluidos (24-27) aparecen dentro de cada secuencia; los de la nube (RC) no pasan por el servidor.
- El servidor .NET de la Persona 2 todavía no existe: las líneas de vida siguen el contrato congelado y la arquitectura
  del README (PARCIAL2/README_EUREKABANK_DOTNET_BDDNUBE.md, secciones 4 y 6):
  fachada CoreWCF XWS (SOAP) o controlador Web API (REST) → ServicioX del núcleo EurekaNube.Nucleo →
  ServicioAutorizacion / ServicioValidacion → EurekaBankContext (EF Core 10, Database First) → SQL Server en RDS, y
  FrankfurterClient, OsrmClient y GeneradorQR (QRCoder) en Integracion/. El token lo lee un IDispatchMessageInspector
  (SOAP) o un filtro de acción (REST) y lo valida GestorToken.
- Del lado del cliente: la vista Razor de EurekaNube.Shared (o de la web MVC), su controlador y la implementación de
  IServicioEureka (ServicioEurekaSoap o ServicioEurekaRest).
- Los códigos de error y su estado HTTP salen de ers_tg2net.CODIGOS, la misma tabla del ERS.

Cuando la Persona 2 suba el servidor, se revisan los nombres contra el código real y se regenera con gen_ds_tg2.sh.
RF-19 (pago QR): DS_19 muestra la transacción Serializable, los bloqueos UPDLOCK en orden, el cobro PAGADO y el commit;
DS_36 muestra la falla después del débito y el rollback.

Mensajes: (origen, destino, texto) es una llamada; con 'R' al final es un retorno; origen = destino es reflexivo.
uso: python -X utf8 generar_specs_ds_tg2net.py
"""
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI))
sys.path.insert(0, str(AQUI.parent / 'uml_tg2'))
import generar_specs_ds_tg2 as ds_java  # noqa: E402
from ecud_tg2 import diagrama  # noqa: E402
from ecud_tg2net import casos  # noqa: E402
from ers_tg2net import CODIGOS  # noqa: E402

HTTP = {c[0]: c[2] for c in CODIGOS}
MENSAJE = {c[0]: c[1].rstrip('.') for c in CODIGOS}
BD = ds_java.BD
ds_java.ACTORES.update({
    'TODOS': 'Administrador / Cajero / Cliente', 'ADMINISTRADOR': 'Administrador', 'CAJERO': 'Cajero',
    'CLIENTE': 'Cliente', 'CAJERO_CLIENTE': 'Cajero / Cliente', 'DUENO': 'Cliente (dueño) / Administrador',
    'CLIENTE_ADMIN': 'Cliente / Administrador'})

TITULO = {28: 'credenciales incorrectas', 29: 'rol no autorizado', 30: 'cuenta ajena', 31: 'fondos insuficientes',
          32: 'transferencia entre monedas distintas', 33: 'cobro QR ya pagado', 34: 'cédula repetida',
          35: 'OSRM no disponible', 36: 'falla de la base en el pago QR (rollback)'}


def generar(e):
    soap = e == 'SOAP'
    CLI = 'SERVICIO_EUREKA_SOAP' if soap else 'SERVICIO_EUREKA_REST'
    FIL = 'INSPECTOR_TOKEN' if soap else 'FILTRO_TOKEN'
    GT, AUT, SV, CTX = 'GESTOR_TOKEN', 'SERVICIO_AUTORIZACION', 'SERVICIO_VALIDACION', 'EUREKABANK_CONTEXT'
    F = lambda ws, ctl: ws if soap else ctl  # noqa: E731
    AUW = F('AUTENTICACION_WS', 'AUTENTICACION_CONTROLLER')
    CUW = F('CUENTA_WS', 'CUENTAS_CONTROLLER')
    TRW = F('TRANSACCION_WS', 'TRANSACCIONES_CONTROLLER')
    COW = F('CONVERSION_WS', 'CONVERSION_CONTROLLER')
    AGW = F('AGENCIA_WS', 'AGENCIAS_CONTROLLER')
    CLW = F('CLIENTE_WS', 'CLIENTES_CONTROLLER')
    CMW = F('PAGO_QR_WS', 'COMERCIOS_CONTROLLER')   # comercios y generar cobro
    CBW = F('PAGO_QR_WS', 'COBROS_CONTROLLER')      # imagen, consultar, cancelar y cobros recibidos
    PGW = F('PAGO_QR_WS', 'PAGOS_CONTROLLER')       # pagar, comprobante e historial
    SA, SC, ST, SCO = 'SERVICIO_AUTENTICACION', 'SERVICIO_CUENTA', 'SERVICIO_TRANSACCION', 'SERVICIO_CONVERSION'
    SAG, SCL, SCM, SPQ = 'SERVICIO_AGENCIA', 'SERVICIO_CLIENTE', 'SERVICIO_COMERCIO', 'SERVICIO_PAGO_QR'
    FC, APIF, OC, APIO, GQR = 'FRANKFURTER_CLIENT', 'API_FRANKFURTER', 'OSRM_CLIENT', 'API_OSRM', 'GENERADOR_QR'
    LV, LC, MV = 'LOGIN_VISTA', 'LOGIN_CONTROLADOR', 'MENU_VISTA'
    CV, CC = 'CUENTA_VISTA', 'CUENTA_CONTROLADOR'
    TV, TC = 'TRANSACCION_VISTA', 'TRANSACCION_CONTROLADOR'
    NV, NC = 'CONVERSION_VISTA', 'CONVERSION_CONTROLADOR'
    AV, AC = 'AGENCIA_VISTA', 'AGENCIA_CONTROLADOR'
    KV, KC = 'CLIENTES_VISTA', 'CLIENTES_CONTROLADOR'
    EV, EC = 'COMERCIO_VISTA', 'COMERCIO_CONTROLADOR'
    QV, QC = 'COBRO_QR_VISTA', 'COBRO_QR_CONTROLADOR'
    PV, PC = 'PAGO_QR_VISTA', 'PAGO_QR_CONTROLADOR'
    ORDEN = [LV, MV, CV, TV, NV, AV, KV, EV, QV, PV, LC, CC, TC, NC, AC, KC, EC, QC, PC, CLI, FIL, GT,
             AUW, CUW, TRW, COW, AGW, CLW, CMW, CBW, PGW, SA, SC, ST, SCO, SAG, SCL, SCM, SPQ, AUT, SV, GQR,
             CTX, BD, FC, APIF, OC, APIO]
    ORDEN = list(dict.fromkeys(ORDEN))

    def cap(op):
        return op[0].upper() + op[1:]

    def servicio(op):
        """iniciarSesion(a, b) → IniciarSesion(sesion, a, b): el núcleo recibe la Sesion que dejó el inspector."""
        nombre, args = op.split('(', 1)
        return f'{cap(nombre)}(sesion' + (', ' + args if args != ')' else ')')

    def asinc(op):
        nombre, args = op.split('(', 1)
        return f'{cap(nombre)}Async({args}'

    def peticion(fachada, op, http, corta=False):
        """Operación protegida (ECUD24): el token llega en la cabecera SOAP <token> (IDispatchMessageInspector de
        CoreWCF) o en Authorization: Bearer (filtro de acción de Web API) y lo valida GestorToken."""
        if soap:
            r = [(CLI, FIL, f'{op} con cabecera SOAP <token>')]
            if not corta:
                r += [(FIL, FIL, 'AfterReceiveRequest(): lee <token> de la cabecera SOAP')]
        else:
            r = [(CLI, FIL, f'{http} (Authorization: Bearer)')]
            if not corta:
                r += [(FIL, FIL, 'OnActionExecutionAsync(): lee Authorization: Bearer')]
        r += [(FIL, GT, 'Validar(token)')]
        if not corta:
            r += [(GT, GT, 'Vigente(token): existe y no pasaron 30 min; renueva el último acceso')]
        r += [(GT, FIL, 'Sesion (usuario, rol, cliente)', 'R'),
              (FIL, FIL, 'OperationContext: guarda la Sesion' if soap else 'HttpContext.Items["sesion"] = Sesion'),
              (FIL, fachada, op if soap else cap(op)),
              (fachada, fachada, 'Sesion(): lee la Sesion del contexto')]
        return r

    def exigir(serv, roles):
        return [(serv, AUT, f'Exigir(sesion, {roles})'), (AUT, serv, 'rol permitido', 'R')]

    def llamar(actor, vista, ctrl, ingreso, op):
        return [(actor, vista, ingreso), (vista, ctrl, asinc(op)), (ctrl, CLI, asinc(op))]

    def ok(fachada, mapeo, modelo, ctrl, vista, actor, final, extra_cli=None, extra_ctrl=None):
        r = [(fachada, fachada, mapeo),
             (fachada, CLI, 'RespuestaDto (OK-000)' if soap else 'HTTP 200 JSON RespuestaDto (OK-000)', 'R')]
        if extra_cli:
            r.append((CLI, CLI, extra_cli))
        r.append((CLI, ctrl, modelo, 'R'))
        if extra_ctrl:
            r.append((ctrl, ctrl, extra_ctrl))
        return r + [(ctrl, vista, modelo, 'R'), (vista, actor, final, 'R')]

    def falla(cadena, cod, ctrl, vista, actor, motivo, rollback=None):
        """La excepción sube por `cadena` (de quien la lanza hasta la fachada) y vuelve al cliente como
        FaultException<ErrorServicio> o como JSON con el estado HTTP de la tabla de códigos (ECUD28-36)."""
        r = [(cadena[0], cadena[0], f'{motivo}: throw new ExcepcionServicio({cod})')]
        for a, b in zip(cadena, cadena[1:]):
            if rollback and a == rollback:
                r += [(a, CTX, 'RollbackAsync(): revierte la transacción'),
                      (CTX, BD, 'ROLLBACK TRANSACTION: libera los bloqueos')]
            r.append((a, b, f'ExcepcionServicio {cod}', 'R'))
        fachada = cadena[-1]
        r.append((fachada, CLI, f'FaultException<ErrorServicio> ({cod})' if soap else
                  f'HTTP {HTTP[cod]} JSON ErrorServicio ({cod}) vía FiltroExcepciones', 'R'))
        return r + [(CLI, ctrl, f'error {cod} (ErrorServicioModelo)', 'R'), (ctrl, vista, f'error {cod}', 'R'),
                    (vista, actor, f'muestra "{MENSAJE[cod]}"', 'R')]

    def consulta(serv, linq, sql, filas, devuelve):
        return [(serv, CTX, linq), (CTX, BD, sql), (BD, CTX, filas, 'R'), (CTX, serv, devuelve, 'R')]

    def guardar(serv, sql, filas='filas afectadas'):
        return [(serv, CTX, 'SaveChangesAsync()'), (CTX, BD, sql), (BD, CTX, filas, 'R'), (CTX, serv, 'cambios guardados', 'R')]

    def tx(serv):
        return [(serv, CTX, 'BeginTransactionAsync(Serializable)'),
                (CTX, BD, 'SET TRANSACTION ISOLATION LEVEL SERIALIZABLE; BEGIN TRANSACTION')]

    def commit(serv, nota='libera los bloqueos'):
        return [(serv, CTX, 'CommitAsync()'), (CTX, BD, f'COMMIT TRANSACTION: {nota}')]

    def bloqueo(serv, c):
        return consulta(serv, f'Cuentas.FromSql(… WITH (UPDLOCK, ROWLOCK) … {{{c}}})',
                        'SELECT * FROM cuenta WITH (UPDLOCK, ROWLOCK) WHERE chr_cuencodigo = @p0',
                        'fila bloqueada', 'Cuenta (rastreada)')

    PROPIA = [(AUT, CTX, 'Cuentas.AnyAsync(c => c.Codigo == cuenta && c.Cliente == sesion.Cliente) (solo cliente)'),
              (CTX, BD, 'SELECT CASE WHEN EXISTS (SELECT 1 FROM cuenta WHERE chr_cuencodigo = @p0 AND chr_cliecodigo = @p1)')]

    D = {}
    # ---------------------------------------------------------------- RF-01 y RF-02
    inicio_login = [
        ('TODOS', LV, 'elige Empleado o Cliente, escribe usuario y clave'),
        (LV, LC, 'IniciarSesionAsync(LoginModelo)'), (LC, CLI, 'IniciarSesionAsync(tipo, usuario, clave)'),
        (CLI, AUW, 'iniciarSesion(tipo, usuario, clave, equipo) (sin token)' if soap else
         'POST /api/autenticacion/login {tipo, usuario, clave, equipo}'),
        (AUW, SA, 'IniciarSesion(tipo, usuario, clave, ip, equipo)'),
        (SA, SA, 'datos no vacíos y tipo EMPLEADO o CLIENTE (DATA-001)')] + consulta(
        SA, 'UsuarioClientes.Include(u => u.Cliente).FirstOrDefaultAsync(u => u.Usuario == usuario)',
        'SELECT … FROM usuario_cliente JOIN cliente WHERE usuario = @p0', 'fila del usuario',
        'UsuarioCliente (o null)') + [
        (SA, SA, 'no está bloqueado por 5 fallos (AUTH-004)')]
    D[1] = ('TODOS', inicio_login + [
        (SA, SA, 'BCrypt.Verify(clave, hash) y estado ACTIVO (AUTH-002); reinicia los fallos'),
        (SA, SA, 'el empleado, en cambio: usuario con SHA-256, rol = usuario.rol e INSERT en logsession'),
        (SA, CTX, 'usuarioCliente.UltimoAcceso = ahora')] + guardar(
        SA, 'UPDATE usuario_cliente SET ultimo_acceso = @p0, intentos = 0', '1 fila') + [
        (SA, GT, 'Generar(sesion con rol)'), (GT, GT, 'token aleatorio; vence tras 30 min sin uso'),
        (GT, SA, 'TokenEmitido(token, expiraEn)', 'R'), (SA, AUW, 'SesionIniciada(token, rol, datos)', 'R')] + ok(
        AUW, 'Mapeador.DeSesion(iniciada)', 'SesionModelo (token, rol, nombre)', LC, LV, 'TODOS',
        'muestra el menú de su rol', extra_cli='guarda el token (la web, en su cookie de autenticación)'))
    D[2] = ('TODOS', [
        ('TODOS', MV, 'elige Cerrar sesión'), (MV, LC, 'CerrarSesionAsync()'), (LC, CLI, 'CerrarSesionAsync()'),
        (CLI, AUW, 'cerrarSesion() con cabecera SOAP <token>' if soap else
         'POST /api/autenticacion/cerrar-sesion (Authorization: Bearer)'),
        (AUW, SA, 'CerrarSesion(token)'), (SA, GT, 'Invalidar(token)'),
        (GT, GT, 'Vigente(token) (AUTH-003) y lo quita de las sesiones activas'), (GT, SA, 'Sesion', 'R'),
        (SA, SA, 'solo el empleado registra la salida en logsession')] + consulta(
        SA, 'LogSessions.FindAsync(logId)', 'SELECT … FROM logsession WHERE int_logid = @p0', 'fila', 'LogSession') + [
        (SA, CTX, 'log.Salida = ahora')] + guardar(SA, 'UPDATE logsession SET dtt_logsalida = @p0', '1 fila') + [
        (SA, AUW, 'sesión cerrada', 'R')] + ok(
        AUW, 'Mapeador.DeCierreSesion()', 'sesión cerrada', LC, MV, 'TODOS', 'muestra el inicio de sesión',
        extra_cli='borra el token (la web cierra la cookie)'))

    # ---------------------------------------------------------------- RF-03, RF-04 y RF-08
    def cuenta_inicio(actor, op, http):
        return llamar(actor, CV, CC, 'escribe o elige el número de cuenta', op) + peticion(CUW, op, http) + [
            (CUW, SC, servicio(op))] + exigir(SC, 'ADMINISTRADOR, CAJERO, CLIENTE') + [
            (SC, SV, 'ValidarCuenta(cuenta)'), (SV, SC, 'código de 8 dígitos (DATA-001)', 'R'),
            (SC, AUT, 'ExigirCuentaPropia(sesion, cuenta)')] + PROPIA
    D[3] = ('TODOS', cuenta_inicio('TODOS', 'consultarCuenta(cuenta)', 'GET /api/cuentas/{cuenta}') + [
        (BD, CTX, 'true', 'R'), (CTX, AUT, 'true', 'R'), (AUT, SC, 'cuenta propia', 'R')] + consulta(
        SC, 'Cuentas.AsNoTracking().Include(Moneda, Cliente, Sucursal).FirstOrDefaultAsync(…)',
        'SELECT … FROM cuenta JOIN moneda, cliente, sucursal WHERE chr_cuencodigo = @p0',
        'fila de la cuenta', 'Cuenta (null: CTA-001)') + [(SC, CUW, 'Cuenta', 'R')] + ok(
        CUW, 'Mapeador.DeCuenta(cuenta)', 'CuentaModelo', CC, CV, 'TODOS',
        'muestra titular, moneda, saldo, estado y sucursal'))
    D[4] = ('TODOS', cuenta_inicio(
        'TODOS', 'consultarMovimientos(cuenta)', 'GET /api/cuentas/{cuenta}/movimientos') + [
        (BD, CTX, 'true', 'R'), (CTX, AUT, 'true', 'R'), (AUT, SC, 'cuenta propia', 'R')] + consulta(
        SC, 'Cuentas.AnyAsync(c => c.Codigo == cuenta)', 'SELECT CASE WHEN EXISTS (… cuenta …)', 'true',
        'existe (si no: CTA-001)') + consulta(
        SC, 'Movimientos.Include(Tipo).Where(m => m.Cuenta == cuenta).OrderByDescending(m => m.Numero)',
        'SELECT … FROM movimiento JOIN tipomovimiento WHERE chr_cuencodigo = @p0 ORDER BY int_movinumero DESC',
        'filas de movimientos', 'List<Movimiento>') + [(SC, CUW, 'List<Movimiento>', 'R')] + ok(
        CUW, 'Mapeador.DeMovimientos(movimientos)', 'List<MovimientoModelo>', CC, CV, 'TODOS',
        'muestra los movimientos (011 y 012 incluidos) con signo y color'))
    D[8] = ('CLIENTE', llamar('CLIENTE', CV, CC, 'abre Mis cuentas', 'listarMisCuentas()') +
            peticion(CUW, 'listarMisCuentas()', 'GET /api/cuentas/mias') + [
        (CUW, SC, 'ListarMisCuentas(sesion)')] + exigir(SC, 'CLIENTE') + consulta(
        SC, 'Cuentas.AsNoTracking().Include(Moneda).Where(c => c.Cliente == sesion.Cliente)',
        'SELECT … FROM cuenta JOIN moneda WHERE chr_cliecodigo = @p0', 'filas de las cuentas', 'List<Cuenta>') + [
        (SC, SC, 'GroupBy(moneda): suma los saldos de las cuentas ACTIVAS'),
        (SC, CUW, 'MisCuentas(cuentas, totales)', 'R')] + ok(
        CUW, 'Mapeador.DeMisCuentas(misCuentas)', 'MisCuentasModelo', CC, CV, 'CLIENTE',
        'muestra sus cuentas y el total por moneda'))

    # ---------------------------------------------------------------- RF-05, RF-06 y RF-07 (ECUD26)
    def tr_inicio(actor, ingreso, op, http, roles):
        return llamar(actor, TV, TC, ingreso, op) + peticion(TRW, op, http) + [(TRW, ST, servicio(op))] + exigir(ST, roles)

    def mov(cuenta, tipo, signo):
        return [(ST, ST, f'{cuenta}.Saldo {signo}= importe; {cuenta}.ContadorMov++'),
                (ST, CTX, f'Movimientos.Add(new Movimiento({cuenta}, empleado, {tipo}, importe))')] + guardar(
            ST, 'UPDATE cuenta SET dec_cuensaldo, int_cuencontmov; INSERT INTO movimiento', '2 filas')

    D[5] = ('CAJERO', tr_inicio('CAJERO', 'escribe la cuenta y el importe y confirma', 'depositar(cuenta, importe)',
                                'POST /api/transacciones/depositos', 'CAJERO') + [
        (ST, SV, 'ValidarCuenta(cuenta) y ValidarImporte(importe)'), (SV, ST, 'datos válidos (DATA-001, MOV-001)', 'R')] +
        tx(ST) + bloqueo(ST, 'cuenta') + [(ST, ST, 'cuenta ACTIVA (CTA-002)')] + mov('cuenta', '003', '+') +
        commit(ST, 'libera el bloqueo') + [(ST, TRW, 'ResultadoTransaccion(nuevoSaldo, numero)', 'R')] + ok(
        TRW, 'Mapeador.DeDeposito(resultado)', 'ResultadoTransaccionModelo', TC, TV, 'CAJERO',
        'muestra el nuevo saldo y el número de movimiento'))
    D[6] = ('CAJERO', tr_inicio('CAJERO', 'escribe la cuenta y el importe y confirma', 'retirar(cuenta, importe)',
                                'POST /api/transacciones/retiros', 'CAJERO') + [
        (ST, SV, 'ValidarCuenta(cuenta) y ValidarImporte(importe)'), (SV, ST, 'datos válidos (DATA-001, MOV-001)', 'R')] +
        tx(ST) + bloqueo(ST, 'cuenta') + [(ST, ST, 'cuenta ACTIVA (CTA-002) y saldo ≥ importe (MOV-002)')] +
        mov('cuenta', '004', '-') + commit(ST, 'libera el bloqueo') + [
        (ST, TRW, 'ResultadoTransaccion(nuevoSaldo, numero)', 'R')] + ok(
        TRW, 'Mapeador.DeRetiro(resultado)', 'ResultadoTransaccionModelo', TC, TV, 'CAJERO',
        'muestra el nuevo saldo y el número de movimiento'))

    def tr_transferir(actor):
        return tr_inicio(actor, 'indica origen, destino e importe y confirma',
                         'transferir(cuentaOrigen, cuentaDestino, importe)', 'POST /api/transacciones/transferencias',
                         'CAJERO, CLIENTE') + [
            (ST, SV, 'ValidarCuenta(origen), ValidarCuenta(destino) y ValidarImporte(importe)'),
            (SV, ST, 'datos válidos', 'R'), (ST, ST, 'origen ≠ destino (MOV-003)'),
            (ST, AUT, 'ExigirCuentaPropia(sesion, origen) (solo cliente)'), (AUT, ST, 'cuenta propia (CTA-001)', 'R')] + \
            tx(ST) + [(ST, ST, 'bloquea primero la cuenta de código menor (evita interbloqueos)')] + \
            bloqueo(ST, 'primera') + bloqueo(ST, 'segunda')
    D[7] = ('CAJERO_CLIENTE', tr_transferir('CAJERO_CLIENTE') + [
        (ST, ST, 'ambas ACTIVA (CTA-002), misma moneda (MOV-004), saldo suficiente (MOV-002)'),
        (ST, ST, 'origen.Saldo -= importe; destino.Saldo += importe; contadores + 1'),
        (ST, CTX, 'Movimientos.AddRange(salida 009 en origen, ingreso 008 en destino; empleado o 9999)')] + guardar(
        ST, 'UPDATE cuenta (2 filas); INSERT INTO movimiento (2 filas)', '4 filas') + commit(
        ST, 'libera los dos bloqueos') + [
        (ST, TRW, 'ResultadoTransaccion(saldoOrigen, numeroOrigen, numeroDestino)', 'R')] + ok(
        TRW, 'Mapeador.DeTransferencia(resultado)', 'ResultadoTransaccionModelo', TC, TV, 'CAJERO_CLIENTE',
        'muestra el nuevo saldo de la cuenta de origen'))

    # ---------------------------------------------------------------- RF-09 y RF-10 (Frankfurter, ECUD27)
    GET_TASA = 'GET api.frankfurter.dev/v2/rate/{origen}/{destino} (HttpClient, 10 s y 15 s)'

    def conv_inicio(actor, ingreso, op, http, roles):
        return llamar(actor, NV, NC, ingreso, op) + peticion(COW, op, http) + [
            (COW, SCO, servicio(op))] + exigir(SCO, roles)
    op_conv = 'convertir(importe, monedaOrigen, monedaDestino)'
    http_conv = 'GET /api/conversion?importe=&origen=&destino='

    def tasa(origen):
        return [(SCO, FC, f'ObtenerTasaAsync({origen}, destino)'),
                (FC, FC, 'IMemoryCache.TryGetValue(par): no está en la caché de 30 min'), (FC, APIF, GET_TASA),
                (APIF, FC, 'HTTP 200 JSON {rate, date}', 'R'), (FC, FC, 'IMemoryCache.Set(par, tasa, 30 min)'),
                (FC, SCO, 'TasaCambio(tasa, fecha, proveedor)', 'R')]
    D[9] = ('TODOS', conv_inicio('TODOS', 'escribe el importe y elige las dos monedas', op_conv, http_conv,
                                 'ADMINISTRADOR, CAJERO, CLIENTE') + [
        (SCO, SV, 'ValidarImporte(importe) y ValidarMoneda(origen, destino)'),
        (SV, SCO, 'importe válido (MOV-001) y monedas ISO 4217 (CNV-001)', 'R'),
        (SCO, SCO, 'si las monedas son iguales devuelve el mismo importe')] + tasa('origen') + [
        (SCO, SCO, 'Math.Round(importe × tasa, 2, MidpointRounding.AwayFromZero)'),
        (SCO, COW, 'ResultadoConversion', 'R')] + ok(
        COW, 'Mapeador.DeConversion(resultado)', 'ConversionModelo', NC, NV, 'TODOS',
        'muestra el importe convertido, la tasa y su fecha'))
    D[10] = ('CLIENTE', conv_inicio('CLIENTE', 'elige la moneda de destino', 'convertirSaldos(monedaDestino)',
                                    'GET /api/conversion/saldos?destino=', 'CLIENTE') + [
        (SCO, SV, 'ValidarMoneda(destino)'), (SV, SCO, 'moneda ISO 4217 (CNV-001)', 'R')] + consulta(
        SCO, 'Cuentas.AsNoTracking().Include(Moneda).Where(c => c.Cliente == sesion.Cliente)',
        'SELECT … FROM cuenta JOIN moneda WHERE chr_cliecodigo = @p0', 'filas de las cuentas', 'List<Cuenta>') + [
        (SCO, SCO, 'por cada moneda distinta de la de destino:')] + tasa('moneda') + [
        (SCO, SCO, 'saldo × tasa y total; si una tasa falla, saldo sin convertir y aviso (EXT-001)'),
        (SCO, COW, 'SaldosConvertidos(saldos, total, advertencia)', 'R')] + ok(
        COW, 'Mapeador.DeSaldosConvertidos(saldos)', 'SaldosConvertidosModelo', NC, NV, 'CLIENTE',
        'muestra cada saldo convertido y el total'))

    # ---------------------------------------------------------------- RF-11, RF-12 y RF-13 (OSRM, ECUD27)
    AGENCIAS = consulta(SAG, 'Agencias.AsNoTracking().Where(a => a.Estado == "ACTIVA").OrderBy(a => a.Nombre)',
                        "SELECT … FROM agencias WHERE estado = 'ACTIVA' ORDER BY nombre", 'filas de las agencias',
                        'List<Agencia>')
    TODOS_ROLES = 'ADMINISTRADOR, CAJERO, CLIENTE'
    D[11] = ('TODOS', llamar('TODOS', AV, AC, 'abre Agencias', 'listarAgencias()') +
             peticion(AGW, 'listarAgencias()', 'GET /api/agencias') + [(AGW, SAG, 'ListarAgencias(sesion)')] +
             exigir(SAG, TODOS_ROLES) + AGENCIAS + [
        (SAG, SAG, 'descarta las de coordenadas inválidas (ILogger.LogWarning, sin datos del usuario)'),
        (SAG, AGW, 'List<Agencia>', 'R')] + ok(
        AGW, 'Mapeador.DeAgencias(agencias)', 'List<AgenciaModelo>', AC, AV, 'TODOS',
        'muestra la tabla y los marcadores en el mapa (Leaflet + OSM)'))
    op_ruta = 'calcularRuta(codigoAgencia, latitud, longitud)'

    def ruta_inicio(actor):
        return llamar(actor, AV, AC, 'elige una agencia e indica su ubicación (GPS, navegador o a mano)', op_ruta) + \
            peticion(AGW, op_ruta, 'GET /api/agencias/{codigo}/ruta?lat=&lon=') + [
            (AGW, SAG, servicio(op_ruta))] + exigir(SAG, TODOS_ROLES) + [
            (SAG, SV, 'ValidarCoordenadas(latitud, longitud)'), (SV, SAG, 'dentro de rango (DATA-001)', 'R')] + \
            consulta(SAG, 'Agencias.AsNoTracking().FirstOrDefaultAsync(a => a.Codigo == codigo)',
                     'SELECT … FROM agencias WHERE codigo = @p0', 'fila de la agencia', 'Agencia') + [
            (SAG, SAG, 'agencia ACTIVA y con coordenadas (AGE-001)'),
            (SAG, OC, 'RutaAsync(origen, agencia)'),
            (OC, APIO, 'GET router.project-osrm.org/route/v1/driving/…?alternatives=true&steps=true')]
    D[12] = ('TODOS', ruta_inicio('TODOS') + [
        (APIO, OC, 'HTTP 200 JSON routes (code = Ok)', 'R'),
        (OC, OC, 'arma cada alternativa: geometría e instrucciones en español'),
        (OC, SAG, 'List<Alternativa>', 'R'), (SAG, SAG, 'marca la más rápida (duración) y la más corta (distancia)'),
        (SAG, AGW, 'Ruta', 'R')] + ok(
        AGW, 'Mapeador.DeRuta(ruta)', 'RutaModelo', AC, AV, 'TODOS',
        'dibuja la ruta con distancia, duración y pasos'))
    op_conv_ag = 'agenciaMasConveniente(latitud, longitud)'
    D[13] = ('TODOS', llamar('TODOS', AV, AC, 'elige Agencia más conveniente e indica su ubicación', op_conv_ag) +
             peticion(AGW, op_conv_ag, 'GET /api/agencias/mas-conveniente?lat=&lon=') + [
        (AGW, SAG, servicio(op_conv_ag))] + exigir(SAG, TODOS_ROLES) + [
        (SAG, SV, 'ValidarCoordenadas(latitud, longitud)'), (SV, SAG, 'dentro de rango (DATA-001)', 'R')] +
        AGENCIAS + [(SAG, SAG, 'hay al menos una agencia ACTIVA con coordenadas (AGE-001)'),
                    (SAG, OC, 'TablaAsync(origen, agencias)'),
                    (OC, APIO, 'GET router.project-osrm.org/table/v1/driving/…?sources=0&annotations=duration,distance'),
                    (APIO, OC, 'HTTP 200 JSON durations y distances', 'R'),
                    (OC, SAG, 'duración y distancia por agencia', 'R'),
                    (SAG, SAG, 'si OSRM falla: Haversine y método LINEA_RECTA con advertencia'),
                    (SAG, SAG, 'elige la de menor duración y ordena las demás'),
                    (SAG, AGW, 'Recomendacion(agencia, comparacion, metodo = OSRM)', 'R')] + ok(
        AGW, 'Mapeador.DeRecomendacion(recomendacion)', 'RecomendacionModelo', AC, AV, 'TODOS',
        'resalta la agencia recomendada y muestra la comparación'))

    # ---------------------------------------------------------------- RF-14 y RF-15 (administrador)
    op_reg = 'registrarCliente(cliente)'

    def reg_inicio():
        return llamar('ADMINISTRADOR', KV, KC, 'llena cédula, nombres, contacto, usuario y clave y confirma', op_reg) + \
            peticion(CLW, op_reg, 'POST /api/clientes {cliente, usuario, clave}') + [
            (CLW, SCL, servicio(op_reg))] + exigir(SCL, 'ADMINISTRADOR') + [
            (SCL, SV, 'ValidarCliente(cliente): cédula de 10 dígitos, correo y teléfono'),
            (SV, SCL, 'datos válidos (CLI-001)', 'R')] + consulta(
            SCL, 'Clientes.AnyAsync(cédula) y UsuarioClientes.AnyAsync(usuario)',
            'SELECT CASE WHEN EXISTS (… cliente WHERE chr_cliedni …) y (… usuario_cliente WHERE usuario …)',
            'resultados', 'existe cédula / existe usuario')
    D[14] = ('ADMINISTRADOR', reg_inicio() + [
        (SCL, SCL, 'no existen (CLI-002); genera el código del cliente'),
        (SCL, SCL, 'BCrypt.HashPassword(clave)')] + tx(SCL) + [
        (SCL, CTX, 'Clientes.Add(cliente); UsuarioClientes.Add(usuario ACTIVO)')] + guardar(
        SCL, 'INSERT INTO cliente; INSERT INTO usuario_cliente', '2 filas') + commit(SCL, 'cliente y usuario a la vez') + [
        (SCL, CLW, 'Cliente (sin la clave)', 'R')] + ok(
        CLW, 'Mapeador.DeCliente(cliente)', 'ClienteModelo', KC, KV, 'ADMINISTRADOR',
        'muestra el cliente registrado (sin cuentas)'))
    D[15] = ('ADMINISTRADOR', llamar('ADMINISTRADOR', KV, KC, 'escribe un filtro (cédula, código o nombre)',
                                     'listarClientes(filtro)') +
             peticion(CLW, 'listarClientes(filtro)', 'GET /api/clientes?filtro=') + [
        (CLW, SCL, 'ListarClientes(sesion, filtro)')] + exigir(SCL, 'ADMINISTRADOR') + consulta(
        SCL, 'Clientes.AsNoTracking().Where(c => c.Cedula/Codigo/Nombre contiene filtro)',
        'SELECT … FROM cliente WHERE chr_cliedni LIKE @p0 OR … ORDER BY apellidos', 'filas de clientes',
        'List<Cliente>') + [(SCL, CLW, 'List<Cliente>', 'R')] + ok(
        CLW, 'Mapeador.DeClientes(clientes)', 'List<ClienteModelo>', KC, KV, 'ADMINISTRADOR',
        'muestra la lista de clientes') + [
        ('ADMINISTRADOR', KV, 'elige un cliente'), (KV, KC, 'ConsultarClienteAsync(codigo)'),
        (KC, CLI, 'ConsultarClienteAsync(codigo)')] + peticion(
        CLW, 'consultarCliente(codigo)', 'GET /api/clientes/{codigo}', corta=True) + [
        (CLW, SCL, 'ConsultarCliente(sesion, codigo)')] + exigir(SCL, 'ADMINISTRADOR') + consulta(
        SCL, 'Clientes.Include(Cuentas).Include(UsuarioCliente).FirstOrDefaultAsync(…)',
        'SELECT … FROM cliente LEFT JOIN cuenta, usuario_cliente WHERE chr_cliecodigo = @p0',
        'filas del cliente', 'Cliente (null: CTA-001)') + [(SCL, CLW, 'Cliente con cuentas', 'R')] + ok(
        CLW, 'Mapeador.DeCliente(cliente)', 'ClienteModelo', KC, KV, 'ADMINISTRADOR',
        'muestra sus datos, cuentas y estado del usuario'))

    # ---------------------------------------------------------------- RF-16 y RF-17 (comercios y cobros)
    op_reg_com = 'registrarEstablecimiento(establecimiento)'
    D[16] = ('ADMINISTRADOR', llamar('ADMINISTRADOR', EV, EC, 'abre Comercios', 'listarEstablecimientos()') +
             peticion(CMW, 'listarEstablecimientos()', 'GET /api/comercios') + [
        (CMW, SCM, 'ListarEstablecimientos(sesion)')] + exigir(SCM, 'ADMINISTRADOR, CLIENTE (los suyos)') + consulta(
        SCM, 'Establecimientos.Include(CuentaReceptora).Where(admin o dueño)',
        'SELECT … FROM establecimientos JOIN cuenta ORDER BY nombre', 'filas de los comercios',
        'List<Establecimiento>') + [(SCM, CMW, 'List<Establecimiento>', 'R')] + ok(
        CMW, 'Mapeador.DeEstablecimientos(lista)', 'List<EstablecimientoModelo>', EC, EV, 'ADMINISTRADOR',
        'muestra los comercios con dueño, cuenta receptora y estado') + [
        ('ADMINISTRADOR', EV, 'llena el nuevo comercio y confirma'), (EV, EC, asinc(op_reg_com)),
        (EC, CLI, asinc(op_reg_com))] + peticion(CMW, op_reg_com, 'POST /api/comercios', corta=True) + [
        (CMW, SCM, servicio(op_reg_com))] + exigir(SCM, 'ADMINISTRADOR') + [
        (SCM, SV, 'ValidarEstablecimiento(datos)'), (SV, SCM, 'datos válidos (DATA-001)', 'R')] + consulta(
        SCM, 'Cuentas.FirstOrDefaultAsync(c => c.Codigo == cuentaReceptora)',
        'SELECT … FROM cuenta WHERE chr_cuencodigo = @p0', 'fila de la cuenta', 'Cuenta') + [
        (SCM, SCM, 'existe y es del dueño (CTA-001) y está ACTIVA (CTA-002)'),
        (SCM, CTX, 'Establecimientos.Add(establecimiento ACTIVO)')] + guardar(
        SCM, 'INSERT INTO establecimientos', '1 fila') + [(SCM, CMW, 'Establecimiento', 'R')] + ok(
        CMW, 'Mapeador.DeEstablecimiento(e)', 'EstablecimientoModelo', EC, EV, 'ADMINISTRADOR',
        'agrega el comercio a la lista (activar o desactivar usa cambiarEstadoEstablecimiento)'))
    op_cobro = 'generarCobro(idEstablecimiento, importe, concepto, minutosVigencia)'
    op_img = 'obtenerImagenCobro(tokenQR)'
    D[17] = ('DUENO', llamar('DUENO', QV, QC, 'elige su comercio, escribe importe, concepto y vigencia', op_cobro) +
             peticion(CMW, op_cobro, 'POST /api/comercios/{id}/cobros') + [
        (CMW, SCM, servicio(op_cobro))] + exigir(SCM, 'ADMINISTRADOR, CLIENTE') + [
        (SCM, SV, 'ValidarImporte(importe) y vigencia de 1 a 60 min'), (SV, SCM, 'datos válidos (MOV-001, RQ03)', 'R')] +
        consulta(SCM, 'Establecimientos.Include(CuentaReceptora.Moneda).FirstOrDefaultAsync(…)',
                 'SELECT … FROM establecimientos JOIN cuenta WHERE id_establecimiento = @p0', 'fila del comercio',
                 'Establecimiento') + [
        (SCM, AUT, 'ExigirDueno(sesion, establecimiento) (admin pasa)'), (AUT, SCM, 'es el dueño (AUTH-005)', 'R'),
        (SCM, SCM, 'comercio ACTIVO (QR-003, RQ01); moneda de la cuenta receptora'),
        (SCM, SCM, 'tokenQR = Base64Url(RandomNumberGenerator.GetBytes(32)); expira = ahora + vigencia'),
        (SCM, CTX, 'SolicitudesQr.Add(cobro PENDIENTE)')] + guardar(SCM, 'INSERT INTO solicitudes_qr', '1 fila') + [
        (SCM, SCM, 'contenido = Qr:UrlBase + /PagosQR/Resolver/ + tokenQR'),
        (SCM, CMW, 'Cobro', 'R')] + ok(
        CMW, 'Mapeador.DeCobro(cobro)', 'CobroModelo', QC, QV, 'DUENO', 'muestra el cobro PENDIENTE') + [
        (QV, QC, asinc(op_img)), (QC, CLI, asinc(op_img))] + peticion(
        CBW, op_img, 'GET /api/cobros/{tokenQR}/imagen', corta=True) + [
        (CBW, SCM, servicio(op_img))] + exigir(SCM, 'ADMINISTRADOR, CLIENTE') + consulta(
        SCM, 'SolicitudesQr.AsNoTracking().FirstOrDefaultAsync(s => s.Token == tokenQR)',
        'SELECT … FROM solicitudes_qr WHERE token = @p0', 'fila del cobro', 'SolicitudQr (null: QR-001)') + [
        (SCM, GQR, 'PngBase64(contenido)'), (GQR, GQR, 'QRCoder: QRCodeGenerator y PngByteQRCode de 300 × 300'),
        (GQR, SCM, 'PNG en base64', 'R'), (SCM, CBW, 'base64', 'R')] + ok(
        CBW, 'Mapeador.DeImagenQR(base64)', 'imagen en base64', QC, QV, 'DUENO',
        'muestra el QR con el importe y el tiempo restante (la consola guarda el .png)'))

    # ---------------------------------------------------------------- RF-18 a RF-23 (cobro y pago QR)
    op_cons = 'consultarCobro(contenido)'
    BUSCAR_COBRO = consulta(
        SPQ, 'SolicitudesQr.Include(Establecimiento.CuentaReceptora).FirstOrDefaultAsync(s => s.Token == tokenQR)',
        'SELECT … FROM solicitudes_qr JOIN establecimientos WHERE token = @p0', 'fila del cobro',
        'SolicitudQr (null: QR-001)')
    D[18] = ('CLIENTE', [('CLIENTE', PV, 'lee el QR (cámara, imagen o texto pegado)'),
                         (PV, PV, 'html5-qrcode / ZXing.Net: obtiene la URL o el token'),
                         (PV, PC, asinc(op_cons)), (PC, CLI, asinc(op_cons))] +
             peticion(CBW, op_cons, 'POST /api/cobros/consultar {contenido}') + [
        (CBW, SPQ, servicio(op_cons))] + exigir(SPQ, 'CLIENTE (RQ04)') + [
        (SPQ, SPQ, 'ExtraerToken(contenido): URL de EurekaBank o token solo (QR-001)')] + BUSCAR_COBRO + [
        (SPQ, SPQ, 'comercio ACTIVO (QR-003, RQ01)'),
        (SPQ, SPQ, 'estado calculado: EXPIRADO si la hora de la base pasó la expiración (RQ12)'),
        (SPQ, CBW, 'Cobro (PENDIENTE y vigente)', 'R')] + ok(
        CBW, 'Mapeador.DeCobro(cobro)', 'CobroModelo', PC, PV, 'CLIENTE',
        'muestra comercio, importe, moneda y vencimiento', extra_ctrl='claveIdempotencia = Guid.NewGuid()'))

    op_pago = 'pagarCobro(tokenQR, cuentaOrigen, claveIdempotencia)'

    def pago_inicio(otra_clave=False):
        r = [('CLIENTE', PV, 'elige la cuenta de origen y confirma (no envía importe)'),
             (PV, PC, asinc(op_pago)), (PC, CLI, asinc(op_pago))] + peticion(
            PGW, op_pago, 'POST /api/pagos {tokenQR, cuentaOrigen, claveIdempotencia}') + [
            (PGW, SPQ, servicio(op_pago))] + exigir(SPQ, 'CLIENTE (RQ04)') + [
            (SPQ, SV, 'ValidarCuenta(cuentaOrigen) y ValidarGuid(claveIdempotencia)'), (SV, SPQ, 'datos válidos', 'R')] + \
            tx(SPQ) + consulta(SPQ, 'PagosQr.FirstOrDefaultAsync(p => p.ClaveIdempotencia == clave)',
                               'SELECT … FROM pagos_qr WHERE clave_idempotencia = @p0', 'sin filas',
                               'null (si existe: devuelve el mismo comprobante, RN-17)') + consulta(
            SPQ, 'SolicitudesQr.FromSql(… WITH (UPDLOCK, ROWLOCK) … {tokenQR}).Include(Establecimiento)',
            'SELECT … FROM solicitudes_qr WITH (UPDLOCK, ROWLOCK) JOIN establecimientos WHERE token = @p0',
            'fila del cobro bloqueada', 'SolicitudQr (rastreada)')
        if otra_clave:
            return r
        return r + [
            (SPQ, SPQ, 'existe (QR-001), PENDIENTE (QR-004, RQ08), vigente (QR-002, RQ12), comercio ACTIVO (QR-003)'),
            (SPQ, AUT, 'ExigirCuentaPropia(sesion, cuentaOrigen)'), (AUT, SPQ, 'cuenta propia (CTA-001, RQ05)', 'R'),
            (SPQ, SPQ, 'origen ≠ cuenta del comercio (MOV-003); bloquea primero el código menor')] + \
            bloqueo(SPQ, 'primera') + bloqueo(SPQ, 'segunda') + [
            (SPQ, SPQ, 'ACTIVAS (CTA-002, RQ06), misma moneda (MOV-004), saldo ≥ cobro.Importe (MOV-002, RQ07)'),
            (SPQ, SPQ, 'origen.Saldo -= cobro.Importe; comercio.Saldo += cobro.Importe; contadores + 1'),
            (SPQ, CTX, 'Movimientos.Add(débito 011 en origen, empleado 9999)')]
    D[19] = ('CLIENTE', pago_inicio() + [
        (SPQ, CTX, 'Movimientos.Add(crédito 012 en el comercio); cobro.Estado = PAGADO'),
        (SPQ, CTX, 'PagosQr.Add(pago: referencia GUID, id_solicitud, clave, movDebito, movCredito)')] + guardar(
        SPQ, 'UPDATE cuenta (2); INSERT INTO movimiento (2); UPDATE solicitudes_qr; INSERT INTO pagos_qr',
        '6 filas') + commit(SPQ, 'débito, crédito, cobro y pago a la vez (RQ09)') + [
        (SPQ, PGW, 'Pago (comprobante)', 'R')] + ok(
        PGW, 'Mapeador.DePago(pago)', 'PagoModelo', PC, PV, 'CLIENTE',
        'muestra el comprobante (la web redirige: PRG)'))
    op_canc = 'cancelarCobro(tokenQR)'
    D[20] = ('DUENO', llamar('DUENO', QV, QC, 'elige un cobro PENDIENTE y pulsa Cancelar', op_canc) +
             peticion(CBW, op_canc, 'PUT /api/cobros/{tokenQR}/cancelar') + [
        (CBW, SCM, servicio(op_canc))] + exigir(SCM, 'ADMINISTRADOR, CLIENTE') + consulta(
        SCM, 'SolicitudesQr.Include(Establecimiento).FirstOrDefaultAsync(s => s.Token == tokenQR)',
        'SELECT … FROM solicitudes_qr JOIN establecimientos WHERE token = @p0', 'fila del cobro',
        'SolicitudQr (null: QR-001)') + [
        (SCM, AUT, 'ExigirDueno(sesion, cobro.Establecimiento) (admin pasa)'), (AUT, SCM, 'es el dueño (AUTH-005)', 'R'),
        (SCM, SCM, 'estado PENDIENTE (si no: QR-004)'), (SCM, CTX, 'cobro.Estado = CANCELADO (no se borra, RQ11)')] +
        guardar(SCM, "UPDATE solicitudes_qr SET estado = 'CANCELADO'", '1 fila') + [(SCM, CBW, 'Cobro', 'R')] + ok(
        CBW, 'Mapeador.DeCobro(cobro)', 'CobroModelo', QC, QV, 'DUENO', 'muestra el cobro CANCELADO'))
    op_comp = 'consultarComprobante(referencia)'
    D[21] = ('CLIENTE_ADMIN', llamar('CLIENTE_ADMIN', PV, PC, 'elige un pago de su historial o de sus cobros', op_comp) +
             peticion(PGW, op_comp, 'GET /api/pagos/{referencia}') + [
        (PGW, SPQ, servicio(op_comp))] + exigir(SPQ, 'CLIENTE, ADMINISTRADOR') + [
        (SPQ, SV, 'ValidarGuid(referencia)'), (SV, SPQ, 'formato válido (DATA-001)', 'R')] + consulta(
        SPQ, 'PagosQr.AsNoTracking().Include(Solicitud.Establecimiento).FirstOrDefaultAsync(…)',
        'SELECT … FROM pagos_qr JOIN solicitudes_qr, establecimientos WHERE referencia = @p0', 'fila del pago',
        'PagoQr (null: CTA-001)') + [
        (SPQ, SPQ, 'pagador, dueño del comercio o administrador (si no: CTA-001, RN-18)'),
        (SPQ, SPQ, 'enmascara la cuenta de origen (****0002)'), (SPQ, PGW, 'Pago', 'R')] + ok(
        PGW, 'Mapeador.DePago(pago)', 'PagoModelo', PC, PV, 'CLIENTE_ADMIN', 'muestra o imprime el comprobante'))
    D[22] = ('CLIENTE', llamar('CLIENTE', PV, PC, 'abre Historial de pagos', 'historialPagos()') +
             peticion(PGW, 'historialPagos()', 'GET /api/pagos') + [
        (PGW, SPQ, 'HistorialPagos(sesion)')] + exigir(SPQ, 'CLIENTE') + consulta(
        SPQ, 'PagosQr.AsNoTracking().Where(p => p.Cliente == sesion.Cliente).OrderByDescending(p => p.Fecha)',
        'SELECT … FROM pagos_qr JOIN establecimientos WHERE codigo_cliente = @p0 ORDER BY fecha_pago DESC',
        'filas de los pagos', 'List<PagoQr>') + [(SPQ, PGW, 'List<Pago>', 'R')] + ok(
        PGW, 'Mapeador.DeHistorial(pagos)', 'List<PagoModelo>', PC, PV, 'CLIENTE',
        'muestra sus pagos del más reciente al más antiguo'))
    op_rec = 'cobrosRecibidos(idEstablecimiento)'
    D[23] = ('DUENO', llamar('DUENO', QV, QC, 'abre Cobros del comercio (opcionalmente uno)', op_rec) +
             peticion(CBW, op_rec, 'GET /api/cobros?comercio=') + [
        (CBW, SCM, servicio(op_rec))] + exigir(SCM, 'ADMINISTRADOR, CLIENTE') + [
        (SCM, SCM, 'cliente: solo sus comercios (sin comercio o ajeno: AUTH-005); admin: todos o el indicado')] +
        consulta(SCM, 'SolicitudesQr.AsNoTracking().Include(Establecimiento, Pago).Where(comercios)',
                 'SELECT … FROM solicitudes_qr JOIN establecimientos LEFT JOIN pagos_qr WHERE id_establecimiento IN (…)',
                 'filas de cobros y pagos', 'List<SolicitudQr>') + [
        (SCM, SCM, 'calcula EXPIRADO, suma los pagos COMPLETADO y enmascara las cuentas'),
        (SCM, CBW, 'ResumenCobros(cantidad, total, cobros, pagos)', 'R')] + ok(
        CBW, 'Mapeador.DeCobros(resumen)', 'CobrosModelo', QC, QV, 'DUENO',
        'muestra el total, los cobros y los pagos recibidos'))

    # ---------------------------------------------------------------- errores (casos extendidos ECUD28-36)
    D[28] = ('TODOS', inicio_login + [
        (SA, SA, 'BCrypt.Verify no coincide (o SHA-256 distinto para el empleado)'),
        (SA, CTX, 'usuarioCliente.Intentos++; al 5.º fallo seguido BloqueadoHasta = ahora + 5 min')] + guardar(
        SA, 'UPDATE usuario_cliente SET intentos, bloqueado_hasta', '1 fila') +
        falla([SA, AUW], 'AUTH-001', LC, LV, 'TODOS', 'credenciales no válidas (no dice cuál dato falló)'))
    D[29] = ('CLIENTE', llamar('CLIENTE', TV, TC, 'intenta un depósito con una petición manipulada',
                               'depositar(cuenta, importe)') + peticion(
        TRW, 'depositar(cuenta, importe)', 'POST /api/transacciones/depositos') + [
        (TRW, ST, 'Depositar(sesion, cuenta, importe)'), (ST, AUT, 'Exigir(sesion, CAJERO)')] +
        falla([AUT, ST, TRW], 'AUTH-005', TC, TV, 'CLIENTE', 'el rol CLIENTE no está entre los permitidos'))
    D[30] = ('CLIENTE', cuenta_inicio('CLIENTE', 'consultarCuenta(cuenta)', 'GET /api/cuentas/{cuenta}') + [
        (BD, CTX, 'false', 'R'), (CTX, AUT, 'false', 'R')] +
        falla([AUT, SC, CUW], 'CTA-001', CC, CV, 'CLIENTE', 'la cuenta no es suya (igual que si no existiera)'))
    D[31] = ('CAJERO', tr_inicio('CAJERO', 'escribe la cuenta y el importe y confirma', 'retirar(cuenta, importe)',
                                 'POST /api/transacciones/retiros', 'CAJERO') + [
        (ST, SV, 'ValidarCuenta(cuenta) y ValidarImporte(importe)'), (SV, ST, 'datos válidos', 'R')] +
        tx(ST) + bloqueo(ST, 'cuenta') + [(ST, ST, 'cuenta ACTIVA; compara saldo e importe')] +
        falla([ST, TRW], 'MOV-002', TC, TV, 'CAJERO', 'saldo < importe', rollback=ST))
    D[32] = ('CAJERO_CLIENTE', tr_transferir('CAJERO_CLIENTE') + [(ST, ST, 'ambas ACTIVA; compara las monedas')] +
             falla([ST, TRW], 'MOV-004', TC, TV, 'CAJERO_CLIENTE', 'las cuentas tienen monedas distintas',
                   rollback=ST))
    D[33] = ('CLIENTE', pago_inicio(otra_clave=True) + [
        (SPQ, SPQ, 'el cobro existe y está PAGADO por otro intento (otra clave)')] +
        falla([SPQ, PGW], 'QR-004', PC, PV, 'CLIENTE', 'el cobro ya fue pagado o cancelado (RQ08)', rollback=SPQ))
    D[34] = ('ADMINISTRADOR', reg_inicio() +
             falla([SCL, CLW], 'CLI-002', KC, KV, 'ADMINISTRADOR', 'ya existe un cliente con esa cédula'))
    D[35] = ('TODOS', ruta_inicio('TODOS') + [
        (OC, OC, 'sin respuesta en 15 s: TaskCanceledException (o HTTP 429/5xx)'),
        (OC, SAG, 'ExcepcionServicio EXT-002', 'R')] +
        falla([SAG, AGW], 'EXT-002', AC, AV, 'TODOS', 'no hay ruta que mostrar; el mapa y las agencias siguen'))
    D[36] = ('CLIENTE', pago_inicio() + [
        (SPQ, CTX, 'Movimientos.Add(crédito 012); cobro.Estado = PAGADO; PagosQr.Add(pago)'),
        (SPQ, CTX, 'SaveChangesAsync()'), (CTX, BD, 'UPDATE cuenta; INSERT INTO movimiento; …'),
        (BD, CTX, 'SqlException: se perdió la conexión con RDS', 'R'), (CTX, SPQ, 'DbUpdateException', 'R'),
        (SPQ, SPQ, 'ILogger.LogError(…): registra el error en el log del servidor')] +
        falla([SPQ, PGW], 'SYS-001', PC, PV, 'CLIENTE', 'no se pudo guardar el pago', rollback=SPQ) + [
        ('CLIENTE', PV, 'reintenta: la misma clave evita un cobro doble')])

    salida = {}
    for n, (actor, mensajes) in D.items():
        usados = {x for m in mensajes for x in m[:2]} - {actor}
        partes = sorted(usados, key=ORDEN.index)
        salida[n] = (actor, partes, mensajes)
    return salida


def main():
    for clave, e in (('TG22', 'SOAP'), ('TG24', 'REST')):
        carpeta = AQUI / 'specs' / 'secuencia' / clave
        carpeta.mkdir(parents=True, exist_ok=True)
        for f in carpeta.glob('DS_*.txt'):
            f.unlink()
        nombres = {int(c['id'][4:]): c['nombre'] for c in casos(e) if c['id'][4:].isdigit()}
        D = generar(e)
        for n, (actor, partes, mensajes) in sorted(D.items()):
            nombre = diagrama(f'ECUD{n}', nombres[n]).replace('CU_', 'DS_', 1)
            titulo = f'DS{n}: {nombres[n]}' + (f' ({TITULO[n]})' if n in TITULO else '')
            (carpeta / f'{nombre}.txt').write_text(ds_java.spec(titulo, [actor] + partes, mensajes), encoding='utf8')
        print(len(D), 'specs en', carpeta)


if __name__ == '__main__':
    main()
