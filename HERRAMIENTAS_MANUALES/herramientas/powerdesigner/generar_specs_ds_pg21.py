"""Genera specs/secuencia/PG21/DS_*.txt para ds_detalle.vbs: diagramas de secuencia de pg2.1 TicketPremium FIFA 2026.

Uno por caso principal (ECUD1-15) y uno por extendido de error (ECUD18-21); los incluidos (ECUD16 token y rol,
ECUD17 clave de API) van dentro de cada uno. Nombres de archivo: los del ECUD (uml_pg21/ecud_pg21.py) con DS_.
Líneas de vida del servidor: las clases reales de pg2.1/04. SERVIDOR (XRecurso → ServicioX → XDao → MySQL,
ManejadorAutenticacion + GestorToken, ClienteFifaRest / ClienteBancoRest / FrankfurterClient / OsrmClient).
Los clientes aún no existen: del lado del usuario van líneas genéricas X_VISTA, X_CONTROLADOR y
CLIENTE_REST_TICKETPREMIUM (BASE_UML_PG21.md, sección 5); se revisan cuando se suban los clientes.
Reutiliza spec() de generar_specs_ds_tg2.py; códigos y HTTP de uml_pg21/ers_pg21.py.

uso: py -3.15 -X utf8 generar_specs_ds_pg21.py
"""
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI.parent / 'uml_pg21'))
import generar_specs_ds_tg2 as base  # noqa: E402
from ecud_pg21 import casos, diagrama  # noqa: E402
from ers_pg21 import CODIGOS  # noqa: E402

HTTP = {c[0]: c[2] for c in CODIGOS}
MENSAJE = {c[0]: c[1].rstrip('.') for c in CODIGOS}
base.ACTORES = {'USUARIO': 'Usuario (Administrador / Cliente)', 'ADMIN': 'Administrador', 'CLIENTE': 'Cliente',
                'TICKETPREMIUM': 'TicketPremium (sistema)'}

CLI, FIL, GT = 'CLIENTE_REST_TICKETPREMIUM', 'MANEJADOR_AUTENTICACION', 'GESTOR_TOKEN'
BD, BDF, BDB = 'BD_TICKETPREMIUMDB', 'BD_FIFADB', 'BD_BANCODB'
WSF, WSB, APIF, APIO = 'WS_FIFA_JAVA_REST', 'WS_BANCO_JAVA_REST', 'API_FRANKFURTER', 'API_OSRM'
CFR, CBR, FC, OC = 'CLIENTE_FIFA_REST', 'CLIENTE_BANCO_REST', 'FRANKFURTER_CLIENT', 'OSRM_CLIENT'
FCA = 'FILTRO_CLAVE_API'
JSON200 = 'HTTP 200 JSON RespuestaDto (OK-000)'


def vc(n):
    return n + '_VISTA', n + '_CONTROLADOR'


def peticion(rec, http, op, roles=None):
    """ECUD16: el filtro @Protegido valida el token y el rol antes del recurso."""
    return [(CLI, FIL, f'{http} (Authorization: Bearer)'),
            (FIL, FIL, 'filter(): leerToken(Authorization: Bearer)'),
            (FIL, GT, 'validar(token)'),
            (GT, GT, 'existe y no venció (30 min); renueva el último acceso'),
            (GT, FIL, 'Sesion (cédula, nombre, rol)', 'R'),
            (FIL, FIL, f'rol permitido: {roles}' if roles else 'cualquier rol; setProperty("sesion", Sesion)'),
            (FIL, rec, op)]


def ok(rec, ctrl, vista, actor, modelo, final, extra_cli=None):
    r = [(rec, CLI, JSON200, 'R')]
    if extra_cli:
        r.append((CLI, CLI, extra_cli))
    return r + [(CLI, ctrl, modelo, 'R'), (ctrl, vista, modelo, 'R'), (vista, actor, final, 'R')]


def falla(cadena, cod, ctrl, vista, actor, motivo, rollback=None, bd=BD):
    r = [(cadena[0], cadena[0], f'{motivo}: throw ExcepcionServicio({cod})')]
    for a, b in zip(cadena, cadena[1:]):
        if rollback and a == rollback:
            r.append((a, bd, 'rollback() (Transaccion.ejecutar)'))
        r.append((a, b, f'ExcepcionServicio {cod}', 'R'))
    r.append((cadena[-1], CLI, f'HTTP {HTTP[cod]} JSON {{estado, codigo: {cod}, mensaje}} (MapeadorExcepciones)', 'R'))
    return r + [(CLI, ctrl, f'error {cod}', 'R'), (ctrl, vista, f'error {cod}', 'R'),
                (vista, actor, f'muestra "{MENSAJE[cod]}"', 'R')]


def consulta(serv, dao, metodo, sql, filas, devuelve, bd=BD):
    return [(serv, dao, metodo), (dao, bd, sql), (bd, dao, filas, 'R'), (dao, serv, devuelve, 'R')]


def remoto(cli, ws, llamada, http, respuesta):
    """Llamada de TicketPremium a la FIFA o al banco con la clave de API (ECUD17 en el otro servidor)."""
    return [(cli, cli, llamada), (cli, ws, f'{http} (X-Clave-Api)'), (ws, cli, respuesta, 'R')]


