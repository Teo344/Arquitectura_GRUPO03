TicketPremium FIFA 2026 - pg2.1 RESTful Java - Bases de datos (SQL Server)
==========================================================================

Tres sistemas, tres bases separadas en SQL Server (las mismas que usa la versión .NET):

  banco/          BancoDB          Core bancario: clientes, cuentas, crédito directo y pago QR   (WS_BANCO_JAVA_REST)
  fifa/           FifaDB           Federación: partidos y disponibilidad por localidad          (WS_FIFA_JAVA_REST)
  ticketpremium/  TicketPremiumDB  Comercializadora: catálogos, clientes, carrito y facturas     (WS_TICKETPREMIUM_JAVA_REST)
  originales/     scripts del enunciado (T-SQL), sin cambios

Orden en cada carpeta (con un usuario sysadmin; en SSMS, DBeaver o sqlcmd):
  01_crea_bd.sql        BORRA y crea la base (solo la propia)
  02_carga_datos.sql    datos de prueba
  00_usuario_local.sql  login de la aplicación (usr_banco, usr_fifa, usr_ticket); cambiar la clave antes
                        de ejecutarlo y poner la misma en db.properties del servidor
  03_consultas.sql      comprobaciones (solo SELECT)

  Con sqlcmd (instancia local .\SQLEXPRESS01, autenticación de Windows):
    sqlcmd -S .\SQLEXPRESS01 -E -C -f 65001 -i "banco\01_crea_bd.sql"      (y así cada script)

  El servidor Java se conecta por TCP (jdbc:sqlserver://127.0.0.1:1433): en SQL Server Configuration Manager
  habilitar TCP/IP de la instancia con el puerto 1433 y reiniciar el servicio.
  En la nube (AWS RDS SQL Server) se usa el túnel SSM: .\aws-bdd.ps1 tunel sqlserver  -> 127.0.0.1:1434.

Cambios respecto a los scripts del enunciado (detalle en el encabezado de cada 01_crea_bd.sql)
  BancoDB          Creditos + Referencia; Amortizaciones + InteresPagado, CapitalPagado y Saldo;
                   tablas nuevas CobrosQr y PagosQr (pago con código QR); tipos de movimiento DEP, RET, PQR, CQR
  FifaDB           LocalidadesPartido.Capacidad es la disponibilidad (CHECK >= 0); tabla nueva
                   MovimientosDisponibilidad (decrementos y reintegros por factura, sin repetirse)
  TicketPremiumDB  Estadios + Latitud y Longitud; tabla nueva PuntosPartida; Asientos + ReservadoPor;
                   Facturas + Estado, CreditoCodigo, PlazoMeses, TokenQr, VenceQr y VendedorCedula;
                   DetallesFactura + OcupanteNombre y OcupanteCedula
  Datos            nombres con errores de codificación corregidos (Canadá, Haití, Panamá); TicketPremium
                   usa la misma lista de 104 partidos que la FIFA; fechas proyectadas a junio-julio 2030
                   para la demostración (las de 2026 ya pasaron y no se venden partidos ya jugados)

Usuarios de TicketPremium (BCrypt)
  ADMIN    1712345675  monster@ticketpremium.com  Admin123*
  CLIENTE  resto de cédulas                       Cliente123*

Clientes de prueba del crédito (BancoDB; las reglas dependen de la fecha de carga)
  1718765439 Maria Garcia   sujeto, máximo 2160.00
  1712345678 Juan Perez     sujeto, máximo 2700.00
  1712345679 Maria Gomez    sujeto, máximo 1440.00
  1712345682 Carlos Ruiz    sujeto, máximo  360.00
  1712345683 Ana Clienta    sujeto, máximo  180.00 (una compra normal lo excede)
  1709876542 Carlos Lopez   no: crédito activo
  1712345691 Pedro Usuario  no: sin depósito en el último mes
  1712345680 Pedro Ramirez  no: hombre menor de 25
  1712345681 Ana Lopez      no: cliente INACTIVO
  1712345675 (admin)        no existe en el banco
  Cuenta de TicketPremium S.A. que recibe los pagos QR: 90000001.
Si se demuestra semanas después de cargar, volver a ejecutar banco/01 y banco/02.

Verificación hecha (2026-12-19, SQL Server 16 Express local)
  - Los cuatro scripts de cada base se ejecutan sin errores con sqlcmd.
  - Las 100 sentencias SQL de los DAO de los tres servidores compilan contra estas bases (SET NOEXEC ON):
    ninguna tabla ni columna faltante.
