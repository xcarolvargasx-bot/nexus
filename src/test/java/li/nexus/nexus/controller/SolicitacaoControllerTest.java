
package li.nexus.nexus.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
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

import li.nexus.nexus.dto.SolicitacaoGetDTO;
import li.nexus.nexus.dto.SolicitacaoPostDTO;
import li.nexus.nexus.enums.EstadoSolicitacao;
import li.nexus.nexus.exception.GlobalExceptionHandler;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;
import li.nexus.nexus.exception.SolicitacaoNaoEncontradaException;
import li.nexus.nexus.service.SolicitacaoService;

@ExtendWith(MockitoExtension.class)
class SolicitacaoControllerTest {

    @Mock
    private SolicitacaoService solicitacaoService;

    @InjectMocks
    private SolicitacaoController solicitacaoController;

    private MockMvc mockMvc;

    private SolicitacaoGetDTO response;

    private static final Long ID = 1L;

    private static final String JSON_SOLICITACAO = """
        {
            "clienteNome": "Cliente Teste",
            "gerenteNome": "Gerente Teste",
            "pedidoId": 1,
            "desconto": 5,
            "justificativa": "Desconto comercial",
            "estadoSolicitacao": "PENDENTE"
        }
        """;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
            .standaloneSetup(solicitacaoController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        response = new SolicitacaoGetDTO(
            "Cliente Teste",
            "Gerente Teste",
            1L,
            5,
            "Desconto comercial",
            EstadoSolicitacao.PENDENTE,
            null
        );
    }

    @Test
    void deveCadastrarSolicitacaoComDescontoDeCincoPorCento()
            throws Exception {

        when(solicitacaoService.saveSolicitacao(
                any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_SOLICITACAO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.clienteNome")
                .value("Cliente Teste"))
            .andExpect(jsonPath("$.gerenteNome")
                .value("Gerente Teste"))
            .andExpect(jsonPath("$.pedidoId").value(1))
            .andExpect(jsonPath("$.desconto").value(5))
            .andExpect(jsonPath("$.justificativa")
                .value("Desconto comercial"))
            .andExpect(jsonPath("$.estadoSolicitacao")
                .value("PENDENTE"))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(solicitacaoService).saveSolicitacao(
            argThat(dto ->
                Integer.valueOf(5).equals(dto.getDesconto())
                && Long.valueOf(1L).equals(dto.getPedidoId())
            )
        );
    }

    @Test
    void deveCadastrarSolicitacaoComDescontoDeDezPorCento()
            throws Exception {

        response.setDesconto(10);

        when(solicitacaoService.saveSolicitacao(
                any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = JSON_SOLICITACAO.replace(
            "\"desconto\": 5",
            "\"desconto\": 10"
        );

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.desconto").value(10));

        verify(solicitacaoService).saveSolicitacao(
            argThat(dto ->
                Integer.valueOf(10).equals(dto.getDesconto())
            )
        );
    }

    @Test
    void naoDeveCadastrarSolicitacaoComDescontoAcimaDeDez()
            throws Exception {

        String json = JSON_SOLICITACAO.replace(
            "\"desconto\": 5",
            "\"desconto\": 11"
        );

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }

    @Test
    void naoDeveCadastrarSolicitacaoComDescontoNulo()
            throws Exception {

        String json = JSON_SOLICITACAO.replace(
            "\"desconto\": 5",
            "\"desconto\": null"
        );

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }

    @Test
    void naoDeveCadastrarSolicitacaoComJustificativaVazia()
            throws Exception {

        String json = JSON_SOLICITACAO.replace(
            "\"Desconto comercial\"", "\"\""
        );

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }

    @Test
    void naoDeveCadastrarSolicitacaoComJustificativaNula()
            throws Exception {

        String json = JSON_SOLICITACAO.replace(
            "\"Desconto comercial\"", "null"
        );

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }

    @Test
    void naoDeveCadastrarSolicitacaoComJustificativaEmBranco()
            throws Exception {

        String json = JSON_SOLICITACAO.replace(
            "\"Desconto comercial\"", "\"   \""
        );

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }

    @Test
    void naoDeveCadastrarSolicitacaoComEstadoInvalido()
            throws Exception {

        String json = JSON_SOLICITACAO.replace(
            "PENDENTE", "INVALIDO"
        );

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }

    @Test
    void naoDeveCadastrarSolicitacaoComClienteInexistente()
            throws Exception {

        when(solicitacaoService.saveSolicitacao(
                any(SolicitacaoPostDTO.class)))
            .thenThrow(new NomeNaoEncontradoException(
                "Cliente nao encontrado"
            ));

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_SOLICITACAO))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveCadastrarSolicitacaoComGerenteInexistente()
            throws Exception {

        when(solicitacaoService.saveSolicitacao(
                any(SolicitacaoPostDTO.class)))
            .thenThrow(new NomeNaoEncontradoException(
                "Gerente nao encontrado"
            ));

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_SOLICITACAO))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveCadastrarSolicitacaoComPedidoInexistente()
            throws Exception {

        when(solicitacaoService.saveSolicitacao(
                any(SolicitacaoPostDTO.class)))
            .thenThrow(new PedidoNaoEncontradoException(
                "Pedido nao encontrado"
            ));

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_SOLICITACAO))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveCadastrarSolicitacaoComJsonVazio()
            throws Exception {

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }

