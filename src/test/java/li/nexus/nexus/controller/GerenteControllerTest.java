
package li.nexus.nexus.controller;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import li.nexus.nexus.dto.GerenteGetDTO;
import li.nexus.nexus.dto.GerentePostDTO;
import li.nexus.nexus.exception.CPFJaCadastradoException;
import li.nexus.nexus.exception.CPFNaoEncontradoException;
import li.nexus.nexus.exception.GlobalExceptionHandler;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.service.GerenteService;

@ExtendWith(MockitoExtension.class)
class GerenteControllerTest {

    @Mock
    private GerenteService gerenteService;

    @InjectMocks
    private GerenteController gerenteController;

    private MockMvc mockMvc;

    private GerenteGetDTO response;

    private static final String CPF = "12345678909";

    private static final String JSON_GERENTE = """
        {
            "nome": "Gerente Teste",
            "email": "gerente@email.com",
            "telefone": "5548999999999",
            "cpf": "12345678909",
            "senha": "SenhaTeste123"
        }
        """;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
            .standaloneSetup(gerenteController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        response = new GerenteGetDTO(
            "Gerente Teste",
            "gerente@email.com",
            "5548999999999",
            CPF
        );
    }

    @Test
    void deveCadastrarGerente() throws Exception {

        when(gerenteService.saveGerente(any(GerentePostDTO.class)))
            .thenReturn(response);

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_GERENTE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Gerente Teste"))
            .andExpect(jsonPath("$.cpf").value(CPF))
            .andExpect(jsonPath("$.email").value("gerente@email.com"));

        verify(gerenteService).saveGerente(any(GerentePostDTO.class));
    }

    @Test
    void naoDeveCadastrarCpfDuplicado() throws Exception {

        when(gerenteService.saveGerente(any(GerentePostDTO.class)))
            .thenThrow(new CPFJaCadastradoException(
                "Gerente ja cadastrado com este CPF"
            ));

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_GERENTE))
            .andExpect(status().isConflict());
    }

    @Test
    void naoDeveCadastrarGerenteComNomeVazio() throws Exception {

        String json = JSON_GERENTE.replace(
            "\"Gerente Teste\"", "\"\""
        );

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(gerenteService);
    }

    @Test
    void naoDeveCadastrarGerenteComEmailInvalido() throws Exception {

        String json = JSON_GERENTE.replace(
            "gerente@email.com", "email-invalido"
        );

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(gerenteService);
    }

    @Test
    void naoDeveCadastrarGerenteComCpfInvalido() throws Exception {

        String json = JSON_GERENTE.replace(
            CPF, "123"
        );

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(gerenteService);
    }

    @Test
    void naoDeveCadastrarGerenteComCpfFormatado() throws Exception {

        String json = JSON_GERENTE.replace(
            CPF, "123.456.789-09"
        );

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(gerenteService);
    }

    @Test
    void naoDeveCadastrarGerenteComTelefoneInvalido() throws Exception {

        String json = JSON_GERENTE.replace(
            "5548999999999", "123456"
        );

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(gerenteService);
    }

    @Test
    void naoDeveCadastrarGerenteComSenhaCurta() throws Exception {

        String json = JSON_GERENTE.replace(
            "SenhaTeste123", "123456"
        );

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(gerenteService);
    }

    @Test
    void naoDeveCadastrarGerenteComSenhaVazia() throws Exception {

        String json = JSON_GERENTE.replace(
            "SenhaTeste123", ""
        );

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(gerenteService);
    }

    @Test
    void naoDeveExporDadosSensiveisNaResposta() throws Exception {

        when(gerenteService.saveGerente(any(GerentePostDTO.class)))
            .thenReturn(response);

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_GERENTE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").doesNotExist())
            .andExpect(jsonPath("$.senha").doesNotExist())
            .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void deveListarGerentes() throws Exception {

        when(gerenteService.getGerentes())
            .thenReturn(List.of(response));

        mockMvc.perform(get("/gerentes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].nome").value("Gerente Teste"))
            .andExpect(jsonPath("$[0].cpf").value(CPF))
            .andExpect(jsonPath("$[0].senha").doesNotExist())
            .andExpect(jsonPath("$[0].senhaHash").doesNotExist())
            .andExpect(jsonPath("$[0].id").doesNotExist());

        verify(gerenteService).getGerentes();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremGerentes() throws Exception {

        when(gerenteService.getGerentes())
            .thenThrow(new NenhumDadoEncontradoException(
                "Nenhum dado encontrado"
            ));

        mockMvc.perform(get("/gerentes"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarGerentePorCpf() throws Exception {

        when(gerenteService.getGerenteByCpf(CPF))
            .thenReturn(response);

        mockMvc.perform(get("/gerentes/{cpf}", CPF))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Gerente Teste"))
            .andExpect(jsonPath("$.cpf").value(CPF))
            .andExpect(jsonPath("$.id").doesNotExist())
            .andExpect(jsonPath("$.senha").doesNotExist())
            .andExpect(jsonPath("$.senhaHash").doesNotExist());

        verify(gerenteService).getGerenteByCpf(CPF);
    }

    @Test
    void naoDeveBuscarGerenteInexistente() throws Exception {

        when(gerenteService.getGerenteByCpf(CPF))
            .thenThrow(new CPFNaoEncontradoException(
                "Gerente nao encontrado"
            ));

        mockMvc.perform(get("/gerentes/{cpf}", CPF))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarGerente() throws Exception {

        response.setNome("Gerente Atualizado");

        when(gerenteService.patchGerente(
                eq(CPF), any(GerentePostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "nome": "Gerente Atualizado"
            }
            """;

        mockMvc.perform(patch("/gerentes/{cpf}", CPF)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Gerente Atualizado"));

        verify(gerenteService).patchGerente(
            eq(CPF), any(GerentePostDTO.class)
        );
    }

    @Test
    void naoDeveAtualizarGerenteInexistente() throws Exception {

        when(gerenteService.patchGerente(
                eq(CPF), any(GerentePostDTO.class)))
            .thenThrow(new CPFNaoEncontradoException(
                "Gerente nao encontrado"
            ));

        mockMvc.perform(patch("/gerentes/{cpf}", CPF)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_GERENTE))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirGerente() throws Exception {

        mockMvc.perform(delete("/gerentes/{cpf}", CPF))
            .andExpect(status().isOk());

        verify(gerenteService).deleteGerenteByCpf(CPF);
    }

    @Test
    void naoDeveExcluirGerenteInexistente() throws Exception {

        doThrow(new CPFNaoEncontradoException(
            "Gerente nao encontrado"
        )).when(gerenteService).deleteGerenteByCpf(CPF);

        mockMvc.perform(delete("/gerentes/{cpf}", CPF))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAceitarJsonInvalido() throws Exception {

        mockMvc.perform(post("/gerentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{json invalido}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(gerenteService);
    }
}
