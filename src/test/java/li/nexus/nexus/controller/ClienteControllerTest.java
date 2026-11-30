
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

import li.nexus.nexus.dto.ClienteGetDTO;
import li.nexus.nexus.dto.ClientePostDTO;
import li.nexus.nexus.enums.CategoriaCliente;
import li.nexus.nexus.exception.CNPJJaCadastradoException;
import li.nexus.nexus.exception.CNPJNaoEncontradoException;
import li.nexus.nexus.exception.GlobalExceptionHandler;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.service.ClienteService;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteController clienteController;

    private MockMvc mockMvc;

    private ClienteGetDTO response;

    private static final String CNPJ = "12345678000195";

    private static final String JSON_CLIENTE = """
        {
            "nome": "Cliente Teste",
            "email": "cliente@email.com",
            "telefone": "48999999999",
            "limite": 1000.0,
            "cnpj": "12345678000195",
            "categoria": "BASICO"
        }
        """;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
            .standaloneSetup(clienteController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        response = new ClienteGetDTO(
            "Cliente Teste",
            "cliente@email.com",
            "48999999999",
            1000.0,
            CNPJ,
            CategoriaCliente.BASICO
        );
    }

    @Test
    void deveCadastrarCliente() throws Exception {

        when(clienteService.saveCliente(any(ClientePostDTO.class)))
            .thenReturn(response);

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_CLIENTE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Cliente Teste"))
            .andExpect(jsonPath("$.cnpj").value(CNPJ))
            .andExpect(jsonPath("$.categoria").value("BASICO"))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(clienteService).saveCliente(any(ClientePostDTO.class));
    }

    @Test
    void naoDeveCadastrarCnpjDuplicado() throws Exception {

        when(clienteService.saveCliente(any(ClientePostDTO.class)))
            .thenThrow(new CNPJJaCadastradoException(
                "Cliente ja cadastrado com este CNPJ"
            ));

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_CLIENTE))
            .andExpect(status().isConflict());
    }

    @Test
    void naoDeveCadastrarClienteComNomeVazio() throws Exception {

        String json = JSON_CLIENTE.replace(
            "\"Cliente Teste\"", "\"\""
        );

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(clienteService);
    }

    @Test
    void naoDeveCadastrarClienteComEmailInvalido() throws Exception {

        String json = JSON_CLIENTE.replace(
            "cliente@email.com", "email-invalido"
        );

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(clienteService);
    }

    @Test
    void naoDeveCadastrarClienteComCnpjInvalido() throws Exception {

        String json = JSON_CLIENTE.replace(
            CNPJ, "123"
        );

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(clienteService);
    }

    @Test
    void naoDeveCadastrarClienteComCnpjFormatado() throws Exception {

        String json = JSON_CLIENTE.replace(
            CNPJ, "12.345.678/0001-95"
        );

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(clienteService);
    }

    @Test
    void naoDeveCadastrarClienteComLimiteNegativo() throws Exception {

        String json = JSON_CLIENTE.replace(
            "1000.0", "-100.0"
        );

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(clienteService);
    }

    @Test
    void deveListarClientes() throws Exception {

        when(clienteService.getClientes())
            .thenReturn(List.of(response));

        mockMvc.perform(get("/clientes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].nome").value("Cliente Teste"))
            .andExpect(jsonPath("$[0].cnpj").value(CNPJ));

        verify(clienteService).getClientes();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremClientes() throws Exception {

        when(clienteService.getClientes())
            .thenThrow(new NenhumDadoEncontradoException(
                "Nenhum dado encontrado"
            ));

        mockMvc.perform(get("/clientes"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarClientePorCnpj() throws Exception {

        when(clienteService.getClienteByCnpj(CNPJ))
            .thenReturn(response);

        mockMvc.perform(get("/clientes/{cnpj}", CNPJ))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Cliente Teste"))
            .andExpect(jsonPath("$.cnpj").value(CNPJ))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(clienteService).getClienteByCnpj(CNPJ);
    }

    @Test
    void naoDeveBuscarClienteInexistente() throws Exception {

        when(clienteService.getClienteByCnpj(CNPJ))
            .thenThrow(new CNPJNaoEncontradoException(
                "Cliente nao encontrado"
            ));

        mockMvc.perform(get("/clientes/{cnpj}", CNPJ))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarCliente() throws Exception {

        response.setNome("Cliente Atualizado");

        when(clienteService.patchCliente(
                eq(CNPJ), any(ClientePostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "nome": "Cliente Atualizado"
            }
            """;

        mockMvc.perform(patch("/clientes/{cnpj}", CNPJ)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Cliente Atualizado"));

        verify(clienteService).patchCliente(
            eq(CNPJ), any(ClientePostDTO.class)
        );
    }

    @Test
    void naoDeveAtualizarClienteInexistente() throws Exception {

        when(clienteService.patchCliente(
                eq(CNPJ), any(ClientePostDTO.class)))
            .thenThrow(new CNPJNaoEncontradoException(
                "Cliente nao encontrado"
            ));

        mockMvc.perform(patch("/clientes/{cnpj}", CNPJ)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_CLIENTE))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirCliente() throws Exception {

        mockMvc.perform(delete("/clientes/{cnpj}", CNPJ))
            .andExpect(status().isOk());

        verify(clienteService).deleteClienteByCnpj(CNPJ);
    }

    @Test
    void naoDeveExcluirClienteInexistente() throws Exception {

        doThrow(new CNPJNaoEncontradoException(
            "Cliente nao encontrado"
        )).when(clienteService).deleteClienteByCnpj(CNPJ);

        mockMvc.perform(delete("/clientes/{cnpj}", CNPJ))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAceitarJsonInvalido() throws Exception {

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{json invalido}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(clienteService);
    }
}
