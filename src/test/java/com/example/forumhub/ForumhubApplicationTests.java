package com.example.forumhub;

import com.example.forumhub.model.Perfil;
import com.example.forumhub.model.Usuario;
import com.example.forumhub.repository.UsuarioRepository;
import com.example.forumhub.service.TokenService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Testa a API de ponta a ponta. Cada teste desfaz o que gravou. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ForumhubApplicationTests {

    private static final String TOPICO = """
            {"titulo":"Como testar um controller?","mensagem":"Quero testar sem subir o servidor.","curso":"JUnit"}""";
    private static final String RESPOSTA = "{\"mensagem\":\"Use o MockMvc.\"}";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private TokenService tokens;

    private String ana;
    private String beto;
    private String moderador;

    @BeforeEach
    void criarUsuarios() {
        ana = tokenDe("ana_teste", Perfil.USUARIO);
        beto = tokenDe("beto_teste", Perfil.USUARIO);
        moderador = tokenDe("mod_teste", Perfil.MODERADOR);
    }

    @Test
    void cadastroELogin() throws Exception {
        String conta = "{\"username\":\"carla\",\"senha\":\"senha-segura\"}";
        pedir(POST, "/api/cadastro", null, conta).andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfil").value("USUARIO"));
        pedir(POST, "/api/login", null, conta).andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        pedir(POST, "/api/cadastro", null, conta).andExpect(status().isUnprocessableEntity());
        pedir(POST, "/api/login", null, conta.replace("segura", "errada")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Usuário ou senha incorretos."));
    }

    @Test
    void cadastroRecusaDadosRuins() throws Exception {
        pedir(POST, "/api/cadastro", null, "{\"username\":\"A b\",\"senha\":\"123\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(containsString("A senha precisa ter")));
    }

    @Test
    void contasDeExemploNaoPermitemLogin() throws Exception {
        pedir(POST, "/api/login", null, "{\"username\":\"marina\",\"senha\":\"!\"}").andExpect(status().isUnauthorized());
    }

    @Test
    void lerELivreMasEscreverExigeLogin() throws Exception {
        pedir(GET, "/api/topicos", null, null).andExpect(status().isOk());
        pedir(POST, "/api/topicos", null, TOPICO).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Entre na sua conta para continuar."));
        pedir(POST, "/api/topicos", "token-falso", TOPICO).andExpect(status().isUnauthorized());
    }

    @Test
    void autorDoTopicoEQuemEstaLogado() throws Exception {
        pedir(POST, "/api/topicos", ana, TOPICO.replace("{\"titulo", "{\"autor\":\"beto_teste\",\"titulo"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autor").value("ana_teste"))
                .andExpect(jsonPath("$.estado").value("ABERTO"));
        pedir(POST, "/api/topicos", beto, TOPICO).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void filtraPorTextoAssuntoEEstado() throws Exception {
        pedir(GET, "/api/topicos?texto=PATCH", null, null).andExpect(jsonPath("$.totalItens").value(1));
        pedir(GET, "/api/topicos?curso=React&estado=ABERTO", null, null).andExpect(jsonPath("$.totalItens").value(1));
        pedir(GET, "/api/topicos?estado=RESOLVIDO", null, null).andExpect(jsonPath("$.totalItens").value(2));
        pedir(GET, "/api/topicos?texto=lazy", null, null).andExpect(jsonPath("$.itens[0].totalRespostas").value(2));
        pedir(GET, "/api/topicos?estado=XX", null, null).andExpect(status().isBadRequest());
    }

    @Test
    void soOAutorOuModeradorMexeNoTopico() throws Exception {
        String url = criarTopico();
        pedir(PUT, url, beto, TOPICO).andExpect(status().isForbidden());
        pedir(DELETE, url, beto, null).andExpect(status().isForbidden());
        pedir(PUT, url, ana, TOPICO.replace("JUnit", "Testes")).andExpect(jsonPath("$.curso").value("Testes"));
        pedir(DELETE, url, moderador, null).andExpect(status().isNoContent());
        pedir(GET, url, null, null).andExpect(status().isNotFound());
    }

    @Test
    void soQuemPerguntouEscolheASolucao() throws Exception {
        String topico = criarTopico();
        String resposta = topico + "/respostas/" + responder(topico);
        pedir(PUT, resposta + "/solucao", beto, null).andExpect(status().isForbidden());
        pedir(PUT, resposta + "/solucao", ana, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RESOLVIDO"))
                .andExpect(jsonPath("$.respostas[0].solucao").value(true));
        // Apagar a solução reabre a dúvida
        pedir(DELETE, resposta, beto, null).andExpect(jsonPath("$.estado").value("ABERTO"))
                .andExpect(jsonPath("$.respostas").isEmpty());
    }

    @Test
    void respostaSoPodeSerAlteradaPorQuemEscreveu() throws Exception {
        String topico = criarTopico();
        String resposta = topico + "/respostas/" + responder(topico);
        pedir(PUT, resposta, ana, RESPOSTA).andExpect(status().isForbidden());
        pedir(PUT, resposta, beto, "{\"mensagem\":\"Editada\"}")
                .andExpect(jsonPath("$.respostas[0].mensagem").value("Editada"));
        pedir(PUT, "/api/topicos/1/respostas/999999", beto, RESPOSTA).andExpect(status().isNotFound());
    }

    private String tokenDe(String nome, Perfil perfil) {
        return tokens.gerarToken(usuarios.save(
                Usuario.builder().username(nome).senha("!").perfil(perfil).build()));
    }

    private String criarTopico() throws Exception {
        String corpo = pedir(POST, "/api/topicos", ana, TOPICO).andReturn().getResponse().getContentAsString();
        return "/api/topicos/" + JsonPath.read(corpo, "$.id");
    }

    private Integer responder(String topico) throws Exception {
        String corpo = pedir(POST, topico + "/respostas", beto, RESPOSTA)
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.respostas[0].id");
    }

    private ResultActions pedir(HttpMethod metodo, String url, String token, String corpo) throws Exception {
        MockHttpServletRequestBuilder pedido = MockMvcRequestBuilders.request(metodo, url);
        if (token != null) pedido.header("Authorization", "Bearer " + token);
        if (corpo != null) pedido.contentType(MediaType.APPLICATION_JSON).content(corpo);
        return mvc.perform(pedido);
    }
}
