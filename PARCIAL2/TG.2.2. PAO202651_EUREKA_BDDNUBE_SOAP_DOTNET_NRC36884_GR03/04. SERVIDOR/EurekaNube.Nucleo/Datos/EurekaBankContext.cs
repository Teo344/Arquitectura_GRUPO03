using System;
using System.Collections.Generic;
using EurekaNube.Nucleo.Datos.Entidades;
using Microsoft.EntityFrameworkCore;

namespace EurekaNube.Nucleo.Datos;

public partial class EurekaBankContext : DbContext
{
    public EurekaBankContext(DbContextOptions<EurekaBankContext> options)
        : base(options)
    {
    }

    public virtual DbSet<Agencias> Agencias { get; set; }

    public virtual DbSet<Asignado> Asignado { get; set; }

    public virtual DbSet<Cliente> Cliente { get; set; }

    public virtual DbSet<Cuenta> Cuenta { get; set; }

    public virtual DbSet<Empleado> Empleado { get; set; }

    public virtual DbSet<Establecimientos> Establecimientos { get; set; }

    public virtual DbSet<Logsession> Logsession { get; set; }

    public virtual DbSet<Moneda> Moneda { get; set; }

    public virtual DbSet<Movimiento> Movimiento { get; set; }

    public virtual DbSet<PagosQr> PagosQr { get; set; }

    public virtual DbSet<SolicitudesQr> SolicitudesQr { get; set; }

    public virtual DbSet<Sucursal> Sucursal { get; set; }

    public virtual DbSet<Tipomovimiento> Tipomovimiento { get; set; }

    public virtual DbSet<Usuario> Usuario { get; set; }

    public virtual DbSet<UsuarioCliente> UsuarioCliente { get; set; }

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.UseCollation("Latin1_General_100_CI_AI_SC_UTF8");

        modelBuilder.Entity<Agencias>(entity =>
        {
            entity.HasKey(e => e.IdAgencia).HasName("pk_agencias");

            entity.ToTable("agencias");

            entity.HasIndex(e => e.Estado, "idx_agencia_estado");

            entity.HasIndex(e => e.Codigo, "uq_agencia_codigo").IsUnique();

            entity.Property(e => e.IdAgencia).HasColumnName("id_agencia");
            entity.Property(e => e.Ciudad)
                .HasMaxLength(80)
                .IsUnicode(false)
                .HasColumnName("ciudad");
            entity.Property(e => e.Codigo)
                .HasMaxLength(15)
                .IsUnicode(false)
                .HasColumnName("codigo");
            entity.Property(e => e.Correo)
                .HasMaxLength(120)
                .IsUnicode(false)
                .HasColumnName("correo");
            entity.Property(e => e.Direccion)
                .HasMaxLength(200)
                .IsUnicode(false)
                .HasColumnName("direccion");
            entity.Property(e => e.Estado)
                .HasMaxLength(10)
                .IsUnicode(false)
                .HasDefaultValue("ACTIVA", "df_agencia_estado")
                .HasColumnName("estado");
            entity.Property(e => e.FechaRegistro)
                .HasDefaultValueSql("(getdate())", "df_agencia_registro")
                .HasColumnType("datetime")
                .HasColumnName("fecha_registro");
            entity.Property(e => e.Horario)
                .HasMaxLength(150)
                .IsUnicode(false)
                .HasColumnName("horario");
            entity.Property(e => e.Latitud)
                .HasColumnType("decimal(10, 7)")
                .HasColumnName("latitud");
            entity.Property(e => e.Longitud)
                .HasColumnType("decimal(10, 7)")
                .HasColumnName("longitud");
            entity.Property(e => e.Nombre)
                .HasMaxLength(100)
                .IsUnicode(false)
                .HasColumnName("nombre");
            entity.Property(e => e.Provincia)
                .HasMaxLength(80)
                .IsUnicode(false)
                .HasColumnName("provincia");
            entity.Property(e => e.Servicios)
                .HasMaxLength(500)
                .IsUnicode(false)
                .HasColumnName("servicios");
            entity.Property(e => e.Telefono)
                .HasMaxLength(20)
                .IsUnicode(false)
                .HasColumnName("telefono");
        });

