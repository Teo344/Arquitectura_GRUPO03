# Modelo entidad-relación: base `eurekabank` (Taller 2.3)

La base es la de EurekaBank (scripts `01` a `03` de TG.2.1), compartida con los TG.2.x. El taller **no modifica ninguna tabla existente**: agrega cinco tablas nuevas y unos pocos datos, con los scripts `bdd/mysql/10` a `12`.

```mermaid
erDiagram
    MONEDA ||--o{ CUENTA : "en"
    SUCURSAL ||--o{ CUENTA : "abre"
    CLIENTE ||--o{ CUENTA : "es titular"
    EMPLEADO ||--o{ CUENTA : "crea"
    CUENTA ||--o{ MOVIMIENTO : "registra"
    TIPOMOVIMIENTO ||--o{ MOVIMIENTO : "clasifica"
    EMPLEADO ||--o{ MOVIMIENTO : "registra"
    CLIENTE ||--o| USUARIO_CLIENTE : "accede con"
    CUENTA ||--o| ESTABLECIMIENTOS : "recibe pagos de"
    ESTABLECIMIENTOS ||--o{ CODIGOS_QR : "emite"
    CODIGOS_QR ||--o{ PAGOS : "se paga con"
    ESTABLECIMIENTOS ||--o{ PAGOS : "cobra"
    CLIENTE ||--o{ PAGOS : "paga"
    CUENTA ||--o{ PAGOS : "debita"

    CLIENTE {
        char5 chr_cliecodigo PK
        varchar vch_clienombre
        varchar vch_cliepaterno
        varchar vch_cliematerno
        char8 chr_cliedni
        varchar vch_clieciudad
        varchar vch_clieemail
    }
    CUENTA {
        char8 chr_cuencodigo PK
        char2 chr_monecodigo FK
        char3 chr_sucucodigo FK
        char5 chr_cliecodigo FK
        decimal dec_cuensaldo "CHECK >= 0"
        varchar vch_cuenestado "ACTIVO, ANULADO, CANCELADO"
        int int_cuencontmov "último N.º de movimiento"
    }
    MOVIMIENTO {
        char8 chr_cuencodigo PK,FK
        int int_movinumero PK
        date dtt_movifecha
        char4 chr_emplcodigo FK "9999 = Internet"
        char3 chr_tipocodigo FK
        decimal dec_moviimporte "CHECK > 0"
        char8 chr_cuenreferencia FK
    }
    TIPOMOVIMIENTO {
        char3 chr_tipocodigo PK
        varchar vch_tipodescripcion
        varchar vch_tipoaccion "INGRESO o SALIDA"
    }
    MONEDA {
        char2 chr_monecodigo PK "01 PEN, 02 USD"
        varchar vch_monedescripcion
    }
    SUCURSAL {
        char3 chr_sucucodigo PK
        varchar vch_sucunombre
        int int_sucucontcuenta
    }
    EMPLEADO {
        char4 chr_emplcodigo PK
    }
    USUARIO_CLIENTE {
        bigint id_usuario PK
        char5 codigo_cliente FK,UK
        varchar username UK
        varchar password_hash "BCrypt"
        varchar rol "CLIENTE o ADMIN"
        boolean activo
        datetime ultimo_acceso
    }
    ESTABLECIMIENTOS {
        bigint id_establecimiento PK
        varchar nombre
        varchar ruc UK
        char8 cuenta_receptora FK,UK
        varchar estado "ACTIVO o INACTIVO"
    }
    CODIGOS_QR {
        bigint id_qr PK
        bigint id_establecimiento FK
        char36 token UK "UUID"
        varchar estado
        datetime fecha_expiracion
    }
    PAGOS {
        bigint id_pago PK
        varchar referencia UK
        char5 codigo_cliente FK
        char8 cuenta_origen FK
        bigint id_establecimiento FK
        bigint id_qr FK
        decimal importe "CHECK > 0"
        char3 moneda
        varchar estado
        varchar clave_idempotencia UK
        int mov_debito
        int mov_credito
        timestamp fecha_pago
    }
    AGENCIAS {
        bigint id_agencia PK
        varchar codigo UK
        varchar nombre
        varchar direccion
        decimal latitud
        decimal longitud
        varchar estado "ACTIVA o INACTIVA"
    }
```

Hay tablas existentes que no se usan en el mashup y no aparecen en el diagrama: `usuario`, `asignado` y `logsession` (empleados).

## Por qué cada tabla nueva

| Tabla | Script | Motivo |
|-------|--------|--------|
| `usuario_cliente` | 10 (A) | El login del mashup es **de clientes** con BCrypt. La tabla `usuario` existente es de empleados, usa SHA-256 y la usan los TG.2.x, así que no se toca. Hay un usuario por cliente (UNIQUE en `codigo_cliente`) |
| `establecimientos` | 11 (C) | Comercios que cobran con QR. El RUC tiene 13 dígitos y no cabe en `cliente.chr_cliedni` (CHAR 8). La cuenta receptora es una cuenta normal de EurekaBank (UNIQUE) |
| `codigos_qr` | 11 (C) | El QR lleva solo un token opaco (UUID). El comercio, el estado y la expiración se leen de la base, así que nadie puede alterar el destino editando el QR |
| `pagos` | 11 (C) | Trazabilidad de cada pago: referencia del comprobante, `clave_idempotencia` UNIQUE (evita cobrar dos veces) y los números de los dos movimientos generados (011 débito, 012 crédito) |
| `agencias` | 12 (B) | `sucursal` tiene datos de Perú y no tiene coordenadas. Se crearon 6 agencias activas en Quito y 1 inactiva. Las coordenadas no tienen CHECK, para poder probar el caso MAP12 |

Datos nuevos en tablas existentes, solo con `INSERT IGNORE`:

- tipos de movimiento `011` (Pago QR, SALIDA) y `012` (Cobro QR, INGRESO);
- los clientes comerciales `00021` y `00022`;
- sus cuentas en USD `00200004` y `00200005`, cada una con su movimiento de apertura;
- el contador de la sucursal 002.

## Reglas de integridad que la aplicación respeta

- **Saldo = suma de los movimientos** (INGRESO suma, SALIDA resta).
- **`int_cuencontmov` = número del último movimiento.**
- La consulta 5 de `04_consultas.sql` verifica las dos reglas en todas las cuentas. La usan las pruebas (`Comprobador.cuentasDescuadradas()`) antes y después de operar.
- Cada movimiento se inserta con la cuenta bloqueada (`SELECT … FOR UPDATE`) y en la misma transacción que actualiza el saldo y el contador.
