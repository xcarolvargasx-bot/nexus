
package li.nexus.nexus.controller;

import java.time.LocalDate;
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

import li.nexus.nexus.dto.PedidoGetDTO;
import li.nexus.nexus.dto.PedidoPostDTO;
import li.nexus.nexus.enums.EstadoPedido;
import li.nexus.nexus.exception.GlobalExceptionHandler;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.exception.PagamentoNaoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;
import li.nexus.nexus.service.PedidoService;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    @InjectMocks
    private PedidoController pedidoController;

    private MockMvc mockMvc;

    private PedidoGetDTO response;

    private LocalDate dataVencimento;

    private String jsonPedido;

    private static final Long ID = 1L;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
            .standaloneSetup(pedidoController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        dataVencimento = LocalDate.now().plusDays(30);

        response = new PedidoGetDTO(
            dataVencimento,
            EstadoPedido.PENDENTE,
            "Cliente Teste"
        );

        jsonPedido = """
            {
                "dataVencimento": "%s",
                "estadoPedido": "PENDENTE",
                "clienteNome": "Cliente Teste",
                "pagamentoId": 1
            }
            """.formatted(dataVencimento);
    }

    @Test
    void deveCadastrarPedido() throws Exception {

        when(pedidoService.savePedido(any(PedidoPostDTO.class)))
            .thenReturn(response);

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonPedido))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoPedido").value("PENDENTE"))
            .andExpect(jsonPath("$.clienteNome").value("Cliente Teste"))
            .andExpect(jsonPath("$.dataVencimento").exists())
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(pedidoService).savePedido(
            argThat(dto ->
                dataVencimento.equals(dto.getDataVencimento())
                && dto.getEstadoPedido() == EstadoPedido.PENDENTE
                && "Cliente Teste".equals(dto.getClienteNome())
                && Long.valueOf(1L).equals(dto.getPagamentoId())
            )
        );
    }

    @Test
    void deveCadastrarPedidoComVencimentoHoje() throws Exception {

        LocalDate hoje = LocalDate.now();

        response.setDataVencimento(hoje);

        when(pedidoService.savePedido(any(PedidoPostDTO.class)))
            .thenReturn(response);

        String json = jsonPedido.replace(
            dataVencimento.toString(),
            hoje.toString()
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk());

        verify(pedidoService).savePedido(
            argThat(dto -> hoje.equals(dto.getDataVencimento()))
        );
    }

    @Test
    void naoDeveCadastrarPedidoComClienteInexistente() throws Exception {

        when(pedidoService.savePedido(any(PedidoPostDTO.class)))
            .thenThrow(new NomeNaoEncontradoException(
                "Cliente nao encontrado"
            ));

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonPedido))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveCadastrarPedidoComPagamentoInexistente() throws Exception {

        when(pedidoService.savePedido(any(PedidoPostDTO.class)))
            .thenThrow(new PagamentoNaoEncontradoException(
                "Pagamento nao encontrado"
            ));

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonPedido))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveCadastrarPedidoComDataNula() throws Exception {

        String json = jsonPedido.replace(
            "\"" + dataVencimento + "\"",
            "null"
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void naoDeveCadastrarPedidoComDataPassada() throws Exception {

        String json = jsonPedido.replace(
            dataVencimento.toString(),
            LocalDate.now().minusDays(1).toString()
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void naoDeveCadastrarPedidoComDataInvalida() throws Exception {

        String json = jsonPedido.replace(
            dataVencimento.toString(),
            "data-invalida"
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void naoDeveCadastrarPedidoComEstadoNulo() throws Exception {

        String json = jsonPedido.replace(
            "\"PENDENTE\"", "null"
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void naoDeveCadastrarPedidoComEstadoInvalido() throws Exception {

        String json = jsonPedido.replace(
            "PENDENTE", "INVALIDO"
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void naoDeveCadastrarPedidoComClienteVazio() throws Exception {

        String json = jsonPedido.replace(
            "\"Cliente Teste\"", "\"\""
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void naoDeveCadastrarPedidoComClienteNulo() throws Exception {

        String json = jsonPedido.replace(
            "\"Cliente Teste\"", "null"
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void naoDeveCadastrarPedidoComPagamentoIdNulo() throws Exception {

        String json = jsonPedido.replace(
            "\"pagamentoId\": 1",
            "\"pagamentoId\": null"
        );

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void naoDeveCadastrarPedidoComJsonVazio() throws Exception {

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void deveListarPedidos() throws Exception {

        when(pedidoService.getPedidos())
            .thenReturn(List.of(response));

        mockMvc.perform(get("/pedidos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].estadoPedido").value("PENDENTE"))
            .andExpect(jsonPath("$[0].clienteNome").value("Cliente Teste"));

        verify(pedidoService).getPedidos();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremPedidos() throws Exception {

        when(pedidoService.getPedidos())
            .thenThrow(new NenhumDadoEncontradoException(
                "Nenhum dado encontrado"
            ));

        mockMvc.perform(get("/pedidos"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarPedidoPorId() throws Exception {

        when(pedidoService.getPedidoById(ID))
            .thenReturn(response);

        mockMvc.perform(get("/pedidos/{id}", ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoPedido").value("PENDENTE"))
            .andExpect(jsonPath("$.clienteNome").value("Cliente Teste"))
            .andExpect(jsonPath("$.dataVencimento").exists())
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(pedidoService).getPedidoById(ID);
    }

    @Test
    void naoDeveBuscarPedidoInexistente() throws Exception {

        when(pedidoService.getPedidoById(99L))
            .thenThrow(new PedidoNaoEncontradoException(
                "Pedido nao encontrado"
            ));

        mockMvc.perform(get("/pedidos/{id}", 99L))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveBuscarPedidoComIdInvalido() throws Exception {

        mockMvc.perform(get("/pedidos/{id}", "abc"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void deveAprovarPedido() throws Exception {

        response.setEstadoPedido(EstadoPedido.APROVADO);

        when(pedidoService.patchPedido(
                eq(ID), any(PedidoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "estadoPedido": "APROVADO"
            }
            """;

        mockMvc.perform(patch("/pedidos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoPedido").value("APROVADO"));

        verify(pedidoService).patchPedido(
            eq(ID),
            argThat(dto ->
                dto.getEstadoPedido() == EstadoPedido.APROVADO
            )
        );
    }

    @Test
    void deveCancelarPedido() throws Exception {

        response.setEstadoPedido(EstadoPedido.CANCELADO);

        when(pedidoService.patchPedido(
                eq(ID), any(PedidoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "estadoPedido": "CANCELADO"
            }
            """;

        mockMvc.perform(patch("/pedidos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estadoPedido").value("CANCELADO"));

        verify(pedidoService).patchPedido(
            eq(ID),
            argThat(dto ->
                dto.getEstadoPedido() == EstadoPedido.CANCELADO
            )
        );
    }

    @Test
    void deveAtualizarDataDeVencimento() throws Exception {

        LocalDate novaData = LocalDate.now().plusDays(60);

        response.setDataVencimento(novaData);

        when(pedidoService.patchPedido(
                eq(ID), any(PedidoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "dataVencimento": "%s"
            }
            """.formatted(novaData);

        mockMvc.perform(patch("/pedidos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.dataVencimento").exists());

        verify(pedidoService).patchPedido(
            eq(ID),
            argThat(dto ->
                novaData.equals(dto.getDataVencimento())
            )
        );
    }

    @Test
    void deveAtualizarClienteDoPedido() throws Exception {

        response.setClienteNome("Novo Cliente");

        when(pedidoService.patchPedido(
                eq(ID), any(PedidoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "clienteNome": "Novo Cliente"
            }
            """;

        mockMvc.perform(patch("/pedidos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.clienteNome").value("Novo Cliente"));

        verify(pedidoService).patchPedido(
            eq(ID),
            argThat(dto ->
                "Novo Cliente".equals(dto.getClienteNome())
            )
        );
    }

    @Test
    void deveAtualizarPagamentoDoPedido() throws Exception {

        when(pedidoService.patchPedido(
                eq(ID), any(PedidoPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "pagamentoId": 2
            }
            """;

        mockMvc.perform(patch("/pedidos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk());

        verify(pedidoService).patchPedido(
            eq(ID),
            argThat(dto ->
                Long.valueOf(2L).equals(dto.getPagamentoId())
            )
        );
    }

    @Test
    void naoDeveAtualizarPedidoComClienteInexistente() throws Exception {

        when(pedidoService.patchPedido(
                eq(ID), any(PedidoPostDTO.class)))
            .thenThrow(new NomeNaoEncontradoException(
                "Cliente nao encontrado"
            ));

        String json = """
            {
                "clienteNome": "Cliente Inexistente"
            }
            """;

        mockMvc.perform(patch("/pedidos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAtualizarPedidoComPagamentoInexistente() throws Exception {

        when(pedidoService.patchPedido(
                eq(ID), any(PedidoPostDTO.class)))
            .thenThrow(new PagamentoNaoEncontradoException(
                "Pagamento nao encontrado"
            ));

        String json = """
            {
                "pagamentoId": 99
            }
            """;

        mockMvc.perform(patch("/pedidos/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAtualizarPedidoInexistente() throws Exception {

        when(pedidoService.patchPedido(
                eq(99L), any(PedidoPostDTO.class)))
            .thenThrow(new PedidoNaoEncontradoException(
                "Pedido nao encontrado"
            ));

        mockMvc.perform(patch("/pedidos/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonPedido))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirPedido() throws Exception {

        mockMvc.perform(delete("/pedidos/{id}", ID))
            .andExpect(status().isOk());

        verify(pedidoService).deletePedidoById(ID);
    }

    @Test
    void naoDeveExcluirPedidoInexistente() throws Exception {

        doThrow(new PedidoNaoEncontradoException(
            "Pedido nao encontrado"
        )).when(pedidoService).deletePedidoById(99L);

        mockMvc.perform(delete("/pedidos/{id}", 99L))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAceitarJsonInvalido() throws Exception {

        mockMvc.perform(post("/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{json invalido}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(pedidoService);
    }
}
