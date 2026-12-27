package com.penseprecifique.api.whatsapp;

import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.penseprecifique.api.shared.dto.response.caixa.VendaCaixaResponseDTO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * V0.19.0 PP-693 [PDF] Aviso e divisão do PDF acima de 10 páginas (RN-NOVA-53, CEN-NOVO-82, DT-NOVA-24).
 * Ressalva da QA (CT 02 e 07 e envio pelo WhatsApp sem WhatsApp no ambiente): cobre, com Evolution e microsserviço
 * de PDF falsos (WireMock), o limite de 20 páginas, o bloqueio acima de 20, o envio de 10 páginas sem divisão, a falha
 * na primeira parte e o reenvio isolado da segunda parte conferido pelo histórico. Nenhuma mensagem real é enviada.
 * Complementa {@link WhatsappEnvioHttpIT} (11 páginas e reenvio da segunda parte).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class WhatsappPdfLongoHttpIT extends WhatsappTestBase {

    private static final String RENDER = "/render/recibo-caixa/.*";
    private static final String ENVIO = "/message/sendMedia/.*";
    private static final String DESTINO = "\"numero\":\"11912345678\",\"confirmoAceite\":true";

    @DynamicPropertySource
    static void falso(DynamicPropertyRegistry registry) {
        FALSO.start();
        registry.add("pdf.microservice.base-url", () -> "http://localhost:" + FALSO.port());
        registry.add("evolution.base-url", () -> "http://localhost:" + FALSO.port());
        registry.add("evolution.api-key", () -> CHAVE_FALSA);
        registry.add("evolution.habilitado", () -> "true");
        registry.add("evolution.limite-diario", () -> "10");
        registry.add("evolution.intervalo-segundos", () -> "0");
    }

    @AfterAll
    static void parar() { FALSO.stop(); }

    private static String base64() {
        return Base64.getEncoder().encodeToString("%PDF-parte".getBytes(StandardCharsets.UTF_8));
    }

    /** Microsserviço falso: sem dividir devolve o aviso; com dividir devolve as duas partes (a e b páginas). */
    private void renderDividido(int total, int paginasParte1, int paginasParte2) {
        FALSO.stubFor(post(urlPathMatching(RENDER)).withQueryParam("dividir", equalTo("false"))
                .willReturn(aResponse().withStatus(409).withHeader("Content-Type", "application/json")
                        .withBody("{\"tipo\":\"AVISO\",\"message\":\"Aviso de páginas\",\"totalPaginas\":" + total + ",\"dividirDisponivel\":true}")));
        FALSO.stubFor(post(urlPathMatching(RENDER)).withQueryParam("dividir", equalTo("true"))
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json")
                        .withBody("{\"totalPaginas\":" + total + ",\"partes\":[{\"numeroParte\":1,\"totalPaginas\":" + paginasParte1
                                + ",\"pdfBase64\":\"" + base64() + "\"},{\"numeroParte\":2,\"totalPaginas\":" + paginasParte2
                                + ",\"pdfBase64\":\"" + base64() + "\"}]}")));
    }

    @Test
    void vintePaginasEnviamDuasPartesDeDezEmSequenciaComUmaConfirmacao() throws Exception {
        Conta c = contaConectada("wa-pdf-20pag");
        VendaCaixaResponseDTO venda = vender(c);
        renderDividido(20, 10, 10);

        enviar(c, corpoEnvio(venda.id(), DESTINO)).andExpect(status().isOk()).andExpect(jsonPath("$.resultado").value("ENVIADO"));

        var mensagens = FALSO.findAll(postRequestedFor(urlPathMatching(ENVIO)));
        assertEquals(2, mensagens.size());
        assertTrue(mensagens.get(0).getBodyAsString().contains("parte 1 de 2"));
        assertTrue(mensagens.get(1).getBodyAsString().contains("parte 2 de 2"));
        // uma única confirmação: o servidor fez 1 tentativa sem dividir (aviso) e 1 com dividir, nada além disso
        FALSO.verify(1, postRequestedFor(urlPathMatching(RENDER)).withQueryParam("dividir", equalTo("false")));
        FALSO.verify(1, postRequestedFor(urlPathMatching(RENDER)).withQueryParam("dividir", equalTo("true")));
        assertEquals(2, envios.findByUsuarioIdOrderByEnviadoEmDesc(c.usuario().getId(), org.springframework.data.domain.PageRequest.of(0, 10))
                .stream().filter(e -> e.getResultado() == ResultadoEnvio.ENVIADO).count());
    }

    @Test
    void dezPaginasEnviamUmUnicoArquivoSemAvisoNemRodapeDeParte() throws Exception {
        Conta c = contaConectada("wa-pdf-10pag");
        VendaCaixaResponseDTO venda = vender(c);
        FALSO.stubFor(post(urlPathMatching(RENDER)).willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/pdf").withHeader("X-Pdf-Page-Count", "10")
                .withBody("%PDF-dez".getBytes(StandardCharsets.UTF_8))));

        enviar(c, corpoEnvio(venda.id(), DESTINO)).andExpect(status().isOk());

        var mensagens = FALSO.findAll(postRequestedFor(urlPathMatching(ENVIO)));
        assertEquals(1, mensagens.size());
        assertFalse(mensagens.get(0).getBodyAsString().contains("parte 1 de 2"));
        FALSO.verify(0, postRequestedFor(urlPathMatching(RENDER)).withQueryParam("dividir", equalTo("true")));
    }

    @Test
    void vinteEUmaPaginasBloqueiamComMensagemClaraENadaEEnviado() throws Exception {
        Conta c = contaConectada("wa-pdf-21pag");
        VendaCaixaResponseDTO venda = vender(c);
        FALSO.stubFor(post(urlPathMatching(RENDER)).willReturn(aResponse().withStatus(413)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"tipo\":\"BLOQUEIO\",\"message\":\"Este documento tem mais de 20 páginas e não pode ser gerado em até 2 partes.\",\"totalPaginas\":21}")));

        enviar(c, corpoEnvio(venda.id(), DESTINO))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.tipo").value("BLOQUEIO"))
                .andExpect(jsonPath("$.message").value("Este documento tem mais de 20 páginas e não pode ser gerado em até 2 partes."))
                .andExpect(jsonPath("$.totalPaginas").value(21));

        FALSO.verify(0, postRequestedFor(urlPathMatching(ENVIO)));
        FALSO.verify(0, postRequestedFor(urlPathMatching(RENDER)).withQueryParam("dividir", equalTo("true")));
        assertEquals(0, envios.findByUsuarioIdOrderByEnviadoEmDesc(c.usuario().getId(), org.springframework.data.domain.PageRequest.of(0, 10))
                .stream().filter(e -> e.getResultado() == ResultadoEnvio.ENVIADO).count());
    }

    @Test
    void falhaNaPrimeiraParteNaoOfereceReenvioDaSegundaENadaFicaComoEnviado() throws Exception {
        Conta c = contaConectada("wa-pdf-falha-parte1");
        VendaCaixaResponseDTO venda = vender(c);
        renderDividido(11, 6, 5);
        FALSO.stubFor(post(urlPathMatching(ENVIO)).atPriority(1).willReturn(aResponse().withStatus(500).withBody("falha simulada")));

        enviar(c, corpoEnvio(venda.id(), DESTINO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reenviarSegundaParteDisponivel").doesNotExist())
                .andExpect(jsonPath("$.primeiraParteEnviada").doesNotExist());

        FALSO.verify(1, postRequestedFor(urlPathMatching(ENVIO)));
        var historico = envios.findByUsuarioIdOrderByEnviadoEmDesc(c.usuario().getId(), org.springframework.data.domain.PageRequest.of(0, 10));
        assertEquals(0, historico.stream().filter(e -> e.getResultado() == ResultadoEnvio.ENVIADO).count());
        assertEquals(1, historico.stream().filter(e -> e.getResultado() == ResultadoEnvio.FALHOU).count());
    }

    @Test
    void reenvioIsoladoDaSegundaParteEnviaSoElaPedeDivisaoEFicaNoHistorico() throws Exception {
        Conta c = contaConectada("wa-pdf-reenvio-iso");
        VendaCaixaResponseDTO venda = vender(c);
        renderDividido(11, 6, 5);
        FALSO.stubFor(post(urlPathMatching(ENVIO)).atPriority(1).inScenario("parte2").whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(201).withBody("{}")).willSetStateTo("p1"));
        FALSO.stubFor(post(urlPathMatching(ENVIO)).atPriority(1).inScenario("parte2").whenScenarioStateIs("p1")
                .willReturn(aResponse().withStatus(500).withBody("falha simulada")).willSetStateTo("p2falhou"));
        FALSO.stubFor(post(urlPathMatching(ENVIO)).atPriority(1).inScenario("parte2").whenScenarioStateIs("p2falhou")
                .willReturn(aResponse().withStatus(201).withBody("{}")));

        enviar(c, corpoEnvio(venda.id(), DESTINO)).andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("A primeira parte foi enviada, mas a segunda falhou. Você pode reenviar somente a segunda parte."));
        // reenvio com o mesmo destino: deve pedir ao PDF a versão dividida e mandar apenas a parte 2
        enviar(c, corpoEnvio(venda.id(), DESTINO + ",\"reenviarSegundaParte\":true")).andExpect(status().isOk());

        var mensagens = FALSO.findAll(postRequestedFor(urlPathMatching(ENVIO)));
        assertEquals(3, mensagens.size());
        assertEquals(1, mensagens.stream().filter(m -> m.getBodyAsString().contains("parte 1 de 2")).count(), "a parte 1 não se repete");
        assertEquals(2, mensagens.stream().filter(m -> m.getBodyAsString().contains("parte 2 de 2")).count());
        var historico = envios.findByUsuarioIdOrderByEnviadoEmDesc(c.usuario().getId(), org.springframework.data.domain.PageRequest.of(0, 10));
        assertEquals(2, historico.stream().filter(e -> e.getResultado() == ResultadoEnvio.ENVIADO).count());
        assertEquals(1, historico.stream().filter(e -> e.getResultado() == ResultadoEnvio.FALHOU).count());
    }

    @Test
    void reenvioDaSegundaParteDeOutraContaNaoVazaDocumentoNemEnvia() throws Exception {
        Conta dona = contaConectada("wa-pdf-dona");
        Conta outra = contaConectada("wa-pdf-outra");
        VendaCaixaResponseDTO venda = vender(dona);
        renderDividido(11, 6, 5);

        enviar(outra, corpoEnvio(venda.id(), DESTINO + ",\"reenviarSegundaParte\":true"))
                .andExpect(status().isNotFound());
        FALSO.verify(0, postRequestedFor(urlPathMatching(ENVIO)));
    }
}
