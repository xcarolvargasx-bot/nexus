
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

import li.nexus.nexus.dto.ItemGetDTO;
import li.nexus.nexus.dto.ItemPostDTO;
import li.nexus.nexus.exception.GlobalExceptionHandler;
import li.nexus.nexus.exception.ItemNaoEncontradoException;
import li.nexus.nexus.exception.MaterialNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;
import li.nexus.nexus.service.ItemService;

@ExtendWith(MockitoExtension.class)
class ItemControllerTest {

    @Mock
    private ItemService itemService;

    @InjectMocks
    private ItemController itemController;

    private MockMvc mockMvc;

    private ItemGetDTO response;

    private static final Long ID = 1L;

    private static final String JSON_ITEM = """
        {
            "pedidoId": 1,
            "nomeMaterial": "Cimento",
            "quantidade": 10
        }
        """;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
            .standaloneSetup(itemController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        response = new ItemGetDTO(
            1L,
            "Cimento",
            10
        );
    }

    @Test
    void deveCadastrarItem() throws Exception {

        when(itemService.saveItem(any(ItemPostDTO.class)))
            .thenReturn(response);

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_ITEM))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.pedidoId").value(1))
            .andExpect(jsonPath("$.nomeMaterial").value("Cimento"))
            .andExpect(jsonPath("$.quantidade").value(10))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(itemService).saveItem(any(ItemPostDTO.class));
    }

    @Test
    void naoDeveCadastrarItemComPedidoInexistente() throws Exception {

        when(itemService.saveItem(any(ItemPostDTO.class)))
            .thenThrow(new PedidoNaoEncontradoException(
                "Pedido nao encontrado"
            ));

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_ITEM))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveCadastrarItemComMaterialInexistente() throws Exception {

        when(itemService.saveItem(any(ItemPostDTO.class)))
            .thenThrow(new MaterialNaoEncontradoException(
                "Material nao encontrado"
            ));

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_ITEM))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveCadastrarItemComPedidoIdNulo() throws Exception {

        String json = """
            {
                "pedidoId": null,
                "nomeMaterial": "Cimento",
                "quantidade": 10
            }
            """;

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    void naoDeveCadastrarItemComPedidoIdZero() throws Exception {

        String json = """
            {
                "pedidoId": 0,
                "nomeMaterial": "Cimento",
                "quantidade": 10
            }
            """;

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    void naoDeveCadastrarItemComPedidoIdNegativo() throws Exception {

        String json = """
            {
                "pedidoId": -1,
                "nomeMaterial": "Cimento",
                "quantidade": 10
            }
            """;

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    void naoDeveCadastrarItemComMaterialVazio() throws Exception {

        String json = """
            {
                "pedidoId": 1,
                "nomeMaterial": "",
                "quantidade": 10
            }
            """;

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    void naoDeveCadastrarItemComMaterialNulo() throws Exception {

        String json = """
            {
                "pedidoId": 1,
                "nomeMaterial": null,
                "quantidade": 10
            }
            """;

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    void naoDeveCadastrarItemComQuantidadeZero() throws Exception {

        String json = """
            {
                "pedidoId": 1,
                "nomeMaterial": "Cimento",
                "quantidade": 0
            }
            """;

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    void naoDeveCadastrarItemComQuantidadeNegativa() throws Exception {

        String json = """
            {
                "pedidoId": 1,
                "nomeMaterial": "Cimento",
                "quantidade": -5
            }
            """;

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    void deveListarItens() throws Exception {

        when(itemService.getItens())
            .thenReturn(List.of(response));

        mockMvc.perform(get("/itens"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].pedidoId").value(1))
            .andExpect(jsonPath("$[0].nomeMaterial").value("Cimento"))
            .andExpect(jsonPath("$[0].quantidade").value(10));

        verify(itemService).getItens();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremItens() throws Exception {

        when(itemService.getItens())
            .thenThrow(new NenhumDadoEncontradoException(
                "Nenhum dado encontrado"
            ));

        mockMvc.perform(get("/itens"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarItemPorId() throws Exception {

        when(itemService.getItemById(ID))
            .thenReturn(response);

        mockMvc.perform(get("/itens/{id}", ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.pedidoId").value(1))
            .andExpect(jsonPath("$.nomeMaterial").value("Cimento"))
            .andExpect(jsonPath("$.quantidade").value(10));

        verify(itemService).getItemById(ID);
    }

    @Test
    void naoDeveBuscarItemInexistente() throws Exception {

        when(itemService.getItemById(99L))
            .thenThrow(new ItemNaoEncontradoException(
                "Item nao encontrado"
            ));

        mockMvc.perform(get("/itens/{id}", 99L))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveBuscarItemComIdInvalido() throws Exception {

        mockMvc.perform(get("/itens/{id}", "abc"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    void deveAtualizarItem() throws Exception {

        response.setQuantidade(20);

        when(itemService.patchItem(
                eq(ID), any(ItemPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "quantidade": 20
            }
            """;

        mockMvc.perform(patch("/itens/{id}", ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.quantidade").value(20));

        verify(itemService).patchItem(
            eq(ID), any(ItemPostDTO.class)
        );
    }

    @Test
    void naoDeveAtualizarItemInexistente() throws Exception {

        when(itemService.patchItem(
                eq(99L), any(ItemPostDTO.class)))
            .thenThrow(new ItemNaoEncontradoException(
                "Item nao encontrado"
            ));

        mockMvc.perform(patch("/itens/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_ITEM))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirItem() throws Exception {

        mockMvc.perform(delete("/itens/{id}", ID))
            .andExpect(status().isOk());

        verify(itemService).deleteItemById(ID);
    }

    @Test
    void naoDeveExcluirItemInexistente() throws Exception {

        doThrow(new ItemNaoEncontradoException(
            "Item nao encontrado"
        )).when(itemService).deleteItemById(99L);

        mockMvc.perform(delete("/itens/{id}", 99L))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAceitarJsonInvalido() throws Exception {

        mockMvc.perform(post("/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{json invalido}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }
}
