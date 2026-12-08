"""Genera specs/secuencia/TG21 y TG23 (diagramas de secuencia de EurekaBank v2 con la BDD en la nube) para ds_detalle.vbs.

Fuente:
- Los nombres de archivo salen del ECUD de TG.2 (uml_tg2/ecud_tg2.py) con CU_ cambiado por DS_, igual que en casos de uso
  y actividad. Hay uno por cada caso principal (ECUD1–19, un RF cada uno) y uno por cada caso extendido de error
  (ECUD24–31). Los casos de nube (RC) no tienen secuencia porque no pasan por el servidor Java.
- Las líneas de vida y los mensajes siguen el código real del servidor de la Persona 2 (rama eureka2-servidor-consola):
  AutenticacionWS/CuentaWS/… → ServicioX → ServicioAutorizacion / ServicioValidacion → XDao → MySQL 8.4 en RDS, y
  FrankfurterClient, OsrmClient y GeneradorQR en integracion/. Del lado del cliente se usan las clases que comparten
  la consola y el escritorio (XVista, XControlador y ClienteWSEureka o ClienteRESTEureka).
- En REST (TG23), el núcleo es el mismo (la regla del README es que solo cambie `controladores`). Las fachadas son
  recursos JAX-RS con el filtro @Protegido (ManejadorAutenticacion) y MapeadorExcepciones, como en TG.1.3.
- Los códigos de error y su estado HTTP salen de ers_tg2.CODIGOS, la misma tabla del ERS.

RF-16 (pago QR): DS_16 muestra los bloqueos FOR UPDATE en orden y el commit; DS_31 muestra la falla después del débito
y el rollback.

Mensajes: (origen, destino, texto) es una llamada; con 'R' al final es un retorno; origen = destino es reflexivo.
uso: generar_specs_ds_tg2.py"""
import os
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI.parent / 'uml_tg2'))
from ecud_tg2 import casos, diagrama  # noqa: E402
from ers_tg2 import CODIGOS  # noqa: E402

HTTP = {c[0]: c[2] for c in CODIGOS}
MENSAJE = {c[0]: c[1].rstrip('.') for c in CODIGOS}

SEP = 19000; X0 = -31000; Y0 = 31000; PASO = 3600; PASO_REF = 4400
ACTORES = {'CAJERO': 'Cajero', 'CLIENTE': 'Cliente', 'USUARIO': 'Cajero / Cliente'}
BD = 'BD_EUREKABANK_RDS'


def spec(titulo, partes, mensajes):
    out = ['# ' + titulo]; x = {}; ancho = {}
    assert len(set(partes)) == len(partes), titulo
    for i, p in enumerate(partes):
        x[p] = X0 + i * SEP
        if p in ACTORES:
            out.append(f'PART|{p}|{ACTORES[p]}|ACTOR|{x[p]}')
        else:
            ancho[p] = max(7000, 560 * len(p) + 1500)
            out.append(f'PART|{p}|{p}|OBJ|{x[p]}|{ancho[p]}|{i - 1}')
    usados = set()
    yy = Y0
    for m in mensajes:
        o, d, t = m[:3]; f = m[3] if len(m) > 3 else 'C'
        assert o in x and d in x, (titulo, o, d, t)
        assert '|' not in t, (titulo, t)
        usados |= {o, d}
        out.append(f'MSG|{o}|{d}|{t}|{f}|{yy}')
        yy -= PASO_REF if o == d else PASO
    assert usados == set(partes), (titulo, set(partes) - usados)
    p1 = partes[1]; ult = partes[-1]
    out.append(f'MARCO|{x[p1] - ancho[p1] // 2 - 3000}|40622|{x[ult] + 26000}|{yy - 4000}')
    return '\n'.join(out) + '\n'