def api(clave, serv, http, op, roles=None):
    """Petición a la FIFA o al banco: FiltroClaveApi valida la cabecera (ECUD17) antes del recurso."""
    return [('TICKETPREMIUM', FCA, f'{http} (X-Clave-Api)'), (FCA, FCA, f'filter(): X-Clave-Api = clave de {clave}'),
            (FCA, serv, op)]


def ok_api(rec, devuelve):
    return [(rec, 'TICKETPREMIUM', f'HTTP 200 JSON RespuestaDto (OK-000) con {devuelve}', 'R')]


def falla_api(cadena, cod, motivo, rollback=None, bd=BDF):
    r = [(cadena[0], cadena[0], f'{motivo}: throw ExcepcionServicio({cod})')]
    for a, b in zip(cadena, cadena[1:]):
        if rollback and a == rollback:
            r.append((a, bd, 'rollback() (Transaccion.ejecutar)'))
        r.append((a, b, f'ExcepcionServicio {cod}', 'R'))
    return r + [(cadena[-1], 'TICKETPREMIUM', f'HTTP {HTTP[cod]} JSON {{estado, codigo: {cod}, mensaje}}', 'R'),
                ('TICKETPREMIUM', 'TICKETPREMIUM', f'ExcepcionRemota {cod}: compensa la saga y reenvía el código al usuario')]