    @Test
    void deveListarSolicitacoes() throws Exception {

        when(solicitacaoService.getSolicitacaos())
            .thenReturn(List.of(response));

        mockMvc.perform(get("/solicitacoes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].clienteNome")
                .value("Cliente Teste"))
            .andExpect(jsonPath("$[0].desconto").value(5))
            .andExpect(jsonPath("$[0].estadoSolicitacao")
                .value("PENDENTE"));

        verify(solicitacaoService).getSolicitacaos();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremSolicitacoes()
            throws Exception {

        when(solicitacaoService.getSolicitacaos())
            .thenThrow(new NenhumDadoEncontradoException(
                "Nenhum dado encontrado"
            ));

        mockMvc.perform(get("/solicitacoes"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarSolicitacaoPorId() throws Exception {

        when(solicitacaoService.getSolicitacaoById(ID))
            .thenReturn(response);

        mockMvc.perform(get("/solicitacoes/{id}", ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.clienteNome")
                .value("Cliente Teste"))
            .andExpect(jsonPath("$.gerenteNome")
                .value("Gerente Teste"))
            .andExpect(jsonPath("$.desconto").value(5))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(solicitacaoService).getSolicitacaoById(ID);
    }

    @Test
    void naoDeveBuscarSolicitacaoInexistente()
            throws Exception {

        when(solicitacaoService.getSolicitacaoById(99L))
            .thenThrow(new SolicitacaoNaoEncontradaException(
                "Solicitacao nao encontrada"
            ));

        mockMvc.perform(get("/solicitacoes/{id}", 99L))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveBuscarSolicitacaoComIdInvalido()
            throws Exception {

        mockMvc.perform(get("/solicitacoes/{id}", "abc"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }

    @Test
    void deveAprovarSolicitacao() throws Exception {

        response.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "estadoSolicitacao": "APROVADA"
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoSolicitacao")
                .value("APROVADA"));

        verify(solicitacaoService).patchSolicitacao(
            eq(ID),
            argThat(dto ->
                dto.getEstadoSolicitacao()
                    == EstadoSolicitacao.APROVADA
            )
        );
    }

    @Test
    void deveCancelarSolicitacao() throws Exception {

        response.setEstadoSolicitacao(
            EstadoSolicitacao.CANCELADA
        );

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "estadoSolicitacao": "CANCELADA"
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoSolicitacao")
                .value("CANCELADA"));

        verify(solicitacaoService).patchSolicitacao(
            eq(ID),
            argThat(dto ->
                dto.getEstadoSolicitacao()
                    == EstadoSolicitacao.CANCELADA
            )
        );
    }

    @Test
    void deveAtualizarDesconto() throws Exception {

        response.setDesconto(10);

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "desconto": 10
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.desconto").value(10));

        verify(solicitacaoService).patchSolicitacao(
            eq(ID),
            argThat(dto ->
                Integer.valueOf(10).equals(dto.getDesconto())
            )
        );
    }

    @Test
    void deveAtualizarJustificativa() throws Exception {

        response.setJustificativa("Nova justificativa");

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "justificativa": "Nova justificativa"
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.justificativa")
                .value("Nova justificativa"));

        verify(solicitacaoService).patchSolicitacao(
            eq(ID),
            argThat(dto ->
                "Nova justificativa".equals(
                    dto.getJustificativa()
                )
            )
        );
    }

    @Test
    void deveAtualizarDataDecisao() throws Exception {

        LocalDateTime data = LocalDateTime.of(
            2026, 11, 30, 10, 0
        );

        response.setDataDecisao(data);

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "dataDecisao": "%s"
            }
            """.formatted(data);

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.dataDecisao").exists());

        verify(solicitacaoService).patchSolicitacao(
            eq(ID),
            argThat(dto ->
                data.equals(dto.getDataDecisao())
            )
        );
    }

    @Test
    void deveAtualizarClienteDaSolicitacao()
            throws Exception {

        response.setClienteNome("Novo Cliente");

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "clienteNome": "Novo Cliente"
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.clienteNome")
                .value("Novo Cliente"));

        verify(solicitacaoService).patchSolicitacao(
            eq(ID),
            argThat(dto ->
                "Novo Cliente".equals(dto.getClienteNome())
            )
        );
    }

    @Test
    void deveAtualizarGerenteDaSolicitacao()
            throws Exception {

        response.setGerenteNome("Novo Gerente");

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "gerenteNome": "Novo Gerente"
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.gerenteNome")
                .value("Novo Gerente"));

        verify(solicitacaoService).patchSolicitacao(
            eq(ID),
            argThat(dto ->
                "Novo Gerente".equals(dto.getGerenteNome())
            )
        );
    }

    @Test
    void deveAtualizarPedidoDaSolicitacao()
            throws Exception {

        response.setPedidoId(2L);

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "pedidoId": 2
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.pedidoId").value(2));

        verify(solicitacaoService).patchSolicitacao(
            eq(ID),
            argThat(dto ->
                Long.valueOf(2L).equals(dto.getPedidoId())
            )
        );
    }

    @Test
    void naoDeveAtualizarSolicitacaoComClienteInexistente()
            throws Exception {

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenThrow(new NomeNaoEncontradoException(
                "Cliente nao encontrado"
            ));

        String json = """
            {
                "clienteNome": "Cliente Inexistente"
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAtualizarSolicitacaoComGerenteInexistente()
            throws Exception {

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenThrow(new NomeNaoEncontradoException(
                "Gerente nao encontrado"
            ));

        String json = """
            {
                "gerenteNome": "Gerente Inexistente"
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAtualizarSolicitacaoComPedidoInexistente()
            throws Exception {

        when(solicitacaoService.patchSolicitacao(
                eq(ID), any(SolicitacaoPostDTO.class)))
            .thenThrow(new PedidoNaoEncontradoException(
                "Pedido nao encontrado"
            ));

        String json = """
            {
                "pedidoId": 99
            }
            """;

        mockMvc.perform(patch("/solicitacoes/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAtualizarSolicitacaoInexistente()
            throws Exception {

        when(solicitacaoService.patchSolicitacao(
                eq(99L), any(SolicitacaoPostDTO.class)))
            .thenThrow(new SolicitacaoNaoEncontradaException(
                "Solicitacao nao encontrada"
            ));

        mockMvc.perform(patch("/solicitacoes/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_SOLICITACAO))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirSolicitacao() throws Exception {

        mockMvc.perform(delete("/solicitacoes/{id}", ID))
            .andExpect(status().isOk());

        verify(solicitacaoService).deleteSolicitacaoById(ID);
    }

    @Test
    void naoDeveExcluirSolicitacaoInexistente()
            throws Exception {

        doThrow(new SolicitacaoNaoEncontradaException(
            "Solicitacao nao encontrada"
        )).when(solicitacaoService)
            .deleteSolicitacaoById(99L);

        mockMvc.perform(delete("/solicitacoes/{id}", 99L))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAceitarJsonInvalido() throws Exception {

        mockMvc.perform(post("/solicitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{json invalido}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(solicitacaoService);
    }
}