def generar(e):
    soap = e == 'SOAP'
    CLI = 'CLIENTE_WS_EUREKA' if soap else 'CLIENTE_REST_EUREKA'
    FIL = 'MANEJADOR_AUTENTICACION'; GT = 'GESTOR_TOKEN'
    fach = lambda n: n + ('_WS' if soap else '_RECURSO')  # noqa: E731
    AUW, CUW, TRW, COW, AGW, PQW = (fach(n) for n in
                                    ('AUTENTICACION', 'CUENTA', 'TRANSACCION', 'CONVERSION', 'AGENCIA', 'PAGO_QR'))
    SA, SC, ST, SCO = 'SERVICIO_AUTENTICACION', 'SERVICIO_CUENTA', 'SERVICIO_TRANSACCION', 'SERVICIO_CONVERSION'
    SAG, SCM, SPQ = 'SERVICIO_AGENCIA', 'SERVICIO_COMERCIO', 'SERVICIO_PAGO_QR'
    AUT, SV = 'SERVICIO_AUTORIZACION', 'SERVICIO_VALIDACION'
    UD, UCD, LSD, CD, MD = 'USUARIO_DAO', 'USUARIO_CLIENTE_DAO', 'LOG_SESION_DAO', 'CUENTA_DAO', 'MOVIMIENTO_DAO'
    AD, COD, PD = 'AGENCIA_DAO', 'COMERCIO_DAO', 'PAGO_DAO'
    FC, APIF, OC, APIO, GQR = 'FRANKFURTER_CLIENT', 'API_FRANKFURTER', 'OSRM_CLIENT', 'API_OSRM', 'GENERADOR_QR'
    LV, LC, MV = 'LOGIN_VISTA', 'LOGIN_CONTROLADOR', 'MENU_VISTA'
    CV, CC = 'CUENTA_VISTA', 'CUENTA_CONTROLADOR'
    TV, TC = 'TRANSACCION_VISTA', 'TRANSACCION_CONTROLADOR'
    NV, NC = 'CONVERSION_VISTA', 'CONVERSION_CONTROLADOR'
    AV, AC = 'AGENCIA_VISTA', 'AGENCIA_CONTROLADOR'
    PV, PC = 'PAGO_QR_VISTA', 'PAGO_QR_CONTROLADOR'

    def peticion(fachada, op, http, corta=False):
        """Operación protegida: el token llega en la cabecera SOAP <token> o en Authorization: Bearer y lo valida
        ManejadorAutenticacion (SOAPHandler o filtro @Protegido) antes de la fachada (ECUD20)."""
        if soap:
            r = [(CLI, FIL, f'{op} con cabecera SOAP <token>')]
            if not corta:
                r += [(FIL, FIL, 'handleMessage(): leerToken(cabecera SOAP)')]
        else:
            r = [(CLI, FIL, f'{http} (Authorization: Bearer)')]
            if not corta:
                r += [(FIL, FIL, 'filter(): leerToken(Authorization: Bearer)')]
        r += [(FIL, GT, 'validar(token)')]
        if not corta:
            r += [(GT, GT, 'vigente(token): existe y no venció (30 min); renueva el último acceso')]
        r += [(GT, FIL, 'Sesion (usuario, rol, cliente)', 'R'),
              (FIL, FIL, 'contexto.put("sesion", Sesion)' if soap else 'setProperty("sesion", Sesion)'),
              (FIL, fachada, op.replace('(', '(token, ', 1) if soap else op),
              (fachada, fachada, 'sesion(): lee la Sesion del contexto')]
        return r

    def exigir(serv, roles):
        return [(serv, AUT, f'exigir(sesion, {roles})'), (AUT, serv, 'rol permitido', 'R')]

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
        """La excepción sube por `cadena` (de quien la lanza hasta la fachada) y vuelve al cliente como SOAP Fault
        o como JSON con el estado HTTP de la tabla de códigos."""
        r = [(cadena[0], cadena[0], f'{motivo}: throw ExcepcionServicio({cod})')]
        for a, b in zip(cadena, cadena[1:]):
            if rollback and a == rollback:
                r.append((a, BD, 'rollback() (Transacciones.enTransaccion): revierte y libera los bloqueos'))
            r.append((a, b, f'ExcepcionServicio {cod}', 'R'))
        fachada = cadena[-1]
        r.append((fachada, CLI, f'SOAP Fault con ErrorServicio ({cod})' if soap else
                  f'HTTP {HTTP[cod]} JSON ErrorServicio ({cod}) vía MapeadorExcepciones', 'R'))
        return r + [(CLI, ctrl, f'error {cod} (ErrorServicioModelo)', 'R'), (ctrl, vista, f'error {cod}', 'R'),
                    (vista, actor, f'muestra "{MENSAJE[cod]}"', 'R')]

    def consulta(serv, dao, metodo, sql, filas, devuelve):
        return [(serv, dao, metodo), (dao, BD, sql), (BD, dao, filas, 'R'), (dao, serv, devuelve, 'R')]

    POOL = 'Transacciones.consultar: conexión del pool HikariCP (túnel SSM → RDS)'
    TX = 'Transacciones.enTransaccion: conexión del pool y setAutoCommit(false)'
    SQL_FOR_UPDATE = 'SELECT … FROM cuenta WHERE chr_cuencodigo = ? FOR UPDATE'
    PROPIA = [(AUT, CD, 'perteneceA(cn, cuenta, codigoCliente) (solo si es cliente)'),
              (CD, BD, 'SELECT COUNT(*) FROM cuenta WHERE chr_cuencodigo = ? AND chr_cliecodigo = ?')]

    D = {}
    # ---------------------------------------------------------------- RF-01 y RF-02
    inicio_login = [
        ('USUARIO', LV, 'elige Cliente, escribe usuario y clave'), (LV, LC, 'autenticar("CLIENTE", LoginModelo)'),
        (LC, CLI, 'iniciarSesion(tipo, usuario, clave)'),
        (CLI, AUW, 'iniciarSesion(tipo, usuario, clave, equipo) (sin token)' if soap else
         'POST /api/autenticacion/login {tipo, usuario, clave, equipo}'),
        (AUW, SA, 'iniciarSesion(tipo, usuario, clave, ip, equipo)'),
        (SA, SA, 'Rol.de(tipo); usuario ≤ 50 y clave ≤ 72 caracteres (DATA-001)'),
        (SA, SA, 'ConexionBD.obtenerConexion(): pool HikariCP por el túnel SSM'),
        (SA, SA, 'el usuario no está bloqueado por 5 fallos (AUTH-004)')] + consulta(
        SA, UCD, 'buscar(cn, usuario)', 'SELECT usuario_cliente JOIN cliente WHERE username = ?',
        'fila del usuario', 'Optional<UsuarioCliente>')
    D[1] = ('USUARIO', [LV, LC, CLI, AUW, SA, UCD, GT, BD], inicio_login + [
        (SA, SA, 'BCrypt.checkpw(clave, password_hash) y usuario activo (AUTH-002)')] + consulta(
        SA, UCD, 'registrarAcceso(cn, idUsuario)', 'UPDATE usuario_cliente SET ultimo_acceso = NOW()',
        '1 fila', 'acceso registrado') + [
        (SA, SA, 'el cajero, en cambio: UsuarioDao.buscar con SHA-256 y LogSesionDao.registrarIngreso'),
        (SA, GT, 'generar(sesion)'), (GT, GT, 'token UUID; vence tras 30 min sin uso'),
        (GT, SA, 'TokenEmitido(token, expiraEn)', 'R'), (SA, AUW, 'SesionIniciada(token, sesion)', 'R')] + ok(
        AUW, 'mapeador.deSesion(iniciada)', 'SesionModelo (token, rol, nombre)', LC, LV, 'USUARIO',
        'muestra el menú según el rol', extra_cli='guarda el token para las siguientes llamadas'))
    D[2] = ('USUARIO', [MV, LC, CLI, AUW, SA, GT, LSD, BD], [
        ('USUARIO', MV, 'elige Cerrar sesión'), (MV, LC, 'cerrarSesion()'), (LC, CLI, 'cerrarSesion()'),
        (CLI, AUW, 'cerrarSesion() con cabecera SOAP <token>' if soap else
         'POST /api/autenticacion/cerrar-sesion (Authorization: Bearer)'),
        (AUW, SA, 'cerrarSesion(token)'), (SA, GT, 'invalidar(token)'),
        (GT, GT, 'vigente(token) (AUTH-003) y lo quita de las sesiones activas'), (GT, SA, 'Sesion', 'R'),
        (SA, SA, 'solo el cajero (logId > 0) registra la salida en logsession')] + consulta(
        SA, LSD, 'registrarSalida(cn, logId, ahora)', 'UPDATE logsession SET dtt_logsalida = ?', '1 fila',
        'salida registrada') + [(SA, AUW, 'sesión cerrada', 'R')] + ok(
        AUW, 'mapeador.deCierreSesion()', 'sesión cerrada', LC, MV, 'USUARIO', 'muestra el inicio de sesión',
        extra_cli='borra el token'))

    # ---------------------------------------------------------------- RF-03, RF-04 y RF-08
    def cuenta_inicio(actor, op, http):
        return [(actor, CV, 'escribe el número de cuenta'), (CV, CC, op), (CC, CLI, op)] + peticion(CUW, op, http) + [
            (CUW, SC, op.replace('(', '(sesion, ', 1))] + exigir(SC, 'CAJERO, CLIENTE') + [
            (SC, SV, 'validarCuenta(cuenta)'), (SV, SC, 'código de 8 dígitos (DATA-001)', 'R'), (SC, SC, POOL),
            (SC, AUT, 'exigirCuentaPropia(cn, sesion, cuenta)')] + PROPIA
    P_CTA = [CV, CC, CLI, FIL, GT, CUW, SC, AUT, SV, CD, BD]
    D[3] = ('USUARIO', P_CTA, cuenta_inicio('USUARIO', 'consultarCuenta(cuenta)', 'GET /api/cuentas/{cuenta}') + [
        (BD, CD, '1', 'R'), (CD, AUT, 'true', 'R'), (AUT, SC, 'cuenta propia', 'R')] + consulta(
        SC, CD, 'buscar(cn, cuenta)', 'SELECT cuenta JOIN moneda, cliente, sucursal WHERE chr_cuencodigo = ?',
        'fila de la cuenta', 'Optional<Cuenta> (vacío: CTA-001)') + [(SC, CUW, 'Cuenta', 'R')] + ok(
        CUW, 'mapeador.deCuenta(cuenta)', 'CuentaModelo', CC, CV, 'USUARIO',
        'muestra saldo, moneda, estado y titular'))
    D[4] = ('USUARIO', P_CTA[:-1] + [MD, BD], cuenta_inicio(
        'USUARIO', 'consultarMovimientos(cuenta)', 'GET /api/cuentas/{cuenta}/movimientos') + [
        (BD, CD, '1', 'R'), (CD, AUT, 'true', 'R'), (AUT, SC, 'cuenta propia', 'R')] + consulta(
        SC, CD, 'buscar(cn, cuenta)', 'SELECT cuenta WHERE chr_cuencodigo = ?', 'fila de la cuenta',
        'Cuenta (vacío: CTA-001)') + consulta(
        SC, MD, 'listar(cn, cuenta)', 'SELECT movimiento JOIN tipomovimiento WHERE chr_cuencodigo = ?',
        'filas de movimientos', 'List<Movimiento>') + [(SC, CUW, 'List<Movimiento>', 'R')] + ok(
        CUW, 'mapeador.deMovimientos(movimientos)', 'List<MovimientoModelo>', CC, CV, 'USUARIO',
        'muestra los movimientos de la cuenta'))
    D[8] = ('CLIENTE', [CV, CC, CLI, FIL, GT, CUW, SC, AUT, CD, BD], [
        ('CLIENTE', CV, 'abre Mis cuentas'), (CV, CC, 'listarMisCuentas()'), (CC, CLI, 'listarMisCuentas()')] +
        peticion(CUW, 'listarMisCuentas()', 'GET /api/cuentas/mias') + [
        (CUW, SC, 'listarMisCuentas(sesion)')] + exigir(SC, 'CLIENTE') + [(SC, SC, POOL)] + consulta(
        SC, CD, 'listarPorCliente(cn, codigoCliente)', 'SELECT cuenta … WHERE c.chr_cliecodigo = ?',
        'filas de las cuentas', 'List<Cuenta>') + [
        (SC, SC, 'suma los saldos de las cuentas ACTIVAS por moneda'), (SC, CUW, 'MisCuentas(cuentas, totales)', 'R')] +
        ok(CUW, 'mapeador.deMisCuentas(misCuentas)', 'MisCuentasModelo', CC, CV, 'CLIENTE',
           'muestra sus cuentas y el total por moneda'))

    # ---------------------------------------------------------------- RF-05, RF-06 y RF-07
    def mov(cuenta, tipo):
        return consulta(ST, CD, f'actualizar(cn, {cuenta}, nuevoSaldo, contador + 1)',
                        'UPDATE cuenta SET dec_cuensaldo = ?, int_cuencontmov = ?', '1 fila', 'saldo actualizado') + \
            consulta(ST, MD, f'insertar(cn, {cuenta}, numero, empleado, {tipo}, importe)', 'INSERT INTO movimiento',
                     '1 fila', 'movimiento registrado')

    def tr_inicio(actor, ingreso, tipo, op, http, roles):
        return [(actor, TV, ingreso), (TV, TC, f'ejecutar(TransaccionModelo {tipo})'),
                (TC, TC, 'validar(modelo): campos obligatorios'), (TC, CLI, op)] + peticion(TRW, op, http) + [
            (TRW, ST, op.replace('(', '(sesion, ', 1))] + exigir(ST, roles)

    bloqueo = lambda c: consulta(ST, CD, f'bloquear(cn, {c})', SQL_FOR_UPDATE, 'fila bloqueada', 'Cuenta')  # noqa: E731
    P_TR = [TV, TC, CLI, FIL, GT, TRW, ST, AUT, SV, CD, MD, BD]
    D[5] = ('CAJERO', P_TR, tr_inicio('CAJERO', 'escribe la cuenta y el importe y confirma', 'DEPOSITO',
                                      'depositar(cuenta, importe)', 'POST /api/transacciones/depositos', 'CAJERO') + [
        (ST, SV, 'validarCuenta(cuenta) y validarImporte(importe)'), (SV, ST, 'datos válidos (DATA-001, MOV-001)', 'R'),
        (ST, ST, TX)] + bloqueo('cuenta') + [
        (ST, ST, 'cuenta ACTIVA (CTA-002); nuevoSaldo = saldo + importe; validarMaximo (MOV-001)')] +
        mov('cuenta', 'DEPOSITO 003') + [(ST, BD, 'commit(): libera el bloqueo'),
                                         (ST, TRW, 'ResultadoTransaccion(nuevoSaldo, numero)', 'R')] + ok(
        TRW, 'mapeador.deDeposito(resultado)', 'ResultadoTransaccionModelo', TC, TV, 'CAJERO',
        'muestra el nuevo saldo y el número de movimiento'))
    D[6] = ('CAJERO', P_TR, tr_inicio('CAJERO', 'escribe la cuenta y el importe y confirma', 'RETIRO',
                                      'retirar(cuenta, importe)', 'POST /api/transacciones/retiros', 'CAJERO') + [
        (ST, SV, 'validarCuenta(cuenta) y validarImporte(importe)'), (SV, ST, 'datos válidos (DATA-001, MOV-001)', 'R'),
        (ST, ST, TX)] + bloqueo('cuenta') + [
        (ST, ST, 'cuenta ACTIVA (CTA-002); restar(saldo, importe): saldo suficiente (MOV-002)')] +
        mov('cuenta', 'RETIRO 004') + [(ST, BD, 'commit(): libera el bloqueo'),
                                       (ST, TRW, 'ResultadoTransaccion(nuevoSaldo, numero)', 'R')] + ok(
        TRW, 'mapeador.deRetiro(resultado)', 'ResultadoTransaccionModelo', TC, TV, 'CAJERO',
        'muestra el nuevo saldo y el número de movimiento'))

    def tr_transferir():
        return tr_inicio('USUARIO', 'escribe origen, destino e importe y confirma', 'TRANSFERENCIA',
                         'transferir(cuentaOrigen, cuentaDestino, importe)', 'POST /api/transacciones/transferencias',
                         'CAJERO, CLIENTE') + [
            (ST, SV, 'validarCuenta(origen), validarCuenta(destino) y validarImporte(importe)'),
            (SV, ST, 'datos válidos', 'R'), (ST, ST, 'origen ≠ destino (MOV-003)'), (ST, ST, TX),
            (ST, AUT, 'exigirCuentaPropia(cn, sesion, origen)'), (AUT, ST, 'cuenta propia (CTA-001)', 'R'),
            (ST, ST, 'bloquea primero la cuenta de código menor (evita interbloqueos)')] + \
            bloqueo('primera') + bloqueo('segunda')
    D[7] = ('USUARIO', P_TR, tr_transferir() + [
        (ST, ST, 'ambas ACTIVA (CTA-002), misma moneda (MOV-004), saldo suficiente (MOV-002)')] +
        consulta(ST, CD, 'actualizar(cn, origen, …) y actualizar(cn, destino, …)',
                 'UPDATE cuenta SET dec_cuensaldo, int_cuencontmov (2 filas)', '2 filas', 'saldos actualizados') +
        consulta(ST, MD, 'insertar salida (009) en origen e ingreso (008) en destino', 'INSERT INTO movimiento (2 filas)',
                 '2 filas', 'movimientos registrados') + [
        (ST, BD, 'commit(): libera los dos bloqueos'),
        (ST, TRW, 'ResultadoTransaccion(saldoOrigen, numeroOrigen, numeroDestino)', 'R')] + ok(
        TRW, 'mapeador.deTransferencia(resultado)', 'ResultadoTransaccionModelo', TC, TV, 'USUARIO',
        'muestra el nuevo saldo de la cuenta de origen'))

    # ---------------------------------------------------------------- RF-09 y RF-10 (Frankfurter)
    GET_TASA = 'GET api.frankfurter.dev/v2/rate/{origen}/{destino} (timeouts 10 s y 15 s)'

    def conv_inicio(actor, ingreso, op, http, roles):
        return [(actor, NV, ingreso), (NV, NC, op), (NC, CLI, op)] + peticion(COW, op, http) + [
            (COW, SCO, op.replace('(', '(sesion, ', 1))] + exigir(SCO, roles)
    op_conv = 'convertir(importe, monedaOrigen, monedaDestino)'
    http_conv = 'GET /api/conversion?importe=&origen=&destino='
    D[9] = ('USUARIO', [NV, NC, CLI, FIL, GT, COW, SCO, AUT, FC, APIF], conv_inicio(
        'USUARIO', 'escribe el importe y elige las dos monedas', op_conv, http_conv, 'CAJERO, CLIENTE') + [
        (SCO, SCO, 'importe ≥ 0 (MOV-001) y monedas ISO de 3 letras (CNV-001)'),
        (SCO, SCO, 'tasa(origen, destino): busca en la caché de 30 min'),
        (SCO, FC, 'obtenerTasa(origen, destino) (no está en la caché)'), (FC, APIF, GET_TASA),
        (APIF, FC, 'HTTP 200 JSON {rate, date}', 'R'), (FC, SCO, 'TasaCambio(tasa, fecha, proveedor)', 'R'),
        (SCO, SCO, 'guarda la tasa en la caché; importe × tasa con 2 decimales'),
        (SCO, COW, 'ResultadoConversion', 'R')] + ok(
        COW, 'mapeador.deConversion(resultado)', 'ConversionModelo', NC, NV, 'USUARIO',
        'muestra el importe convertido, la tasa y su fecha'))
    D[10] = ('CLIENTE', [NV, NC, CLI, FIL, GT, COW, SCO, AUT, CD, BD, FC, APIF], conv_inicio(
        'CLIENTE', 'elige la moneda de destino', 'convertirSaldos(monedaDestino)', 'GET /api/conversion/saldos?destino=',
        'CLIENTE') + [(SCO, SCO, 'moneda ISO de 3 letras (CNV-001)'), (SCO, SCO, POOL)] + consulta(
        SCO, CD, 'listarPorCliente(cn, codigoCliente)', 'SELECT cuenta … WHERE c.chr_cliecodigo = ?',
        'filas de las cuentas', 'List<Cuenta>') + [
        (SCO, SCO, 'por cada cuenta ACTIVA en otra moneda: tasa(moneda, destino)'),
        (SCO, FC, 'obtenerTasa(moneda, destino) (si no está en la caché)'), (FC, APIF, GET_TASA),
        (APIF, FC, 'HTTP 200 JSON {rate, date}', 'R'), (FC, SCO, 'TasaCambio', 'R'),
        (SCO, SCO, 'saldo × tasa y total; si una tasa falla, aviso y saldo sin convertir'),
        (SCO, COW, 'SaldosConvertidos(saldos, total, advertencia)', 'R')] + ok(
        COW, 'mapeador.deSaldosConvertidos(saldos)', 'SaldosConvertidosModelo', NC, NV, 'CLIENTE',
        'muestra cada saldo convertido y el total'))

    # ---------------------------------------------------------------- RF-11 y RF-12 (OSRM)
    D[11] = ('USUARIO', [AV, AC, CLI, FIL, GT, AGW, SAG, AUT, AD, BD], [
        ('USUARIO', AV, 'abre Agencias'), (AV, AC, 'listarAgencias()'), (AC, CLI, 'listarAgencias()')] +
        peticion(AGW, 'listarAgencias()', 'GET /api/agencias') + [(AGW, SAG, 'listarAgencias(sesion)')] +
        exigir(SAG, 'CAJERO, CLIENTE') + [(SAG, SAG, POOL)] + consulta(
        SAG, AD, 'listarActivas(cn)', "SELECT agencias WHERE estado = 'ACTIVA' ORDER BY nombre",
        'filas de las agencias', 'List<Agencia>') + [
        (SAG, SAG, 'descarta las agencias con coordenadas inválidas (log WARNING)'),
        (SAG, AGW, 'List<Agencia>', 'R')] + ok(
        AGW, 'mapeador.deAgencias(agencias)', 'List<AgenciaModelo>', AC, AV, 'USUARIO',
        'muestra la tabla y los marcadores en el mapa'))
    D[12] = ('USUARIO', [AV, AC, CLI, FIL, GT, AGW, SAG, AUT, AD, BD, OC, APIO], [
        ('USUARIO', AV, 'elige una agencia e indica su ubicación'),
        (AV, AC, 'calcularRuta(codigoAgencia, latitud, longitud)'),
        (AC, CLI, 'calcularRuta(codigoAgencia, latitud, longitud)')] +
        peticion(AGW, 'calcularRuta(codigoAgencia, latitud, longitud)', 'GET /api/agencias/{codigo}/ruta?lat=&lon=') + [
        (AGW, SAG, 'calcularRuta(sesion, codigoAgencia, latitud, longitud)')] + exigir(SAG, 'CAJERO, CLIENTE') + [
        (SAG, SAG, 'código y coordenadas válidas (DATA-001)'), (SAG, SAG, POOL)] + consulta(
        SAG, AD, 'buscar(cn, codigo)', 'SELECT agencias WHERE codigo = ?', 'fila de la agencia', 'Optional<Agencia>') + [
        (SAG, SAG, 'agencia ACTIVA y con coordenadas (AGE-001)'),
        (SAG, OC, 'calcular(latOrigen, lonOrigen, latAgencia, lonAgencia)'),
        (OC, APIO, 'GET router.project-osrm.org/route/v1/driving/…?alternatives=true&steps=true'),
        (APIO, OC, 'HTTP 200 JSON routes (code = Ok)', 'R'),
        (OC, OC, 'arma cada alternativa: puntos e instrucciones en español'),
        (OC, SAG, 'List<Alternativa>', 'R'), (SAG, SAG, 'marca la alternativa más rápida y la más corta'),
        (SAG, AGW, 'Ruta', 'R')] + ok(
        AGW, 'mapeador.deRuta(ruta)', 'RutaModelo', AC, AV, 'USUARIO',
        'dibuja la ruta en el mapa con distancia, duración y pasos'))

    # ---------------------------------------------------------------- RF-13 y RF-14 (cajero)
    D[13] = ('CAJERO', [PV, PC, CLI, FIL, GT, PQW, SCM, AUT, COD, BD], [
        ('CAJERO', PV, 'abre Comercios y QR'), (PV, PC, 'listarEstablecimientos()'),
        (PC, CLI, 'listarEstablecimientos()')] + peticion(PQW, 'listarEstablecimientos()', 'GET /api/comercios') + [
        (PQW, SCM, 'listarEstablecimientos(sesion)')] + exigir(SCM, 'CAJERO') + [(SCM, SCM, POOL)] + consulta(
        SCM, COD, 'listar(cn)', 'SELECT establecimientos JOIN cuenta ORDER BY nombre', 'filas de los comercios',
        'List<Establecimiento>') + consulta(
        SCM, COD, 'listarQR(cn, idEstablecimiento) por cada comercio', 'SELECT codigos_qr WHERE id_establecimiento = ?',
        'filas de los QR', 'List<CodigoQR>') + [(SCM, PQW, 'List<EstablecimientoConQR>', 'R')] + ok(
        PQW, 'mapeador.deEstablecimientos(lista)', 'List<EstablecimientoModelo>', PC, PV, 'CAJERO',
        'muestra los comercios con su cuenta receptora y sus QR') + [
        ('CAJERO', PV, 'pulsa Generar QR en un comercio'), (PV, PC, 'generarQR(idEstablecimiento)'),
        (PC, CLI, 'generarQR(idEstablecimiento)')] + peticion(
        PQW, 'generarQR(idEstablecimiento)', 'POST /api/comercios/{id}/qr', corta=True) + [
        (PQW, SCM, 'generarQR(sesion, idEstablecimiento)')] + exigir(SCM, 'CAJERO') + [(SCM, SCM, TX)] + consulta(
        SCM, COD, 'buscar(cn, idEstablecimiento)', 'SELECT establecimientos WHERE id_establecimiento = ?',
        'fila del comercio', 'Establecimiento (vacío: DATA-001)') + [
        (SCM, SCM, 'comercio activo (QR-003); token = UUID.randomUUID()')] + consulta(
        SCM, COD, 'insertarQR(cn, idEstablecimiento, token)', "INSERT INTO codigos_qr (…, 'ACTIVO')",
        'id_qr generado', 'idQr') + [(SCM, BD, 'commit()'), (SCM, PQW, 'CodigoQR', 'R')] + ok(
        PQW, 'mapeador.deQR(qr, "Código QR generado")', 'CodigoQRModelo', PC, PV, 'CAJERO',
        'agrega el QR ACTIVO a la lista (activar o desactivar usa cambiarEstadoQR)'))
    D[14] = ('CAJERO', [PV, PC, CLI, FIL, GT, PQW, SCM, AUT, GQR, COD, BD], [
        ('CAJERO', PV, 'elige un QR y pide su imagen'), (PV, PC, 'guardarImagenQR(idQr, carpeta)'),
        (PC, CLI, 'obtenerImagenQR(idQr)')] + peticion(PQW, 'obtenerImagenQR(idQr)', 'GET /api/qr/{idQr}/imagen') + [
        (PQW, SCM, 'obtenerImagenQR(sesion, idQr)')] + exigir(SCM, 'CAJERO') + [(SCM, SCM, POOL)] + consulta(
        SCM, COD, 'buscarQR(cn, idQr)', 'SELECT codigos_qr WHERE id_qr = ?', 'fila del QR', 'Optional<CodigoQR>') + [
        (SCM, SCM, 'existe (QR-001), está ACTIVO y no expiró (QR-002)'),
        (SCM, GQR, 'pngBase64(qr.contenido()): texto EUREKABANK-PAY con el UUID'),
        (GQR, GQR, 'ZXing: matriz QR de 300×300 y PNG'), (GQR, SCM, 'PNG en base64', 'R'),
        (SCM, PQW, 'base64', 'R')] + ok(
        PQW, 'mapeador.deImagenQR(base64)', 'imagen en base64', PC, PV, 'CAJERO', 'muestra la imagen del QR',
        extra_ctrl='decodifica el base64 y guarda el .png'))

    # ---------------------------------------------------------------- RF-15 a RF-19 (pago QR)
    def qr_inicio(actor, ingreso, op_ctrl, op, http, roles):
        return [(actor, PV, ingreso), (PV, PC, op_ctrl), (PC, CLI, op)] + peticion(PQW, op, http) + [
            (PQW, SPQ, op.replace('(', '(sesion, ', 1))] + exigir(SPQ, roles)
    validar_qr = qr_inicio('CLIENTE', 'carga la imagen del QR (ZXing) o pega su contenido', 'validarQR(contenido)',
                           'validarQR(contenido)', 'POST /api/pagos/validar {contenido}', 'CLIENTE') + [
        (SPQ, SPQ, 'token(contenido): quita el prefijo del QR y valida el UUID (QR-001)'),
        (SPQ, SPQ, POOL)] + consulta(SPQ, COD, 'buscarQRPorToken(cn, token)', 'SELECT codigos_qr WHERE token = ?',
                                     'fila del QR', 'Optional<CodigoQR> (vacío: QR-001)')
    D[15] = ('CLIENTE', [PV, PC, CLI, FIL, GT, PQW, SPQ, AUT, COD, BD], validar_qr + [
        (SPQ, SPQ, 'QR ACTIVO y vigente (QR-002)')] + consulta(
        SPQ, COD, 'buscar(cn, idEstablecimiento)', 'SELECT establecimientos WHERE id_establecimiento = ?',
        'fila del comercio', 'Establecimiento') + [
        (SPQ, SPQ, 'comercio activo (QR-003)'), (SPQ, PQW, 'ComercioValidado(qr, comercio)', 'R')] + ok(
        PQW, 'mapeador.deQRValidado(validado)', 'QRValidadoModelo', PC, PV, 'CLIENTE',
        'muestra el comercio y pide la cuenta y el importe'))

    op_pago = 'pagarQR(tokenQR, cuentaOrigen, importe, claveIdempotencia)'

    def pago_inicio():
        return [('CLIENTE', PV, 'elige la cuenta, escribe el importe y confirma'),
                (PV, PC, 'pagar(tokenQR, cuentaOrigen, importe, claveIdempotencia)'),
                (PC, PC, 'la clave es un UUID creado al abrir la confirmación; se reutiliza si se reintenta'),
                (PC, CLI, op_pago)] + peticion(PQW, op_pago, 'POST /api/pagos {tokenQR, cuentaOrigen, importe, clave}') + [
            (PQW, SPQ, op_pago.replace('(', '(sesion, ', 1))] + exigir(SPQ, 'CLIENTE') + [
            (SPQ, SV, 'validarCuenta(cuentaOrigen) y validarImporte(importe)'), (SV, SPQ, 'datos válidos', 'R'),
            (SPQ, SPQ, 'token(tokenQR) y clave con formato UUID (DATA-001)'), (SPQ, SPQ, TX)] + consulta(
            SPQ, PD, 'buscarPorClave(cn, claveIdempotencia)', 'SELECT pagos WHERE clave_idempotencia = ?', 'sin filas',
            'vacío (si existe: devuelve el mismo comprobante)') + consulta(
            SPQ, COD, 'buscarQRPorToken(cn, token) y buscar(cn, idEstablecimiento)',
            'SELECT codigos_qr y establecimientos', 'filas del QR y del comercio',
            'QR ACTIVO y comercio activo (QR-001, QR-002, QR-003)') + [
            (SPQ, AUT, 'exigirCuentaPropia(cn, sesion, cuentaOrigen)'), (AUT, SPQ, 'cuenta propia (CTA-001)', 'R'),
            (SPQ, SPQ, 'origen ≠ cuenta del comercio (MOV-003); bloquea primero el código menor'),
            (SPQ, CD, 'bloquear(cn, primera)'), (CD, BD, SQL_FOR_UPDATE), (BD, CD, 'fila bloqueada', 'R'),
            (CD, SPQ, 'Cuenta', 'R'),
            (SPQ, CD, 'bloquear(cn, segunda)'), (CD, BD, SQL_FOR_UPDATE), (BD, CD, 'fila bloqueada', 'R'),
            (CD, SPQ, 'Cuenta', 'R'),
            (SPQ, SPQ, 'origen ACTIVA (CTA-002), comercio ACTIVO (QR-003), misma moneda (MOV-004), saldo (MOV-002)')] + \
            consulta(SPQ, CD, 'actualizar(cn, origen, saldo − importe, contador + 1)', 'UPDATE cuenta (débito)',
                     '1 fila', 'débito aplicado') + \
            consulta(SPQ, MD, 'insertar(cn, origen, movDebito, PAGO_QR 011, importe)', 'INSERT INTO movimiento (011)',
                     '1 fila', 'movimiento 011')
    P_PAGO = [PV, PC, CLI, FIL, GT, PQW, SPQ, AUT, SV, PD, COD, CD, MD, BD]
    D[16] = ('CLIENTE', P_PAGO, pago_inicio() + consulta(
        SPQ, CD, 'actualizar(cn, destino, saldo + importe, contador + 1)', 'UPDATE cuenta (crédito)', '1 fila',
        'crédito aplicado') + consulta(
        SPQ, MD, 'insertar(cn, destino, movCredito, COBRO_QR 012, importe)', 'INSERT INTO movimiento (012)', '1 fila',
        'movimiento 012') + consulta(
        SPQ, PD, 'insertar(cn, referencia PQR-aaaammdd-XXXXXX, …, clave, movDebito, movCredito)', 'INSERT INTO pagos',
        '1 fila', 'pago registrado') + [
        (SPQ, BD, 'commit(): libera los dos bloqueos'), (SPQ, PQW, 'Pago (comprobante)', 'R')] + ok(
        PQW, 'mapeador.dePago(pago, "Pago realizado")', 'PagoModelo', PC, PV, 'CLIENTE',
        'muestra el comprobante con su referencia'))
    D[17] = ('CLIENTE', [PV, PC, CLI, FIL, GT, PQW, SPQ, AUT, PD, BD], qr_inicio(
        'CLIENTE', 'elige o escribe la referencia del pago', 'consultarComprobante(referencia)',
        'consultarComprobante(referencia)', 'GET /api/pagos/{referencia}', 'CLIENTE') + [
        (SPQ, SPQ, 'referencia no vacía y de hasta 50 caracteres (DATA-001)'), (SPQ, SPQ, POOL)] + consulta(
        SPQ, PD, 'buscarPorReferencia(cn, referencia)', 'SELECT pagos JOIN establecimientos WHERE referencia = ?',
        'fila del pago', 'Optional<Pago>') + [
        (SPQ, SPQ, 'el pago es del cliente de la sesión (si no: CTA-001)'), (SPQ, PQW, 'Pago', 'R')] + ok(
        PQW, 'mapeador.dePago(pago, "Comprobante de pago")', 'PagoModelo', PC, PV, 'CLIENTE',
        'muestra el comprobante'))
    D[18] = ('CLIENTE', [PV, PC, CLI, FIL, GT, PQW, SPQ, AUT, PD, BD], qr_inicio(
        'CLIENTE', 'abre Historial de pagos', 'historialPagos()', 'historialPagos()', 'GET /api/pagos', 'CLIENTE') + [
        (SPQ, SPQ, POOL)] + consulta(
        SPQ, PD, 'listarDeCliente(cn, codigoCliente)', 'SELECT pagos WHERE codigo_cliente = ? ORDER BY fecha_pago DESC',
        'filas de los pagos', 'List<Pago>') + [(SPQ, PQW, 'List<Pago>', 'R')] + ok(
        PQW, 'mapeador.deHistorial(pagos)', 'List<PagoModelo>', PC, PV, 'CLIENTE',
        'muestra sus pagos, del más reciente al más antiguo'))
    D[19] = ('USUARIO', [PV, PC, CLI, FIL, GT, PQW, SPQ, AUT, COD, PD, BD], qr_inicio(
        'USUARIO', 'abre Cobros recibidos', 'cobrosRecibidos()', 'cobrosRecibidos()', 'GET /api/cobros',
        'CAJERO, CLIENTE') + [(SPQ, SPQ, POOL), (SPQ, SPQ, 'cajero: todos los comercios; cliente: solo los suyos')] +
        consulta(SPQ, COD, 'listar(cn) o listarDeCliente(cn, codigoCliente)', 'SELECT establecimientos …',
                 'filas de los comercios', 'List<Establecimiento>') + consulta(
        SPQ, PD, 'listarTodos(cn) o listarRecibidosPor(cn, codigoCliente)', 'SELECT pagos … ORDER BY fecha_pago DESC',
        'filas de los pagos', 'List<Pago>') + [
        (SPQ, SPQ, 'suma los pagos COMPLETADO por comercio y el total'),
        (SPQ, PQW, 'ResumenCobros(comercios, pagos, cantidad, total)', 'R')] + ok(
        PQW, 'mapeador.deCobros(resumen)', 'CobrosModelo', PC, PV, 'USUARIO',
        'muestra el total por comercio y los pagos recibidos'))

    # ---------------------------------------------------------------- errores (casos extendidos)
    D[24] = ('USUARIO', [LV, LC, CLI, AUW, SA, UCD, BD], inicio_login + [
        (SA, SA, 'BCrypt.checkpw no coincide (si el usuario no existe se compara con un hash ficticio)'),
        (SA, SA, 'registrarFallo(usuario): al 5.º fallo seguido bloquea 5 min (AUTH-004)')] +
        falla([SA, AUW], 'AUTH-001', LC, LV, 'USUARIO', 'credenciales no válidas'))
    D[25] = ('CLIENTE', [TV, TC, CLI, FIL, GT, TRW, ST, AUT], [
        ('CLIENTE', TV, 'intenta un depósito (opción solo del cajero)'), (TV, TC, 'ejecutar(TransaccionModelo DEPOSITO)'),
        (TC, CLI, 'depositar(cuenta, importe)')] + peticion(
        TRW, 'depositar(cuenta, importe)', 'POST /api/transacciones/depositos') + [
        (TRW, ST, 'depositar(sesion, cuenta, importe)'), (ST, AUT, 'exigir(sesion, CAJERO)')] +
        falla([AUT, ST, TRW], 'AUTH-005', TC, TV, 'CLIENTE', 'el rol CLIENTE no está entre los permitidos'))
    D[26] = ('CLIENTE', P_CTA, cuenta_inicio('CLIENTE', 'consultarCuenta(cuenta)', 'GET /api/cuentas/{cuenta}') + [
        (BD, CD, '0', 'R'), (CD, AUT, 'false', 'R')] +
        falla([AUT, SC, CUW], 'CTA-001', CC, CV, 'CLIENTE', 'la cuenta no es suya (se responde igual que si no existiera)'))
    D[27] = ('CAJERO', P_TR[:-2] + [BD], tr_inicio('CAJERO', 'escribe la cuenta y el importe y confirma', 'RETIRO',
                                                    'retirar(cuenta, importe)', 'POST /api/transacciones/retiros',
                                                    'CAJERO') + [
        (ST, SV, 'validarCuenta(cuenta) y validarImporte(importe)'), (SV, ST, 'datos válidos', 'R'),
        (ST, ST, TX)] + bloqueo('cuenta') + [(ST, ST, 'cuenta ACTIVA; restar(saldo, importe)')] +
        falla([ST, TRW], 'MOV-002', TC, TV, 'CAJERO', 'saldo < importe', rollback=ST))
    D[28] = ('USUARIO', P_TR[:-2] + [BD], tr_transferir() + [(ST, ST, 'ambas ACTIVA; compara las monedas')] +
             falla([ST, TRW], 'MOV-004', TC, TV, 'USUARIO', 'las cuentas tienen monedas distintas', rollback=ST))
    D[29] = ('CLIENTE', [PV, PC, CLI, FIL, GT, PQW, SPQ, AUT, COD, BD], validar_qr +
             falla([SPQ, PQW], 'QR-002', PC, PV, 'CLIENTE', 'el QR está INACTIVO o expiró'))
    D[30] = ('USUARIO', [NV, NC, CLI, FIL, GT, COW, SCO, AUT, FC, APIF], conv_inicio(
        'USUARIO', 'escribe el importe y elige las dos monedas', op_conv, http_conv, 'CAJERO, CLIENTE') + [
        (SCO, SCO, 'tasa(origen, destino): no está en la caché de 30 min'),
        (SCO, FC, 'obtenerTasa(origen, destino)'), (FC, APIF, GET_TASA),
        (FC, FC, 'sin respuesta en 15 s: HttpTimeoutException → throw ExcepcionServicio(EXT-001)'),
        (FC, SCO, 'ExcepcionServicio EXT-001', 'R')] +
        falla([SCO, COW], 'EXT-001', NC, NV, 'USUARIO', 'no hay una tasa anterior en la caché para usar con aviso'))
    D[31] = ('CLIENTE', P_PAGO, pago_inicio() + [
        (SPQ, CD, 'actualizar(cn, destino, saldo + importe, contador + 1)'), (CD, BD, 'UPDATE cuenta (crédito)'),
        (BD, CD, 'SQLException: se perdió la conexión con RDS', 'R'), (CD, SPQ, 'SQLException', 'R'),
        (SPQ, BD, 'rollback(): revierte el débito y el movimiento 011 y libera los bloqueos'),
        (SPQ, SPQ, 'no hay un pago previo con la misma clave: se propaga el error')] +
        falla([SPQ, PQW], 'SYS-001', PC, PV, 'CLIENTE', 'Transacciones.enTransaccion registra el error (SEVERE)') + [
        ('CLIENTE', PV, 'reintenta: la misma clave evita un cobro doble')])
    if not soap:
        # en REST la fachada SOAP PagoQRWS está repartida: ComercioRecurso (comercios, QR y cobros) y PagoRecurso
        for n, (actor, partes, mensajes) in D.items():
            nueva = 'COMERCIO_RECURSO' if n in (13, 14, 19) else 'PAGO_RECURSO'
            D[n] = (actor, [nueva if p == PQW else p for p in partes],
                    [tuple(nueva if (i < 2 and x == PQW) else x for i, x in enumerate(m)) for m in mensajes])
    return D


