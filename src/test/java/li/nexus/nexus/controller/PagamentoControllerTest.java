
package li.nexus.nexus.controller;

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

import li.nexus.nexus.dto.PagamentoGetDTO;
import li.nexus.nexus.dto.PagamentoPostDTO;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.FormaPagamento;
import li.nexus.nexus.exception.GlobalExceptionHandler;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.PagamentoNaoEncontradoException;
import li.nexus.nexus.service.PagamentoService;

@ExtendWith(MockitoExtension.class)
class PagamentoControllerTest {

    @Mock
    private PagamentoService pagamentoService;

    @InjectMocks
    private PagamentoController pagamentoController;

    private MockMvc mockMvc;

    private PagamentoGetDTO response;

    private static final Long ID = 1L;

    private static final String JSON_PAGAMENTO = """
        {
            "estadoPagamento": "PENDENTE",
            "formaPagamento": "PIX"
        }
        """;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
            .standaloneSetup(pagamentoController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        response = new PagamentoGetDTO(
            EstadoPagamento.PENDENTE,
            FormaPagamento.PIX
        );
    }

    @Test
    void deveCadastrarPagamentoPix() throws Exception {

        when(pagamentoService.savePagamento(
                any(PagamentoPostDTO.class)))
            .thenReturn(response);

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_PAGAMENTO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoPagamento")
                .value("PENDENTE"))
            .andExpect(jsonPath("$.formaPagamento")
                .value("PIX"))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(pagamentoService).savePagamento(
            argThat(dto ->
                dto.getEstadoPagamento() == EstadoPagamento.PENDENTE
                && dto.getFormaPagamento() == FormaPagamento.PIX
            )
        );
    }

    @Test
    void deveCadastrarPagamentoDinheiro() throws Exception {

        response.setFormaPagamento(FormaPagamento.DINHEIRO);
        response.setEstadoPagamento(EstadoPagamento.PAGO);

        when(pagamentoService.savePagamento(
                any(PagamentoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "estadoPagamento": "PAGO",
                "formaPagamento": "DINHEIRO"
            }
            """;

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.formaPagamento")
                .value("DINHEIRO"))
            .andExpect(jsonPath("$.estadoPagamento")
                .value("PAGO"));

        verify(pagamentoService).savePagamento(
            argThat(dto ->
                dto.getFormaPagamento() == FormaPagamento.DINHEIRO
                && dto.getEstadoPagamento() == EstadoPagamento.PAGO
            )
        );
    }

    @Test
    void deveCadastrarPagamentoLimite() throws Exception {

        response.setFormaPagamento(FormaPagamento.LIMITE);

        when(pagamentoService.savePagamento(
                any(PagamentoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "estadoPagamento": "PENDENTE",
                "formaPagamento": "LIMITE"
            }
            """;

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.formaPagamento")
                .value("LIMITE"));

        verify(pagamentoService).savePagamento(
            argThat(dto ->
                dto.getFormaPagamento() == FormaPagamento.LIMITE
            )
        );
    }

    @Test
    void naoDeveCadastrarPagamentoComEstadoNulo() throws Exception {

        String json = """
            {
                "estadoPagamento": null,
                "formaPagamento": "PIX"
            }
            """;

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void naoDeveCadastrarPagamentoComFormaNula() throws Exception {

        String json = """
            {
                "estadoPagamento": "PENDENTE",
                "formaPagamento": null
            }
            """;

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void naoDeveCadastrarPagamentoComEstadoInvalido() throws Exception {

        String json = """
            {
                "estadoPagamento": "INVALIDO",
                "formaPagamento": "PIX"
            }
            """;

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void naoDeveCadastrarPagamentoComFormaInvalida() throws Exception {

        String json = """
            {
                "estadoPagamento": "PENDENTE",
                "formaPagamento": "INVALIDA"
            }
            """;

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void naoDeveCadastrarPagamentoComJsonVazio() throws Exception {

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void deveListarPagamentos() throws Exception {

        when(pagamentoService.getPagamentos())
            .thenReturn(List.of(response));

        mockMvc.perform(get("/pagamentos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].estadoPagamento")
                .value("PENDENTE"))
            .andExpect(jsonPath("$[0].formaPagamento")
                .value("PIX"));

        verify(pagamentoService).getPagamentos();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremPagamentos() throws Exception {

        when(pagamentoService.getPagamentos())
            .thenThrow(new NenhumDadoEncontradoException(
                "Nenhum dado encontrado"
            ));

        mockMvc.perform(get("/pagamentos"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarPagamentoPorId() throws Exception {

        when(pagamentoService.getPagamentoById(ID))
            .thenReturn(response);

        mockMvc.perform(get("/pagamentos/{id}", ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoPagamento")
                .value("PENDENTE"))
            .andExpect(jsonPath("$.formaPagamento")
                .value("PIX"))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(pagamentoService).getPagamentoById(ID);
    }

    @Test
    void naoDeveBuscarPagamentoInexistente() throws Exception {

        when(pagamentoService.getPagamentoById(99L))
            .thenThrow(new PagamentoNaoEncontradoException(
                "Pagamento nao encontrado"
            ));

        mockMvc.perform(get("/pagamentos/{id}", 99L))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveBuscarPagamentoComIdInvalido() throws Exception {

        mockMvc.perform(get("/pagamentos/{id}", "abc"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void deveAtualizarEstadoParaPago() throws Exception {

        response.setEstadoPagamento(EstadoPagamento.PAGO);

        when(pagamentoService.patchPagamento(
                eq(ID), any(PagamentoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "estadoPagamento": "PAGO"
            }
            """;

        mockMvc.perform(patch("/pagamentos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoPagamento")
                .value("PAGO"));

        verify(pagamentoService).patchPagamento(
            eq(ID),
            argThat(dto ->
                dto.getEstadoPagamento() == EstadoPagamento.PAGO
            )
        );
    }

    @Test
    void deveCancelarPagamento() throws Exception {

        response.setEstadoPagamento(EstadoPagamento.CANCELADO);

        when(pagamentoService.patchPagamento(
                eq(ID), any(PagamentoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "estadoPagamento": "CANCELADO"
            }
            """;

        mockMvc.perform(patch("/pagamentos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoPagamento")
                .value("CANCELADO"));

        verify(pagamentoService).patchPagamento(
            eq(ID),
            argThat(dto ->
                dto.getEstadoPagamento() == EstadoPagamento.CANCELADO
            )
        );
    }

    @Test
    void deveAtualizarFormaDePagamento() throws Exception {

        response.setFormaPagamento(FormaPagamento.DINHEIRO);

        when(pagamentoService.patchPagamento(
                eq(ID), any(PagamentoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "formaPagamento": "DINHEIRO"
            }
            """;

        mockMvc.perform(patch("/pagamentos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.formaPagamento")
                .value("DINHEIRO"));

        verify(pagamentoService).patchPagamento(
            eq(ID),
            argThat(dto ->
                dto.getFormaPagamento() == FormaPagamento.DINHEIRO
            )
        );
    }

    @Test
    void naoDeveAtualizarPagamentoInexistente() throws Exception {

        when(pagamentoService.patchPagamento(
                eq(99L), any(PagamentoPostDTO.class)))
            .thenThrow(new PagamentoNaoEncontradoException(
                "Pagamento nao encontrado"
            ));

        mockMvc.perform(patch("/pagamentos/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_PAGAMENTO))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirPagamento() throws Exception {

        mockMvc.perform(delete("/pagamentos/{id}", ID))
            .andExpect(status().isOk());

        verify(pagamentoService).deletePagamentoById(ID);
    }

    @Test
    void naoDeveExcluirPagamentoInexistente() throws Exception {

        doThrow(new PagamentoNaoEncontradoException(
            "Pagamento nao encontrado"
        )).when(pagamentoService).deletePagamentoById(99L);

        mockMvc.perform(delete("/pagamentos/{id}", 99L))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAceitarJsonInvalido() throws Exception {

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{json invalido}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pagamentoService);
    }
}