def definir():
    D = {}
    LV, LC = vc('LOGIN')
    AR, SA, CDAO = 'AUTENTICACION_RECURSO', 'SERVICIO_AUTENTICACION', 'CLIENTE_DAO'
    login = [('USUARIO', LV, 'escribe cédula o correo y clave'), (LV, LC, 'iniciarSesion(usuario, clave)'),
             (LC, CLI, 'login(usuario, clave)'), (CLI, AR, 'POST /api/autenticacion/login {usuario, clave}'),
             (AR, SA, 'iniciarSesion(SolicitudLoginDto)'),
             (SA, SA, 'usuario y clave no vacíos (DATA-001)')] + consulta(
        SA, CDAO, 'buscarPorUsuario(cn, usuario)', 'SELECT … FROM Clientes WHERE Cedula = ? OR Email = ?',
        'fila del cliente', 'Cliente')
    D[1] = ('USUARIO', [LV, LC, CLI, AR, SA, CDAO, GT, BD], login + [
        (SA, SA, 'BCrypt.checkpw(clave, passwordHash)'),
        (SA, GT, 'generar(Sesion(cédula, nombre, email, rol))'), (GT, GT, 'token aleatorio; vence tras 30 min sin uso'),
        (GT, SA, 'TokenEmitido(token, expiraEn)', 'R'), (SA, AR, 'SesionDto (token, rol, nombre)', 'R')] + ok(
        AR, LC, LV, 'USUARIO', 'SesionModelo', 'muestra el menú según el rol', 'guarda el token'))

    MV, MC = vc('MENU')
    D[2] = ('USUARIO', [MV, MC, CLI, AR, SA, GT], [
        ('USUARIO', MV, 'elige Cerrar sesión'), (MV, MC, 'cerrarSesion()'), (MC, CLI, 'logout()'),
        (CLI, AR, 'POST /api/autenticacion/logout (Authorization: Bearer)'),
        (AR, AR, 'ManejadorAutenticacion.leerToken(Authorization)'), (AR, SA, 'cerrarSesion(token)'),
        (SA, GT, 'invalidar(token)'), (GT, GT, 'lo quita de las sesiones activas'), (GT, SA, 'sesión invalidada', 'R'),
        (SA, AR, 'void', 'R')] + ok(AR, MC, MV, 'USUARIO', 'sesión cerrada', 'muestra el inicio de sesión', 'borra el token'))

    CV, CC = vc('CATALOGO')
    PR, SCAT, PDAO, EDAO, LDAO = 'PARTIDO_RECURSO', 'SERVICIO_CATALOGO', 'PARTIDO_DAO', 'ESTADIO_DAO', 'LOCALIDAD_DAO'
    D[3] = ('ADMIN', [CV, CC, CLI, FIL, GT, PR, SCAT, EDAO, LDAO, PDAO, CFR, WSF, BD], [
        ('ADMIN', CV, 'escribe el partido: código, equipos, fecha y hora, estadio'), (CV, CC, 'guardarPartido(PartidoModelo)'),
        (CC, CLI, 'crearPartido(partido)')] + peticion(PR, 'POST /api/partidos', 'crear(SolicitudPartidoDto)', 'ADMIN') + [
        (PR, SCAT, 'guardarPartido(null, solicitud)'),
        (SCAT, SCAT, 'valida código, equipos, fecha y estadio (DATA-001)')] + consulta(
        SCAT, EDAO, 'buscar(cn, estadioCodigo)', 'SELECT … FROM Estadios WHERE Codigo = ?', 'fila del estadio',
        'Estadio (REC-004 si no existe)') + consulta(
        SCAT, LDAO, 'listar(cn, estadioCodigo)', 'SELECT … FROM Localidades WHERE EstadioCodigo = ?', '5 filas',
        'localidades del estadio') + [
        (SCAT, PDAO, 'insertar(cn, partido)'), (PDAO, BD, 'INSERT INTO Partidos (REC-002 si el código existe)'),
        (SCAT, SCAT, 'generarAsientos: 10 + 10 + 70 + 70 + 70 = 230'),
        (SCAT, PDAO, 'insertarAsiento(cn, codigo, fila, numero, localidad, partido) × 230'),
        (PDAO, BD, 'INSERT INTO Asientos (LIBRE)'), (BD, PDAO, 'commit', 'R'), (PDAO, SCAT, 'partido y asientos guardados', 'R')] + remoto(
        CFR, WSF, 'sincronizarPartido(partido con sus 5 localidades)', 'POST /api/partidos', 'HTTP 200 PartidoDto') + [
        (CFR, SCAT, 'sincronizado (INT-001 si la FIFA no responde)', 'R'), (SCAT, PR, 'PartidoDto', 'R')] + ok(
        PR, CC, CV, 'ADMIN', 'PartidoModelo', 'actualiza la lista de partidos'))

    KV, KC = vc('CLIENTES')
    CR, = ('CLIENTE_RECURSO',)
    D[4] = ('ADMIN', [KV, KC, CLI, FIL, GT, CR, SCAT, CDAO, BD], [
        ('ADMIN', KV, 'escribe cédula, nombre, correo, rol y clave'), (KV, KC, 'guardarCliente(ClienteModelo)'),
        (KC, CLI, 'crearCliente(cliente)')] + peticion(CR, 'POST /api/clientes', 'crear(SolicitudClienteDto)', 'ADMIN') + [
        (CR, SCAT, 'guardarCliente(null, solicitud)'),
        (SCAT, SCAT, 'valida cédula, nombre, correo, rol y clave (DATA-001)')] + consulta(
        SCAT, CDAO, 'buscar(cn, cedula) y buscarPorUsuario(cn, email)', 'SELECT … FROM Clientes', 'sin filas',
        'cédula y correo libres (CLI-002)') + [
        (SCAT, SCAT, 'passwordHash = BCrypt.hashpw(clave)'), (SCAT, CDAO, 'insertar(cn, cliente)'),
        (CDAO, BD, 'INSERT INTO Clientes'), (BD, CDAO, 'commit', 'R'), (CDAO, SCAT, 'guardado', 'R'),
        (SCAT, CR, 'Cliente', 'R')] + ok(CR, KC, KV, 'ADMIN', 'ClienteModelo', 'actualiza la lista de clientes'))

    PV, PC = vc('PARTIDOS')
    CATR, SCAR, ADAO = 'CATALOGO_RECURSO', 'SERVICIO_CARRITO', 'ASIENTO_DAO'
    D[5] = ('USUARIO', [PV, PC, CLI, FIL, GT, CATR, SCAR, PDAO, ADAO, CFR, WSF, BD], [
        ('USUARIO', PV, 'abre el catálogo de partidos'), (PV, PC, 'listarPartidos()'), (PC, CLI, 'partidos()')] + peticion(
        CATR, 'GET /api/catalogo/partidos', 'listar()') + [(CATR, SCAR, 'partidosEnVenta()')] + consulta(
        SCAR, PDAO, 'listar(cn)', 'SELECT … FROM Partidos JOIN Estadios', 'partidos', 'List<Partido> que aún no empiezan') + remoto(
        CFR, WSF, 'localidades(partido) por cada partido (ECUD11)', 'GET /api/partidos/{codigo}/localidades',
        'precio base y disponibles') + [
        (CFR, SCAR, 'List<DatosFifa.Localidad> (INT-001 si no responde)', 'R'), (SCAR, CATR, 'List<PartidoVentaDto>', 'R'),
        (CATR, CLI, JSON200, 'R'), (CLI, PC, 'partidos con precio y disponibilidad', 'R'), (PC, PV, 'partidos', 'R'),
        ('USUARIO', PV, 'elige un partido'), (PV, PC, 'verAsientos(codigo)'),
        (PC, CLI, 'GET /api/catalogo/partidos/{codigo}/asientos'), (CLI, CATR, 'asientos(codigo) (mismo filtro @Protegido)'),
        (CATR, SCAR, 'mapa(codigo, sesion, true)')] + consulta(
        SCAR, ADAO, 'dePartido(cn, codigo)', 'SELECT … FROM Asientos WHERE PartidoCodigo = ?', '230 filas',
        'asientos LIBRE / RESERVADO / VENDIDO (con factura y ocupante si es ADMIN)') + [
        (SCAR, CATR, 'MapaDto (PAR-001 si no existe)', 'R')] + ok(
        CATR, PC, PV, 'USUARIO', 'MapaModelo', 'muestra el mapa de asientos por localidad'))

    RV, RC = vc('CARRITO')
    CARR = 'CARRITO_RECURSO'
    reserva = [('USUARIO', RV, 'pulsa un asiento libre'), (RV, RC, 'agregar(codigo)'), (RC, CLI, 'agregarAsiento(codigo)')] + peticion(
        CARR, 'POST /api/carrito/asientos/{codigo}', 'agregar(codigo)') + [
        (CARR, SCAR, 'reservar(codigo, sesion)'), (SCAR, ADAO, 'liberarVencidos(cn, 10)'),
        (ADAO, BD, 'UPDATE Asientos SET LIBRE WHERE reserva vencida')] + consulta(
        SCAR, ADAO, 'buscar(cn, codigo)', 'SELECT … FROM Asientos WHERE Codigo = ?', 'fila del asiento', 'Asiento (ASI-001 si no existe)') + [
        (SCAR, SCAR, 'exigirPorJugar: el partido no empezó (PAR-002)'),
        (SCAR, ADAO, 'reservar(cn, codigo, cedula)'),
        (ADAO, BD, 'UPDATE Asientos SET RESERVADO, ReservadoPor = ? WHERE Codigo = ? AND libre')]
    D[6] = ('USUARIO', [RV, RC, CLI, FIL, GT, CARR, SCAR, ADAO, BD], reserva + [
        (BD, ADAO, '1 fila', 'R'), (ADAO, SCAR, 'true', 'R')] + consulta(
        SCAR, ADAO, 'contarCarrito(cn, cedula)', 'SELECT COUNT(*) FROM Asientos WHERE ReservadoPor = ?', 'n ≤ 20',
        'dentro del máximo (CAR-002)') + [
        (SCAR, SCAR, 'commit; ver(sesion)'), (SCAR, CARR, 'CarritoDto (asientos, precios y vencimiento)', 'R')] + ok(
        CARR, RC, RV, 'USUARIO', 'CarritoModelo', 'muestra el carrito; quitar o vaciar libera la reserva'))

    OV, OC_ = vc('COMPRA')
    FR, SVEN = 'FACTURA_RECURSO', 'SERVICIO_VENTA'
    FDAO, CALC = 'FACTURA_DAO', 'CALCULADORA_FACTURA'
    compra_ini = [('USUARIO', OV, 'escribe los ocupantes y confirma la compra'), (OV, OC_, 'comprar(CompraModelo)'),
                  (OC_, CLI, 'comprar(formaPago, plazo, ocupantes, moneda)')] + peticion(
        FR, 'POST /api/facturas', 'comprar(SolicitudCompraDto)') + [
        (FR, SVEN, 'comprar(sesion, solicitud)'),
        (SVEN, SVEN, 'formaPago (FAC-002), plazo 3-18 (FAC-006), comprador (solo ADMIN a otro)')]
    D[7] = ('USUARIO', [OV, OC_, CLI, FIL, GT, FR, SVEN, CALC, ADAO, FDAO, CFR, CBR, WSF, WSB, BD], compra_ini + [
        (SVEN, ADAO, 'apartar(cn, asientos, cedula, FAC-…): saga 1'),
        (ADAO, BD, 'UPDATE Asientos SET ReservadoPor = FAC-… (CAR-001 / CAR-003)'),
        (SVEN, CALC, 'totales(items, forma)'), (CALC, SVEN, 'subtotal, 12 % EFECTIVO, IVA 15 %, total', 'R')] + remoto(
        CFR, WSF, 'decrementar(localidad, cantidad, FAC-…): saga 2 (ECUD12)', 'POST /api/localidades/{codigo}/decrementar',
        'disponibilidad (FIFA-003 si no alcanza)') + remoto(
        CBR, WSB, 'crearCredito(cedula, total, plazo, FAC-…) o crearCobro(cuenta, total, …, 15): saga 3',
        'POST /api/creditos o POST /api/cobros-qr', 'Credito con tabla o Cobro con token (CRE-001/002)') + [
        (SVEN, FDAO, 'insertar(cn, factura) e insertarDetalle(cn, …) con ocupantes: saga 4'),
        (FDAO, BD, 'INSERT Facturas, DetallesFactura'),
        (SVEN, ADAO, 'vender(cn, FAC-…) (EFECTIVO y CREDITO)'), (ADAO, BD, 'UPDATE Asientos SET VENDIDO; commit'),
        (SVEN, SVEN, 'si un paso falló: compensar (anular en el banco, reintegrar en la FIFA, asientos al carrito)'),
        (SVEN, FR, 'FacturaDto (PAGADA o PENDIENTE_QR)', 'R')] + ok(
        FR, OC_, OV, 'USUARIO', 'FacturaModelo', 'muestra la factura; con QR pasa a pagar (ECUD8)'))

    QV, QC = vc('PAGO_QR')
    QR, SPQ = 'PAGO_QR_RECURSO', 'SERVICIO_PAGO_QR'
    D[8] = ('CLIENTE', [QV, QC, CLI, FIL, GT, QR, SPQ, FDAO, ADAO, CBR, WSB, BD], [
        ('CLIENTE', QV, 'abre el cobro de su factura pendiente'), (QV, QC, 'verCobro(token)'), (QC, CLI, 'cobro(token)')] + peticion(
        QR, 'GET /api/pagos-qr/{token}', 'buscar(token)') + [(QR, SPQ, 'cobro(token)')] + consulta(
        SPQ, FDAO, 'buscarPorToken(cn, token)', 'SELECT … FROM Facturas WHERE TokenQr = ?', 'factura PENDIENTE_QR',
        'Factura (FAC-005 si no)') + remoto(CBR, WSB, 'cobro(token)', 'GET /api/cobros-qr/{token}', 'importe, estado y vencimiento') + [
        (SPQ, QR, 'CobroQrDto (y /imagen: PNG del QR)', 'R'), (QR, CLI, JSON200, 'R'), (CLI, QC, 'cobro e imagen', 'R'),
        (QC, QV, 'cobro y cuentas del cliente (GET /api/cuentas-bancarias)', 'R'),
        ('CLIENTE', QV, 'elige la cuenta de origen y confirma'), (QV, QC, 'pagar(cuenta)'),
        (QC, CLI, 'POST /api/pagos-qr/{token}/pagar {cuentaOrigen, claveIdempotencia}'),
        (CLI, QR, 'pagar(token, SolicitudPagoQrDto) (mismo filtro @Protegido)'), (QR, SPQ, 'pagar(token, sesion, solicitud)')] + remoto(
        CBR, WSB, 'pagarCobro(token, cuenta, cedula, clave) (ECUD15)', 'POST /api/cobros-qr/{token}/pagar',
        'Pago (QR-002/003, CTA-002 si falla)') + [
        (SPQ, SPQ, 'confirmar(numero): la factura pasa a PAGADA'),
        (SPQ, FDAO, 'resolver(cn, numero, PAGADA)'), (FDAO, BD, 'UPDATE Facturas SET PAGADA'),
        (SPQ, ADAO, 'vender(cn, numero)'), (ADAO, BD, 'UPDATE Asientos SET VENDIDO; commit'),
        (SPQ, QR, 'PagoQrDto (saldo, fecha, factura PAGADA)', 'R')] + ok(
        QR, QC, QV, 'CLIENTE', 'PagoModelo', 'muestra el comprobante'))

    FV, FCt = vc('FACTURAS')
    SCON = 'SERVICIO_CONVERSION'
    D[9] = ('USUARIO', [FV, FCt, CLI, FIL, GT, FR, SVEN, FDAO, SCON, FC, CBR, APIF, WSB, BD], [
        ('USUARIO', FV, 'elige una factura y una moneda'), (FV, FCt, 'verFactura(numero, moneda)'),
        (FCt, CLI, 'factura(numero, moneda)')] + peticion(
        FR, 'GET /api/facturas/{numero}?moneda=', 'buscar(numero, moneda)') + [(FR, SVEN, 'factura(numero, sesion, moneda)')] + consulta(
        SVEN, FDAO, 'buscar(cn, numero)', 'SELECT … FROM Facturas JOIN DetallesFactura', 'factura y detalles',
        'Factura (FAC-001 si no existe o es ajena)') + [
        (SVEN, SCON, 'convertir(total, moneda) (CNV-001 si no es USD, MXN, CAD o EUR)'),
        (SCON, SCON, 'tasa en la caché de 30 min?'), (SCON, FC, 'obtener(USD, moneda)'),
        (FC, APIF, 'GET https://api.frankfurter.dev/v1/latest?base=USD'), (APIF, FC, 'JSON con la tasa', 'R'),
        (FC, SCON, 'Tasa (EXT-001 si no responde)', 'R'), (SCON, SVEN, 'Conversion', 'R'),
        (SVEN, FR, 'FacturaDto con el total convertido', 'R'), (FR, CLI, JSON200, 'R'), (CLI, FCt, 'FacturaModelo', 'R'),
        (FCt, FV, 'detalle', 'R'), ('USUARIO', FV, 'abre la tabla de amortización (pago a crédito)'),
        (FV, FCt, 'verAmortizacion(numero)'), (FCt, CLI, 'GET /api/facturas/{numero}/amortizacion'),
        (CLI, FR, 'amortizacion(numero) (mismo filtro @Protegido)'), (FR, SVEN, 'amortizacion(numero, sesion)'),
        (SVEN, SVEN, 'la factura es CREDITO (FAC-004 si no)')] + remoto(
        CBR, WSB, 'credito(codigo) (ECUD14)', 'GET /api/creditos/{codigo}', 'Credito con sus cuotas') + [
        (SVEN, FR, 'DatosBanco.Credito', 'R')] + ok(
        FR, FCt, FV, 'USUARIO', 'AmortizacionModelo', 'muestra cuota, interés, capital y saldo'))

    XV, XC = vc('MAPA')
    MR, SME = 'MAPA_ESTADIOS_RECURSO', 'SERVICIO_MAPA_ESTADIOS'
    D[10] = ('USUARIO', [XV, XC, CLI, FIL, GT, MR, SME, EDAO, OC, APIO, BD], [
        ('USUARIO', XV, 'abre el mapa de estadios'), (XV, XC, 'estadios()'), (XC, CLI, 'estadios()')] + peticion(
        MR, 'GET /api/mapa-estadios/estadios', 'estadios()') + [(MR, SME, 'estadios()')] + consulta(
        SME, EDAO, 'listar(cn) y puntosPartida(cn)', 'SELECT … FROM Estadios, PuntosPartida', '16 estadios',
        'estadios con coordenadas y punto sugerido') + [
        (SME, MR, 'List<EstadioMapaDto>', 'R'), (MR, CLI, JSON200, 'R'), (CLI, XC, 'estadios', 'R'),
        (XC, XV, 'marcadores sobre teselas de OpenStreetMap', 'R'),
        ('USUARIO', XV, 'elige estadio y punto de partida (GPS, sugerido o a mano)'), (XV, XC, 'ruta(estadio, lat, lon)'),
        (XC, CLI, 'GET /api/mapa-estadios/ruta?estadio=&lat=&lon='), (CLI, MR, 'ruta(estadio, lat, lon) (mismo filtro)'),
        (MR, SME, 'calcularRuta(estadio, lat, lon)'),
        (SME, SME, 'latitud −90..90 y longitud −180..180 (DATA-001); estadio con ubicación (EST-001)'),
        (SME, OC, 'calcular(latO, lonO, latD, lonD)'), (OC, APIO, 'GET /route/v1/driving/{lon,lat;lon,lat}'),
        (APIO, OC, 'JSON con distancia, duración, geometría y pasos', 'R'),
        (OC, SME, 'List<AlternativaRutaDto> (EXT-004 si no responde)', 'R'), (SME, MR, 'RutaEstadioDto', 'R')] + ok(
        MR, XC, XV, 'USUARIO', 'RutaModelo', 'dibuja la ruta (la consola lista los pasos)'))

    # ---------------- Federación FIFA
    FPR, SPAR, FLD, FPD = 'PARTIDO_RECURSO_FIFA', 'SERVICIO_PARTIDO', 'LOCALIDAD_DAO_FIFA', 'PARTIDO_DAO_FIFA'
    D[11] = ('TICKETPREMIUM', [FCA, FPR, SPAR, FPD, FLD, BDF], api(
        'la Federación', FPR, 'GET /api/partidos/{codigo}/localidades', 'localidades(codigo)') + [
        (FPR, SPAR, 'localidades(codigo)')] + consulta(
        SPAR, FPD, 'buscar(cn, codigo)', 'SELECT … FROM PartidosFutbol WHERE Codigo = ?', 'fila del partido',
        'PartidoFutbol (FIFA-001 si no existe)', BDF) + consulta(
        SPAR, FLD, 'conDisponibilidad(cn, partido)', 'SELECT … FROM LocalidadesPartido WHERE PartidoCodigo = ?',
        '5 localidades', 'List<LocalidadPartido>', BDF) + [(SPAR, FPR, 'localidades con precio base y disponibles', 'R')] +
        ok_api(FPR, 'List<LocalidadDto>'))

    LR, SDIS = 'LOCALIDAD_RECURSO_FIFA', 'SERVICIO_DISPONIBILIDAD'
    dec = api('la Federación', LR, 'POST /api/localidades/{codigo}/decrementar {cantidad, referencia}',
              'decrementar(codigo, SolicitudDisponibilidadDto)') + [
        (LR, SDIS, 'decrementar(localidad, cantidad, referencia)'),
        (SDIS, SDIS, 'código, cantidad > 0 y referencia válidos (DATA-001); Transaccion.ejecutar')] + consulta(
        SDIS, FLD, 'buscarBloqueando(cn, codigo)', 'SELECT … FROM LocalidadesPartido WHERE Codigo = ? FOR UPDATE',
        'fila bloqueada', 'LocalidadPartido (FIFA-002 si no existe)', BDF) + consulta(
        SDIS, FLD, 'movimiento(cn, referencia, codigo, DEC)', 'SELECT Cantidad FROM MovimientosDisponibilidad WHERE Referencia = ?',
        'sin fila', 'null: referencia nueva (si existe con la misma cantidad, se devuelve el resultado anterior)', BDF)
    D[12] = ('TICKETPREMIUM', [FCA, LR, SDIS, FLD, BDF], dec + [
        (SDIS, FLD, 'decrementar(cn, codigo, cantidad)'),
        (FLD, BDF, 'UPDATE LocalidadesPartido SET Disponibles -= ? WHERE Disponibles >= ?'), (BDF, FLD, '1 fila', 'R'),
        (FLD, SDIS, 'nueva disponibilidad (null → FIFA-003)', 'R'),
        (SDIS, FLD, 'registrarMovimiento(cn, referencia, codigo, DEC, cantidad)'),
        (FLD, BDF, 'INSERT MovimientosDisponibilidad (DEC); commit'),
        (SDIS, LR, 'ResultadoDisponibilidad', 'R')] + ok_api(LR, 'DisponibilidadDto') + [
        ('TICKETPREMIUM', 'TICKETPREMIUM', 'si la venta se anula: POST /reintegrar con la misma referencia (movimiento REI)')])

    # ---------------- Core bancario
    BCR, SCRE, BCD, KDAO = 'CLIENTE_RECURSO_BANCO', 'SERVICIO_CREDITO', 'CLIENTE_DAO_BANCO', 'CREDITO_DAO'
    D[13] = ('TICKETPREMIUM', [FCA, BCR, SCRE, BCD, BDB], api(
        'TicketPremium en el banco', BCR, 'GET /api/clientes/{cedula}/sujeto-credito', 'sujetoCredito(cedula)') + [
        (BCR, SCRE, 'evaluar(cedula)')] + consulta(
        SCRE, BCD, 'buscarPorCedula(cn, cedula)', 'SELECT … FROM Clientes WHERE Cedula = ?', 'fila del cliente',
        'Cliente (CLI-001 si no existe)', BDB) + consulta(
        SCRE, BCD, 'reglas(cn, cliente)', 'SELECT depósitos y retiros de 3 meses, último depósito y créditos ACTIVO',
        'agregados', 'DatosReglas', BDB) + [
        (SCRE, SCRE, 'ACTIVO, depósito en el último mes, no hombre < 25, sin crédito ACTIVO'),
        (SCRE, SCRE, 'montoMaximo = (prom. depósitos − prom. retiros) × 30 % × 6'),
        (SCRE, BCR, 'EvaluacionCredito (sujeto, motivos, montoMaximo)', 'R')] + ok_api(BCR, 'EvaluacionDto'))

    KR, CAM = 'CREDITO_RECURSO', 'CALCULADORA_AMORTIZACION'
    otorgar = api('TicketPremium en el banco', KR, 'POST /api/creditos {cedula, monto, plazoMeses, referencia}',
                  'otorgar(SolicitudCreditoDto)') + [
        (KR, SCRE, 'otorgar(cedula, monto, plazo, referencia)'),
        (SCRE, SCRE, 'cédula, importe (MOV-001) y plazo 3-18 (CRE-003); Transaccion.ejecutar')] + consulta(
        SCRE, BCD, 'buscarBloqueando(cn, cedula)', 'SELECT … FROM Clientes … FOR UPDATE', 'fila bloqueada', 'Cliente', BDB) + consulta(
        SCRE, KDAO, 'buscarPorReferencia(cn, referencia)', 'SELECT … FROM Creditos WHERE Referencia = ?', 'sin fila',
        'null: referencia nueva (si existe, devuelve el mismo crédito)', BDB) + [
        (SCRE, SCRE, 'aprobar: evaluar como ECUD13; sujeto (CRE-001) y monto ≤ máximo (CRE-002)')]
    D[14] = ('TICKETPREMIUM', [FCA, KR, SCRE, CAM, BCD, KDAO, BDB], otorgar + [
        (SCRE, CAM, 'tabla(monto, plazo, 16.5 %, hoy)'), (CAM, SCRE, 'cuotas de valor fijo', 'R'),
        (SCRE, KDAO, 'insertar(cn, cliente, monto, plazo, tasa, referencia)'), (KDAO, BDB, 'INSERT Creditos (ACTIVO)'),
        (SCRE, KDAO, 'insertarCuota(cn, credito, cuota) × plazo'), (KDAO, BDB, 'INSERT Amortizaciones; commit'),
        (SCRE, KR, 'Credito con su tabla de amortización', 'R')] + ok_api(KR, 'CreditoDto') + [
        ('TICKETPREMIUM', 'TICKETPREMIUM', 'si la saga falla: PUT /api/creditos/{codigo}/anular → ANULADO')])

    QBR, SCQ, QDAO, CUD, GQR = 'COBRO_QR_RECURSO', 'SERVICIO_COBRO_QR', 'COBRO_QR_DAO', 'CUENTA_DAO', 'GENERADOR_QR'
    pago = api('TicketPremium en el banco', QBR, 'POST /api/cobros-qr/{token}/pagar {cuentaOrigen, cedula, claveIdempotencia}',
               'pagar(token, SolicitudPagoDto)') + [
        (QBR, SCQ, 'pagar(token, cuentaOrigen, cedula, clave)'),
        (SCQ, SCQ, 'token, cuenta, cédula y clave válidos; Transaccion.ejecutar')] + consulta(
        SCQ, QDAO, 'buscarBloqueando(cn, token)', 'SELECT … FROM CobrosQr … FOR UPDATE', 'cobro bloqueado',
        'CobroQr (QR-001 si no existe)', BDB) + consulta(
        SCQ, QDAO, 'pagoPorClave(cn, clave)', 'SELECT … FROM PagosQr WHERE ClaveIdempotencia = ?', 'sin fila',
        'null: pago nuevo (si existe, devuelve el mismo pago)', BDB) + [
        (SCQ, SCQ, 'cobrar: PENDIENTE y vigente (QR-002/003); cuenta distinta de la que cobra (QR-005)')] + consulta(
        SCQ, CUD, 'buscarBloqueando(cn, cuentaOrigen) y (cn, cuentaDestino)', 'SELECT … FROM Cuentas … FOR UPDATE',
        '2 cuentas bloqueadas', 'cuenta propia (CTA-001) y saldo ≥ importe (CTA-002)', BDB)
    D[15] = ('TICKETPREMIUM', [FCA, QBR, SCQ, GQR, QDAO, CUD, BDB], api(
        'TicketPremium en el banco', QBR, 'POST /api/cobros-qr {cuentaDestino, importe, concepto, referencia, minutos}',
        'crear(SolicitudCobroDto)') + [
        (QBR, SCQ, 'crear(cuentaDestino, importe, concepto, referencia, minutos)')] + consulta(
        SCQ, QDAO, 'buscarPorReferencia(cn, referencia)', 'SELECT … FROM CobrosQr WHERE Referencia = ?', 'sin fila',
        'referencia nueva', BDB) + [
        (SCQ, QDAO, 'insertar(cn, token aleatorio, cuenta, importe, …, vence)'), (QDAO, BDB, 'INSERT CobrosQr (PENDIENTE)'),
        (SCQ, QBR, 'CobroQr', 'R')] + ok_api(QBR, 'CobroQrDto (token y vencimiento)') + [
        ('TICKETPREMIUM', QBR, 'GET /api/cobros-qr/{token}/imagen (X-Clave-Api)'), (QBR, SCQ, 'imagen(token)'),
        (SCQ, GQR, 'png(contenido del cobro)'), (GQR, SCQ, 'PNG 300 × 300 (ZXing)', 'R'),
        (SCQ, QBR, 'byte[]', 'R'), (QBR, 'TICKETPREMIUM', 'HTTP 200 image/png', 'R')] + pago + [
        (SCQ, CUD, 'sumar(cn, origen, −importe) y registrarMovimiento(cn, origen, PQR, importe)'),
        (CUD, BDB, 'UPDATE Cuentas; INSERT Movimientos (PQR)'),
        (SCQ, CUD, 'sumar(cn, destino, +importe) y registrarMovimiento(cn, destino, CQR, importe)'),
        (CUD, BDB, 'UPDATE Cuentas; INSERT Movimientos (CQR)'),
        (SCQ, QDAO, 'insertarPago(cn, pago) y marcarPagado(cn, token)'), (QDAO, BDB, 'INSERT PagosQr; UPDATE CobrosQr PAGADO; commit'),
        (SCQ, QBR, 'PagoQr (movimientos y saldo)', 'R')] + ok_api(QBR, 'PagoQrDto'))

    # ---------------- Extendidos de error
    D[18] = ('USUARIO', [LV, LC, CLI, AR, SA, CDAO, BD], login + [
        (SA, SA, 'BCrypt.checkpw(clave, passwordHash) = false')] + falla(
        [SA, AR], 'AUTH-001', LC, LV, 'USUARIO', 'la clave no coincide (no se dice cuál dato falló)'))
    D[19] = ('USUARIO', [RV, RC, CLI, FIL, GT, CARR, SCAR, ADAO, BD], reserva + [
        (BD, ADAO, '0 filas: otro usuario lo reservó o lo compró', 'R'), (ADAO, SCAR, 'false', 'R')] + consulta(
        SCAR, ADAO, 'buscar(cn, codigo)', 'SELECT … FROM Asientos WHERE Codigo = ?', 'RESERVADO por otro',
        'no está a nombre del usuario') + falla(
        [SCAR, CARR], 'ASI-002', RC, RV, 'USUARIO', 'el asiento no está disponible', rollback=SCAR))
    D[20] = ('CLIENTE', [QV, QC, CLI, FIL, GT, QR, SPQ, FDAO, CBR, WSB, BD], [
        ('CLIENTE', QV, 'elige la cuenta de origen y confirma el pago'), (QV, QC, 'pagar(cuenta)')] + [
        (QC, CLI, 'pagar(token, cuenta, claveIdempotencia)')] + peticion(
        QR, 'POST /api/pagos-qr/{token}/pagar', 'pagar(token, SolicitudPagoQrDto)') + [
        (QR, SPQ, 'pagar(token, sesion, solicitud)')] + consulta(
        SPQ, FDAO, 'buscarPorToken(cn, token)', 'SELECT … FROM Facturas WHERE TokenQr = ?', 'factura PENDIENTE_QR', 'Factura') + [
        (SPQ, CBR, 'pagarCobro(token, cuenta, cedula, clave)'), (CBR, WSB, 'POST /api/cobros-qr/{token}/pagar (X-Clave-Api)'),
        (WSB, WSB, 'saldo de la cuenta < importe: rollback'),
        (WSB, CBR, 'HTTP 409 JSON {codigo: CTA-002}', 'R'), (CBR, SPQ, 'ExcepcionRemota CTA-002', 'R')] + falla(
        [SPQ, QR], 'CTA-002', QC, QV, 'CLIENTE', 'reenvía el código del banco; la factura sigue PENDIENTE_QR'))
    D[21] = ('USUARIO', [OV, OC_, CLI, FIL, GT, FR, SVEN, ADAO, CFR, WSF, BD], compra_ini + [
        (SVEN, ADAO, 'apartar(cn, asientos, cedula, FAC-…): saga 1'),
        (ADAO, BD, 'UPDATE Asientos SET ReservadoPor = FAC-…'),
        (SVEN, CFR, 'decrementar(localidad, cantidad, FAC-…): saga 2'),
        (CFR, WSF, 'POST /api/localidades/{codigo}/decrementar (X-Clave-Api)'),
        (CFR, CFR, 'sin respuesta en 40 s: throw ExcepcionServicio(INT-001)'), (CFR, SVEN, 'ExcepcionServicio INT-001', 'R'),
        (SVEN, CFR, 'compensar: reintegrar(localidad, cantidad, FAC-…) (idempotente; si falla, lo reintenta la conciliación)'),
        (SVEN, ADAO, 'devolverAlCarrito(cn, FAC-…, cedula)'), (ADAO, BD, 'UPDATE Asientos SET ReservadoPor = cédula')] + falla(
        [SVEN, FR], 'INT-001', OC_, OV, 'USUARIO', 'la Federación no respondió'))
    return D


TITULO = {18: 'acceso denegado por credenciales', 19: 'asiento no disponible',
          20: 'pago QR con saldo insuficiente', 21: 'Federación no disponible en la compra'}


def main():
    carpeta = AQUI / 'specs' / 'secuencia' / 'PG21'
    carpeta.mkdir(parents=True, exist_ok=True)
    for f in carpeta.glob('DS_*.txt'):
        f.unlink()
    nombres = {int(c['id'][4:]): c['nombre'] for c in casos()}
    D = definir()
    assert sorted(D) == list(range(1, 16)) + [18, 19, 20, 21]
    for n, (actor, partes, mensajes) in sorted(D.items()):
        nombre = diagrama(f'ECUD{n}', nombres[n]).replace('CU_', 'DS_', 1)
        titulo = f'DS{n}: {nombres[n]}' + (f' ({TITULO[n]})' if n in TITULO else '')
        (carpeta / f'{nombre}.txt').write_text(base.spec(titulo, [actor] + partes, mensajes), encoding='utf8')
    print(len(D), 'specs en', carpeta)


if __name__ == '__main__':
    main()
