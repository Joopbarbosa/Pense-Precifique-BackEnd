package com.penseprecifique.api.cliente;

import com.penseprecifique.api.auth.UsuarioRepository;
import com.penseprecifique.api.infra.security.JwtTokenProvider;
import com.penseprecifique.api.shared.domain.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * PP-730 (PP-529, lado servidor de CEN-NOVO-53/54): o cadastro rápido de cliente no novo orçamento usa o mesmo
 * {@code POST /clientes}; o ícone de detalhe abre {@code GET /clientes/{id}}. Entrada hostil nunca vira 500.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class ClienteCadastroRapidoHttpIT {
    @Autowired MockMvc mockMvc;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired JwtTokenProvider jwtTokenProvider;

    private String token() {
        Usuario u = usuarioRepository.save(Usuario.builder().email("rapido-" + UUID.randomUUID() + "@test.com")
                .senhaHash("x").ativo(true).build());
        return jwtTokenProvider.generateToken(u);
    }

    private ResultActions criar(String token, String corpo) throws Exception {
        return mockMvc.perform(post("/clientes").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    /** CEN-NOVO-53: só o nome basta; o cliente nasce e já pode ser aberto no detalhe (CEN-NOVO-54). */
    @Test
    void cadastroRapidoSoComNomeCriaClienteEDetalheAbre() throws Exception {
        String token = token();
        String resposta = criar(token, "{\"nome\":\"Daniela\",\"ehCliente\":true}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nome").value("Daniela"))
                .andReturn().getResponse().getContentAsString();
        String id = com.jayway.jsonpath.JsonPath.read(resposta, "$.id");
        mockMvc.perform(get("/clientes/{id}", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Daniela"));
    }

    /** CEN-NOVO-53: nome obrigatório; nada é criado. */
    @Test
    void semNomeOuNomeEmBrancoRecusaComErroNoCampo() throws Exception {
        String token = token();
        criar(token, "{\"ehCliente\":true}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.nome").exists());
        criar(token, "{\"nome\":\"   \",\"ehCliente\":true}").andExpect(status().isBadRequest());
        mockMvc.perform(get("/clientes").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void entradaHostilNuncaViraErroInterno() throws Exception {
        String token = token();
        String[] corpos = {
                "{", "", "null", "[]", "\"texto\"",
                "{\"nome\":123,\"ehCliente\":true}",
                "{\"nome\":{\"a\":1},\"ehCliente\":true}",
                "{\"nome\":\"" + "A".repeat(5000) + "\",\"ehCliente\":true}",
                "{\"nome\":\"Fulano\",\"ehCliente\":true,\"whatsapp\":\"abc\"}",
                "{\"nome\":\"Fulano\",\"ehCliente\":true,\"whatsapp\":1E+999999999}",
                "{\"nome\":\"Fulano\",\"ehCliente\":\"talvez\"}",
                "{\"nome\":\"Fulano\",\"ehCliente\":true,\"dataNascimento\":\"9999-12-31\"}",
        };
        for (String corpo : corpos) {
            int s = criar(token, corpo).andReturn().getResponse().getStatus();
            assertTrue(s >= 200 && s < 500, "corpo gerou " + s + ": " + corpo.substring(0, Math.min(60, corpo.length())));
        }
        // content-type errado e sem token
        mockMvc.perform(post("/clientes").header("Authorization", "Bearer " + token)
                .contentType(MediaType.TEXT_PLAIN).content("nome=Fulano")).andExpect(status().is4xxClientError());
        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"X\",\"ehCliente\":true}"))
                .andExpect(status().is4xxClientError());
    }

    /** CEN-NOVO-54 (servidor): cliente de outra conta e id inexistente respondem 404, nunca 500. */
    @Test
    void detalheDeClienteDeOutraContaOuInexistenteRetorna404() throws Exception {
        String dona = token();
        String resposta = criar(dona, "{\"nome\":\"Privada\",\"ehCliente\":true}").andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = com.jayway.jsonpath.JsonPath.read(resposta, "$.id");
        mockMvc.perform(get("/clientes/{id}", id).header("Authorization", "Bearer " + token())).andExpect(status().isNotFound());
        mockMvc.perform(get("/clientes/{id}", UUID.randomUUID()).header("Authorization", "Bearer " + dona)).andExpect(status().isNotFound());
        mockMvc.perform(get("/clientes/nao-e-uuid").header("Authorization", "Bearer " + dona)).andExpect(status().isBadRequest());
    }
}
