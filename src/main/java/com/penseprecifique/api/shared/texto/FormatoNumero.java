package com.penseprecifique.api.shared.texto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Formatador único de exibição com 2 casas decimais (PP-695, DT-NOVA-26, RN-NOVA-57): recibo, PDF e mensagens
 * de serviço. Arredonda a 3ª casa para cima a partir de 5 (HALF_UP: 1,125 → "1,13"); o valor de origem não muda,
 * só a exibição. O {@link DecimalFormat} puro arredondaria HALF_EVEN (1,125 → "1,12"), por isso o modo é fixo aqui.
 */
public final class FormatoNumero {

    private static final DecimalFormatSymbols PT_BR = DecimalFormatSymbols.getInstance(Locale.of("pt", "BR"));

    private FormatoNumero() {
    }

    /** "1.234,50"; nulo vira "—". */
    public static String numero2(BigDecimal valor) {
        if (valor == null) {
            return "—";
        }
        DecimalFormat formato = new DecimalFormat("#,##0.00", PT_BR);
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return formato.format(valor);
    }

    /** "R$ 1.234,50"; nulo vira "—". */
    public static String moeda2(BigDecimal valor) {
        return valor == null ? "—" : "R$ " + numero2(valor);
    }
}