        modelBuilder.Entity<Asignado>(entity =>
        {
            entity.HasKey(e => e.ChrAsigcodigo).HasName("pk_asignado");

            entity.ToTable("asignado");

            entity.Property(e => e.ChrAsigcodigo)
                .HasMaxLength(6)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_asigcodigo");
            entity.Property(e => e.ChrEmplcodigo)
                .HasMaxLength(4)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_emplcodigo");
            entity.Property(e => e.ChrSucucodigo)
                .HasMaxLength(3)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_sucucodigo");
            entity.Property(e => e.DttAsigfechaalta).HasColumnName("dtt_asigfechaalta");
            entity.Property(e => e.DttAsigfechabaja).HasColumnName("dtt_asigfechabaja");

            entity.HasOne(d => d.ChrEmplcodigoNavigation).WithMany(p => p.Asignado)
                .HasForeignKey(d => d.ChrEmplcodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_asignado_empleado");

            entity.HasOne(d => d.ChrSucucodigoNavigation).WithMany(p => p.Asignado)
                .HasForeignKey(d => d.ChrSucucodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_asignado_sucursal");
        });

        modelBuilder.Entity<Cliente>(entity =>
        {
            entity.HasKey(e => e.ChrCliecodigo).HasName("pk_cliente");

            entity.ToTable("cliente");

            entity.Property(e => e.ChrCliecodigo)
                .HasMaxLength(5)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_cliecodigo");
            entity.Property(e => e.ChrCliedni)
                .HasMaxLength(10)
                .IsUnicode(false)
                .HasColumnName("chr_cliedni");
            entity.Property(e => e.VchClieciudad)
                .HasMaxLength(30)
                .IsUnicode(false)
                .HasColumnName("vch_clieciudad");
            entity.Property(e => e.VchCliedireccion)
                .HasMaxLength(50)
                .IsUnicode(false)
                .HasColumnName("vch_cliedireccion");
            entity.Property(e => e.VchClieemail)
                .HasMaxLength(50)
                .IsUnicode(false)
                .HasColumnName("vch_clieemail");
            entity.Property(e => e.VchCliematerno)
                .HasMaxLength(25)
                .IsUnicode(false)
                .HasColumnName("vch_cliematerno");
            entity.Property(e => e.VchClienombre)
                .HasMaxLength(30)
                .IsUnicode(false)
                .HasColumnName("vch_clienombre");
            entity.Property(e => e.VchCliepaterno)
                .HasMaxLength(25)
                .IsUnicode(false)
                .HasColumnName("vch_cliepaterno");
            entity.Property(e => e.VchClietelefono)
                .HasMaxLength(20)
                .IsUnicode(false)
                .HasColumnName("vch_clietelefono");
        });

        modelBuilder.Entity<Cuenta>(entity =>
        {
            entity.HasKey(e => e.ChrCuencodigo).HasName("pk_cuenta");

            entity.ToTable("cuenta");

            entity.Property(e => e.ChrCuencodigo)
                .HasMaxLength(8)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_cuencodigo");
            entity.Property(e => e.ChrCliecodigo)
                .HasMaxLength(5)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_cliecodigo");
            entity.Property(e => e.ChrCuenclave)
                .HasMaxLength(6)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_cuenclave");
            entity.Property(e => e.ChrEmplcreacuenta)
                .HasMaxLength(4)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_emplcreacuenta");
            entity.Property(e => e.ChrMonecodigo)
                .HasMaxLength(2)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_monecodigo");
            entity.Property(e => e.ChrSucucodigo)
                .HasMaxLength(3)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_sucucodigo");
            entity.Property(e => e.DecCuensaldo)
                .HasColumnType("decimal(12, 2)")
                .HasColumnName("dec_cuensaldo");
            entity.Property(e => e.DttCuenfechacreacion).HasColumnName("dtt_cuenfechacreacion");
            entity.Property(e => e.IntCuencontmov).HasColumnName("int_cuencontmov");
            entity.Property(e => e.VchCuenestado)
                .HasMaxLength(15)
                .IsUnicode(false)
                .HasDefaultValue("ACTIVO", "df_cuenta_estado")
                .HasColumnName("vch_cuenestado");

            entity.HasOne(d => d.ChrCliecodigoNavigation).WithMany(p => p.Cuenta)
                .HasForeignKey(d => d.ChrCliecodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_cuenta_cliente");

            entity.HasOne(d => d.ChrEmplcreacuentaNavigation).WithMany(p => p.Cuenta)
                .HasForeignKey(d => d.ChrEmplcreacuenta)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_cuenta_empleado");

            entity.HasOne(d => d.ChrMonecodigoNavigation).WithMany(p => p.Cuenta)
                .HasForeignKey(d => d.ChrMonecodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_cuenta_moneda");

            entity.HasOne(d => d.ChrSucucodigoNavigation).WithMany(p => p.Cuenta)
                .HasForeignKey(d => d.ChrSucucodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_cuenta_sucursal");
        });

        modelBuilder.Entity<Empleado>(entity =>
        {
            entity.HasKey(e => e.ChrEmplcodigo).HasName("pk_empleado");

            entity.ToTable("empleado");

            entity.Property(e => e.ChrEmplcodigo)
                .HasMaxLength(4)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_emplcodigo");
            entity.Property(e => e.VchEmplciudad)
                .HasMaxLength(30)
                .IsUnicode(false)
                .HasColumnName("vch_emplciudad");
            entity.Property(e => e.VchEmpldireccion)
                .HasMaxLength(50)
                .IsUnicode(false)
                .HasColumnName("vch_empldireccion");
            entity.Property(e => e.VchEmplmaterno)
                .HasMaxLength(25)
                .IsUnicode(false)
                .HasColumnName("vch_emplmaterno");
            entity.Property(e => e.VchEmplnombre)
                .HasMaxLength(30)
                .IsUnicode(false)
                .HasColumnName("vch_emplnombre");
            entity.Property(e => e.VchEmplpaterno)
                .HasMaxLength(25)
                .IsUnicode(false)
                .HasColumnName("vch_emplpaterno");
        });

        modelBuilder.Entity<Establecimientos>(entity =>
        {
            entity.HasKey(e => e.IdEstablecimiento).HasName("pk_establecimientos");

            entity.ToTable("establecimientos");

            entity.HasIndex(e => e.CuentaReceptora, "uq_establecimiento_cuenta").IsUnique();

            entity.HasIndex(e => e.Ruc, "uq_establecimiento_ruc").IsUnique();

            entity.Property(e => e.IdEstablecimiento).HasColumnName("id_establecimiento");
            entity.Property(e => e.CodigoClienteDueno)
                .HasMaxLength(5)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("codigo_cliente_dueno");
            entity.Property(e => e.Correo)
                .HasMaxLength(120)
                .IsUnicode(false)
                .HasColumnName("correo");
            entity.Property(e => e.CuentaReceptora)
                .HasMaxLength(8)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("cuenta_receptora");
            entity.Property(e => e.Direccion)
                .HasMaxLength(200)
                .IsUnicode(false)
                .HasColumnName("direccion");
            entity.Property(e => e.Estado)
                .HasMaxLength(10)
                .IsUnicode(false)
                .HasDefaultValue("ACTIVO", "df_establecimiento_estado")
                .HasColumnName("estado");
            entity.Property(e => e.FechaRegistro)
                .HasDefaultValueSql("(getdate())", "df_establecimiento_registro")
                .HasColumnType("datetime")
                .HasColumnName("fecha_registro");
            entity.Property(e => e.Nombre)
                .HasMaxLength(120)
                .IsUnicode(false)
                .HasColumnName("nombre");
            entity.Property(e => e.Ruc)
                .HasMaxLength(13)
                .IsUnicode(false)
                .HasColumnName("ruc");
            entity.Property(e => e.Telefono)
                .HasMaxLength(20)
                .IsUnicode(false)
                .HasColumnName("telefono");

            entity.HasOne(d => d.CodigoClienteDuenoNavigation).WithMany(p => p.Establecimientos)
                .HasForeignKey(d => d.CodigoClienteDueno)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_establecimiento_dueno");

            entity.HasOne(d => d.CuentaReceptoraNavigation).WithOne(p => p.Establecimientos)
                .HasForeignKey<Establecimientos>(d => d.CuentaReceptora)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_establecimiento_cuenta");
        });

        modelBuilder.Entity<Logsession>(entity =>
        {
            entity.HasKey(e => e.IntLogid).HasName("pk_logsession");

            entity.ToTable("logsession");

            entity.Property(e => e.IntLogid).HasColumnName("int_logid");
            entity.Property(e => e.ChrEmplcodigo)
                .HasMaxLength(4)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_emplcodigo");
            entity.Property(e => e.DttLogingreso)
                .HasColumnType("datetime")
                .HasColumnName("dtt_logingreso");
            entity.Property(e => e.DttLogsalida)
                .HasColumnType("datetime")
                .HasColumnName("dtt_logsalida");
            entity.Property(e => e.VchLoghostname)
                .HasMaxLength(100)
                .IsUnicode(false)
                .HasDefaultValue("NONE", "df_logsession_hostname")
                .HasColumnName("vch_loghostname");
            entity.Property(e => e.VchLogip)
                .HasMaxLength(45)
                .IsUnicode(false)
                .HasDefaultValue("NONE", "df_logsession_ip")
                .HasColumnName("vch_logip");

            entity.HasOne(d => d.ChrEmplcodigoNavigation).WithMany(p => p.Logsession)
                .HasForeignKey(d => d.ChrEmplcodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_logsession_empleado");
        });

        modelBuilder.Entity<Moneda>(entity =>
        {
            entity.HasKey(e => e.ChrMonecodigo).HasName("pk_moneda");

            entity.ToTable("moneda");

            entity.Property(e => e.ChrMonecodigo)
                .HasMaxLength(2)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_monecodigo");
            entity.Property(e => e.VchMonedescripcion)
                .HasMaxLength(20)
                .IsUnicode(false)
                .HasColumnName("vch_monedescripcion");
        });

        modelBuilder.Entity<Movimiento>(entity =>
        {
            entity.HasKey(e => new { e.ChrCuencodigo, e.IntMovinumero }).HasName("pk_movimiento");

            entity.ToTable("movimiento");

            entity.Property(e => e.ChrCuencodigo)
                .HasMaxLength(8)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_cuencodigo");
            entity.Property(e => e.IntMovinumero).HasColumnName("int_movinumero");
            entity.Property(e => e.ChrCuenreferencia)
                .HasMaxLength(8)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_cuenreferencia");
            entity.Property(e => e.ChrEmplcodigo)
                .HasMaxLength(4)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_emplcodigo");
            entity.Property(e => e.ChrTipocodigo)
                .HasMaxLength(3)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_tipocodigo");
            entity.Property(e => e.DecMoviimporte)
                .HasColumnType("decimal(12, 2)")
                .HasColumnName("dec_moviimporte");
            entity.Property(e => e.DttMovifecha).HasColumnName("dtt_movifecha");

            entity.HasOne(d => d.ChrCuencodigoNavigation).WithMany(p => p.MovimientoChrCuencodigoNavigation)
                .HasForeignKey(d => d.ChrCuencodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_movimiento_cuenta");

            entity.HasOne(d => d.ChrCuenreferenciaNavigation).WithMany(p => p.MovimientoChrCuenreferenciaNavigation)
                .HasForeignKey(d => d.ChrCuenreferencia)
                .HasConstraintName("fk_movimiento_referencia");

            entity.HasOne(d => d.ChrEmplcodigoNavigation).WithMany(p => p.Movimiento)
                .HasForeignKey(d => d.ChrEmplcodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_movimiento_empleado");

            entity.HasOne(d => d.ChrTipocodigoNavigation).WithMany(p => p.Movimiento)
                .HasForeignKey(d => d.ChrTipocodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_movimiento_tipo");
        });

        modelBuilder.Entity<PagosQr>(entity =>
        {
            entity.HasKey(e => e.IdPago).HasName("pk_pagos_qr");

            entity.ToTable("pagos_qr");

            entity.HasIndex(e => e.ClaveIdempotencia, "uq_pago_idempotencia").IsUnique();

            entity.HasIndex(e => e.Referencia, "uq_pago_referencia").IsUnique();

            entity.HasIndex(e => e.IdSolicitud, "uq_pago_solicitud").IsUnique();

            entity.Property(e => e.IdPago).HasColumnName("id_pago");
            entity.Property(e => e.ClaveIdempotencia)
                .HasMaxLength(64)
                .IsUnicode(false)
                .HasColumnName("clave_idempotencia");
            entity.Property(e => e.CodigoCliente)
                .HasMaxLength(5)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("codigo_cliente");
            entity.Property(e => e.CuentaDestino)
                .HasMaxLength(8)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("cuenta_destino");
            entity.Property(e => e.CuentaOrigen)
                .HasMaxLength(8)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("cuenta_origen");
            entity.Property(e => e.Estado)
                .HasMaxLength(12)
                .IsUnicode(false)
                .HasDefaultValue("COMPLETADO", "df_pago_estado")
                .HasColumnName("estado");
            entity.Property(e => e.FechaPago)
                .HasDefaultValueSql("(getdate())", "df_pago_fecha")
                .HasColumnType("datetime")
                .HasColumnName("fecha_pago");
            entity.Property(e => e.IdEstablecimiento).HasColumnName("id_establecimiento");
            entity.Property(e => e.IdSolicitud).HasColumnName("id_solicitud");
            entity.Property(e => e.Importe)
                .HasColumnType("decimal(12, 2)")
                .HasColumnName("importe");
            entity.Property(e => e.Moneda)
                .HasMaxLength(3)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("moneda");
            entity.Property(e => e.MovCredito).HasColumnName("mov_credito");
            entity.Property(e => e.MovDebito).HasColumnName("mov_debito");
            entity.Property(e => e.Referencia)
                .HasMaxLength(40)
                .IsUnicode(false)
                .HasColumnName("referencia");

            entity.HasOne(d => d.CodigoClienteNavigation).WithMany(p => p.PagosQr)
                .HasForeignKey(d => d.CodigoCliente)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_pago_cliente");

            entity.HasOne(d => d.CuentaDestinoNavigation).WithMany(p => p.PagosQrCuentaDestinoNavigation)
                .HasForeignKey(d => d.CuentaDestino)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_pago_cuenta_destino");

            entity.HasOne(d => d.CuentaOrigenNavigation).WithMany(p => p.PagosQrCuentaOrigenNavigation)
                .HasForeignKey(d => d.CuentaOrigen)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_pago_cuenta_origen");

            entity.HasOne(d => d.IdEstablecimientoNavigation).WithMany(p => p.PagosQr)
                .HasForeignKey(d => d.IdEstablecimiento)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_pago_establecimiento");

            entity.HasOne(d => d.IdSolicitudNavigation).WithOne(p => p.PagosQr)
                .HasForeignKey<PagosQr>(d => d.IdSolicitud)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_pago_solicitud");
        });

        modelBuilder.Entity<SolicitudesQr>(entity =>
        {
            entity.HasKey(e => e.IdSolicitud).HasName("pk_solicitudes_qr");

            entity.ToTable("solicitudes_qr");

            entity.HasIndex(e => e.TokenQr, "uq_solicitud_token").IsUnique();

            entity.Property(e => e.IdSolicitud).HasColumnName("id_solicitud");
            entity.Property(e => e.Concepto)
                .HasMaxLength(150)
                .IsUnicode(false)
                .HasColumnName("concepto");
            entity.Property(e => e.CreadoPor)
                .HasMaxLength(50)
                .IsUnicode(false)
                .HasColumnName("creado_por");
            entity.Property(e => e.Estado)
                .HasMaxLength(10)
                .IsUnicode(false)
                .HasDefaultValue("PENDIENTE", "df_solicitud_estado")
                .HasColumnName("estado");
            entity.Property(e => e.FechaCreacion)
                .HasDefaultValueSql("(getdate())", "df_solicitud_creacion")
                .HasColumnType("datetime")
                .HasColumnName("fecha_creacion");
            entity.Property(e => e.FechaExpiracion)
                .HasColumnType("datetime")
                .HasColumnName("fecha_expiracion");
            entity.Property(e => e.IdEstablecimiento).HasColumnName("id_establecimiento");
            entity.Property(e => e.Importe)
                .HasColumnType("decimal(12, 2)")
                .HasColumnName("importe");
            entity.Property(e => e.Moneda)
                .HasMaxLength(3)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("moneda");
            entity.Property(e => e.TokenQr)
                .HasMaxLength(64)
                .IsUnicode(false)
                .HasColumnName("token_qr");

            entity.HasOne(d => d.IdEstablecimientoNavigation).WithMany(p => p.SolicitudesQr)
                .HasForeignKey(d => d.IdEstablecimiento)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_solicitud_establecimiento");
        });

        modelBuilder.Entity<Sucursal>(entity =>
        {
            entity.HasKey(e => e.ChrSucucodigo).HasName("pk_sucursal");

            entity.ToTable("sucursal");

            entity.Property(e => e.ChrSucucodigo)
                .HasMaxLength(3)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_sucucodigo");
            entity.Property(e => e.IntSucucontcuenta).HasColumnName("int_sucucontcuenta");
            entity.Property(e => e.VchSucuciudad)
                .HasMaxLength(30)
                .IsUnicode(false)
                .HasColumnName("vch_sucuciudad");
            entity.Property(e => e.VchSucudireccion)
                .HasMaxLength(50)
                .IsUnicode(false)
                .HasColumnName("vch_sucudireccion");
            entity.Property(e => e.VchSucunombre)
                .HasMaxLength(50)
                .IsUnicode(false)
                .HasColumnName("vch_sucunombre");
        });

        modelBuilder.Entity<Tipomovimiento>(entity =>
        {
            entity.HasKey(e => e.ChrTipocodigo).HasName("pk_tipomovimiento");

            entity.ToTable("tipomovimiento");

            entity.Property(e => e.ChrTipocodigo)
                .HasMaxLength(3)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_tipocodigo");
            entity.Property(e => e.VchTipoaccion)
                .HasMaxLength(10)
                .IsUnicode(false)
                .HasColumnName("vch_tipoaccion");
            entity.Property(e => e.VchTipodescripcion)
                .HasMaxLength(40)
                .IsUnicode(false)
                .HasColumnName("vch_tipodescripcion");
            entity.Property(e => e.VchTipoestado)
                .HasMaxLength(15)
                .IsUnicode(false)
                .HasDefaultValue("ACTIVO", "df_tipomovimiento_estado")
                .HasColumnName("vch_tipoestado");
        });

        modelBuilder.Entity<Usuario>(entity =>
        {
            entity.HasKey(e => e.ChrEmplcodigo).HasName("pk_usuario");

            entity.ToTable("usuario");

            entity.HasIndex(e => e.VchEmplusuario, "uq_usuario_login").IsUnique();

            entity.Property(e => e.ChrEmplcodigo)
                .HasMaxLength(4)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("chr_emplcodigo");
            entity.Property(e => e.Rol)
                .HasMaxLength(15)
                .IsUnicode(false)
                .HasDefaultValue("CAJERO", "df_usuario_rol")
                .HasColumnName("rol");
            entity.Property(e => e.VchEmplclave)
                .HasMaxLength(64)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("vch_emplclave");
            entity.Property(e => e.VchEmplestado)
                .HasMaxLength(15)
                .IsUnicode(false)
                .HasDefaultValue("ACTIVO", "df_usuario_estado")
                .HasColumnName("vch_emplestado");
            entity.Property(e => e.VchEmplusuario)
                .HasMaxLength(20)
                .IsUnicode(false)
                .HasColumnName("vch_emplusuario");

            entity.HasOne(d => d.ChrEmplcodigoNavigation).WithOne(p => p.Usuario)
                .HasForeignKey<Usuario>(d => d.ChrEmplcodigo)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_usuario_empleado");
        });

        modelBuilder.Entity<UsuarioCliente>(entity =>
        {
            entity.HasKey(e => e.IdUsuario).HasName("pk_usuario_cliente");

            entity.ToTable("usuario_cliente");

            entity.HasIndex(e => e.CodigoCliente, "uq_usuario_cliente_cliente").IsUnique();

            entity.HasIndex(e => e.Username, "uq_usuario_cliente_username").IsUnique();

            entity.Property(e => e.IdUsuario).HasColumnName("id_usuario");
            entity.Property(e => e.Activo)
                .HasDefaultValue(true, "df_usuario_cliente_activo")
                .HasColumnName("activo");
            entity.Property(e => e.BloqueadoHasta)
                .HasColumnType("datetime")
                .HasColumnName("bloqueado_hasta");
            entity.Property(e => e.CodigoCliente)
                .HasMaxLength(5)
                .IsUnicode(false)
                .IsFixedLength()
                .HasColumnName("codigo_cliente");
            entity.Property(e => e.FechaRegistro)
                .HasDefaultValueSql("(getdate())", "df_usuario_cliente_registro")
                .HasColumnType("datetime")
                .HasColumnName("fecha_registro");
            entity.Property(e => e.IntentosFallidos).HasColumnName("intentos_fallidos");
            entity.Property(e => e.PasswordHash)
                .HasMaxLength(255)
                .IsUnicode(false)
                .HasColumnName("password_hash");
            entity.Property(e => e.UltimoAcceso)
                .HasColumnType("datetime")
                .HasColumnName("ultimo_acceso");
            entity.Property(e => e.Username)
                .HasMaxLength(50)
                .IsUnicode(false)
                .HasColumnName("username");

            entity.HasOne(d => d.CodigoClienteNavigation).WithOne(p => p.UsuarioCliente)
                .HasForeignKey<UsuarioCliente>(d => d.CodigoCliente)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_usuario_cliente_cliente");
        });

        OnModelCreatingPartial(modelBuilder);
    }

    partial void OnModelCreatingPartial(ModelBuilder modelBuilder);
}
