package ec.edu.monster.vista;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Identidad visual de TicketPremium en Swing: verdes pastel, formas redondeadas y Plus Jakarta Sans, igual que el
 * cliente web.
 */
public final class Tema {

    private Tema() {
    }

    // ---- Colores: primario (verde pastel) ----
    public static final Color VERDE_MARCA = new Color(0x6CC39B);
    public static final Color VERDE_ACCION = new Color(0x2E8B67);
    public static final Color VERDE_HOVER = new Color(0x23714F);
    public static final Color VERDE_PRESIONADO = new Color(0x1B5C40);
    public static final Color VERDE_SUAVE = new Color(0xEAF7F0);
    public static final Color VERDE_PASTEL = new Color(0xCDEBDC);
    public static final Color BORDE_SUAVE = new Color(0xBFE3D0);
    public static final Color BOSQUE = new Color(0x1D3B30);
    public static final Color VERDE_FOCO = new Color(0x7FCFA9);

    // ---- Acento (durazno): detalles e indicadores, máximo ~10 % de la pantalla ----
    public static final Color DURAZNO_BORDE = new Color(0xF4BE63);
    public static final Color DURAZNO = new Color(0xFFE1B0);
    public static final Color DURAZNO_TEXTO = new Color(0x7A4B00);
    public static final Color DURAZNO_OSCURO = new Color(0x5C3800);
    public static final Color LAVANDA = new Color(0xECE8FB);
    public static final Color LAVANDA_TEXTO = new Color(0x4F468A);

    // ---- Neutros verdosos ----
    public static final Color TEXTO = new Color(0x17302A);
    public static final Color TEXTO_SECUNDARIO = new Color(0x4F6B61);
    public static final Color PLACEHOLDER = new Color(0x6B857B);
    public static final Color BORDE_CAMPO = new Color(0xB7CEC3);
    public static final Color DIVISOR = new Color(0xDCE9E2);
    public static final Color FONDO_SECCION = new Color(0xE9F2ED);
    public static final Color SUPERFICIE = new Color(0xF4FAF6);
    public static final Color BLANCO = Color.WHITE;
    public static final Color DESHABILITADO_TEXTO = new Color(0x8DA399);

    // ---- Semánticos: relleno (iconos, bordes) / texto / fondo ----
    public static final Color EXITO_RELLENO = new Color(0x2E8B67);
    public static final Color EXITO_TEXTO = new Color(0x1F6E4E);
    public static final Color EXITO_FONDO = new Color(0xE3F5EC);
    public static final Color ADVERTENCIA_RELLENO = new Color(0xF5A524);
    public static final Color ADVERTENCIA_TEXTO = new Color(0x8A5300);
    public static final Color ADVERTENCIA_FONDO = new Color(0xFFF4DE);
    public static final Color ERROR_RELLENO = new Color(0xD0645A);
    public static final Color ERROR_TEXTO = new Color(0xA8382E);
    public static final Color ERROR_FONDO = new Color(0xFDECEA);
    public static final Color INFO_RELLENO = new Color(0x2E8B67);
    public static final Color INFO_TEXTO = new Color(0x1F6E4E);
    public static final Color INFO_FONDO = new Color(0xEAF7F0);

    // Tinte de las sombras
    public static final Color TINTE_SOMBRA = new Color(0x1D3B30);

    // ---- Tipografía: Plus Jakarta Sans (una sola familia), empaquetada en /fuentes ----
    private static final Font REGULAR = cargar("plus_jakarta_sans_regular.ttf", Font.PLAIN);
    private static final Font MEDIA = cargar("plus_jakarta_sans_medium.ttf", Font.PLAIN);
    private static final Font SEMINEGRITA = cargar("plus_jakarta_sans_semibold.ttf", Font.BOLD);
    private static final Font NEGRITA = cargar("plus_jakarta_sans_bold.ttf", Font.BOLD);
    private static final Font EXTRANEGRITA = cargar("plus_jakarta_sans_extrabold.ttf", Font.BOLD);

    public static final Font TITULAR_MEDIANO = NEGRITA.deriveFont(34f);     // H2
    public static final Font TITULAR_PEQUENO = NEGRITA.deriveFont(26f);     // H3
    public static final Font TITULO = NEGRITA.deriveFont(20f);              // H4
    public static final Font CUERPO_GRANDE = REGULAR.deriveFont(16f);       // Texto base
    public static final Font CUERPO = REGULAR.deriveFont(14f);              // Texto pequeño
    public static final Font LEYENDA = MEDIA.deriveFont(12f);               // Leyenda
    public static final Font BOTON = SEMINEGRITA.deriveFont(15f);           // Botón
    public static final Font SOBRETITULO = NEGRITA.deriveFont(              // Sobretítulo
            Map.of(TextAttribute.SIZE, 12f, TextAttribute.TRACKING, 0.08f));

    public static final Font CUERPO_GRANDE_SEMINEGRITA = SEMINEGRITA.deriveFont(16f);
    public static final Font CUERPO_GRANDE_NEGRITA = NEGRITA.deriveFont(16f);
    public static final Font BOTON_NEGRITA = NEGRITA.deriveFont(15f);
    public static final Font BOTON_MEDIA = MEDIA.deriveFont(15f);
    public static final Font MARCA = EXTRANEGRITA.deriveFont(
            Map.of(TextAttribute.SIZE, 12f, TextAttribute.TRACKING, 0.08f));

    // ---- Formas: 14 chips, botones y campos, 22 tarjetas, 28 paneles ----
    public static final int RADIO_CHIP = 14;
    public static final int RADIO_CAMPO = 14;
    public static final int RADIO_TARJETA = 22;
    public static final int RADIO_PANEL = 28;

    // ---- Espaciado en base 4: 4, 8, 12, 16, 24, 32, 48, 64 ----
    public static final int XXS = 4;
    public static final int XS = 8;
    public static final int S = 12;
    public static final int M = 16;
    public static final int L = 24;
    public static final int XL = 32;
    public static final int XXL = 48;
    public static final int XXXL = 64;

    // ---- Anchos máximos (mismos valores que el móvil en pantallas amplias) ----
    public static final int ANCHO_FORMULARIO = 560;
    public static final int ANCHO_ACCESO = 440;
    public static final int ANCHO_CONTENIDO = 1080;

    /** Si la fuente no se puede leer se usa la del sistema para no impedir el arranque. */
    private static Font cargar(String archivo, int estiloAlternativo) {
        try (InputStream entrada = Tema.class.getResourceAsStream("/fuentes/" + archivo)) {
            if (entrada != null) {
                return Font.createFont(Font.TRUETYPE_FONT, entrada);
            }
        } catch (IOException | FontFormatException ignorada) {
            // Se usa la fuente alternativa
        }
        return new Font(Font.SANS_SERIF, estiloAlternativo, 12);
    }
}
