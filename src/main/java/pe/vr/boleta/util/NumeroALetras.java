package pe.vr.boleta.util;                       // la clase vive en la carpeta util

import java.math.BigDecimal;                     // número exacto para dinero
import java.math.RoundingMode;                   // forma de redondear (HALF_UP = 0.5 sube)

public final class NumeroALetras {               // final = nadie puede heredar de ella

    // del 0 al 29 tienen nombre propio en castellano
    private static final String[] UNIDADES = {
        "", "UNO", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE", "OCHO", "NUEVE",
        "DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISÉIS", "DIECISIETE", "DIECIOCHO", "DIECINUEVE",
        "VEINTE", "VEINTIUNO", "VEINTIDÓS", "VEINTITRÉS", "VEINTICUATRO", "VEINTICINCO", "VEINTISÉIS", "VEINTISIETE", "VEINTIOCHO", "VEINTINUEVE"
    };
    // decenas desde el 30 (posición 3 = TREINTA)
    private static final String[] DECENAS = {
        "", "", "", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA", "SETENTA", "OCHENTA", "NOVENTA"
    };
    // centenas (posición 1 = CIENTO, porque 100 exacto se trata aparte como CIEN)
    private static final String[] CENTENAS = {
        "", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS", "QUINIENTOS",
        "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS"
    };

    private NumeroALetras() { }                  // constructor privado: se usa sin "new"

    // método que llamaremos desde el XML: 23.60 → "VEINTITRÉS CON 60/100 SOLES"
    public static String convertir(BigDecimal monto) {
        BigDecimal redondeado = monto.setScale(2, RoundingMode.HALF_UP);                // asegura 2 decimales: 23.60
        long entero = redondeado.longValue();                                           // parte entera: 23
        int centimos = redondeado.remainder(BigDecimal.ONE).movePointRight(2).intValue(); // 0.60 → 60
        String letras = (entero == 0) ? "CERO" : enLetras(entero);                       // 23 → VEINTITRÉS
        return letras + " CON " + String.format("%02d", centimos) + "/100 SOLES";        // %02d = siempre 2 cifras (05, 60)
    }

    // convierte un número entero en palabras, de lo grande a lo chico
    private static String enLetras(long n) {
        if (n >= 1_000_000) {                                                            // millones
            long millones = n / 1_000_000;                                               // 2 500 000 → 2
            long resto = n % 1_000_000;                                                  // → 500 000
            String texto = (millones == 1) ? "UN MILLÓN" : corto(enLetras(millones)) + " MILLONES";
            return (resto == 0) ? texto : texto + " " + enLetras(resto);
        }
        if (n >= 1000) {                                                                 // miles
            long miles = n / 1000;                                                       // 1500 → 1
            long resto = n % 1000;                                                       // → 500
            String texto = (miles == 1) ? "MIL" : corto(enLetras(miles)) + " MIL";       // 21 000 → VEINTIUN MIL
            return (resto == 0) ? texto : texto + " " + enLetras(resto);
        }
        if (n == 100) return "CIEN";                                                     // 100 exacto es CIEN, no CIENTO
        if (n > 100) {                                                                   // centenas: 118
            String texto = CENTENAS[(int) (n / 100)];                                    // 1 → CIENTO
            long resto = n % 100;                                                        // → 18
            return (resto == 0) ? texto : texto + " " + enLetras(resto);                 // CIENTO DIECIOCHO
        }
        if (n < 30) return UNIDADES[(int) n];                                            // 23 → VEINTITRÉS (directo de la lista)
        String texto = DECENAS[(int) (n / 10)];                                          // 45 → CUARENTA
        long unidad = n % 10;                                                            // → 5
        return (unidad == 0) ? texto : texto + " Y " + UNIDADES[(int) unidad];           // CUARENTA Y CINCO
    }

    // antes de MIL o MILLONES, "UNO" se dice "UN": TREINTA Y UN MIL
    private static String corto(String texto) {
        return texto.endsWith("UNO") ? texto.substring(0, texto.length() - 1) : texto;   // quita la "O" final
    }
}