TITULO = {24: 'error de credenciales', 25: 'error de rol no autorizado', 26: 'error de cuenta ajena',
          27: 'error de fondos insuficientes', 28: 'error de transferencia inválida', 29: 'error de código QR inválido',
          30: 'error de servicio externo no disponible', 31: 'error de base de datos en el pago QR (rollback)'}


def main():
    for clave, e in (('TG21', 'SOAP'), ('TG23', 'REST')):
        carpeta = AQUI / 'specs' / 'secuencia' / clave
        carpeta.mkdir(parents=True, exist_ok=True)
        for f in carpeta.glob('DS_*.txt'):
            f.unlink()
        nombres = {int(c['id'][4:]): c['nombre'] for c in casos(e) if c['id'][4:].isdigit()}
        D = generar(e)
        for n, (actor, partes, mensajes) in sorted(D.items()):
            nombre = diagrama(f'ECUD{n}', nombres[n]).replace('CU_', 'DS_', 1)
            titulo = f'DS{n}: {nombres[n]}' + (f' ({TITULO[n]})' if n in TITULO else '')
            (carpeta / f'{nombre}.txt').write_text(spec(titulo, [actor] + partes, mensajes), encoding='utf8')
        print(len(D), 'specs en', carpeta)


if __name__ == '__main__':
    main()
