package com.penseprecifique.api.shared.texto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** PP-695 (DT-NOVA-26, RN-NOVA-57, CEN-NOVO-86): exibição com 2 casas, 3ª casa arredondada para cima a partir de 5. */
class FormatoNumeroTest {

    @Test
    void quantidadeHistoricaDe3CasasArredondaParaCima() {
        assertEquals("1,13", FormatoNumero.numero2(new BigDecimal("1.125")));
        assertEquals("2,01", FormatoNumero.numero2(new BigDecimal("2.005")));
        assertEquals("0,02", FormatoNumero.numero2(new BigDecimal("0.0153")));
    }

    @Test
    void terceiraCasaMenorQue5MantemPraBaixo() {
        assertEquals("1,12", FormatoNumero.numero2(new BigDecimal("1.124")));
        assertEquals("0,00", FormatoNumero.numero2(new BigDecimal("0.004")));
    }

    @Test
    void inteiroEFracaoCompletamAsDuasCasas() {
        assertEquals("2,00", FormatoNumero.numero2(new BigDecimal("2")));
        assertEquals("2,50", FormatoNumero.numero2(new BigDecimal("2.5")));
        assertEquals("0,00", FormatoNumero.numero2(BigDecimal.ZERO));
    }

    @Test
    void milharesUsamPontoEDecimalVirgula() {
        assertEquals("1.234.567,89", FormatoNumero.numero2(new BigDecimal("1234567.894")));
        assertEquals("R$ 1.000,00", FormatoNumero.moeda2(new BigDecimal("1000")));
        assertEquals("R$ 1,13", FormatoNumero.moeda2(new BigDecimal("1.125")));
    }

    @Test
    void valorNegativoArredondaAfastandoDoZero() {
        assertEquals("-1,13", FormatoNumero.numero2(new BigDecimal("-1.125")));
    }

    @Test
    void nuloViraTracoSemQuebrar() {
        assertEquals("—", FormatoNumero.numero2(null));
        assertEquals("—", FormatoNumero.moeda2(null));
    }

    @Test
    void valorDeOrigemNaoEAlterado() {
        BigDecimal origem = new BigDecimal("1.125");
        FormatoNumero.numero2(origem);
        assertEquals(new BigDecimal("1.125"), origem);
    }
}
