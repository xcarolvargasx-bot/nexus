
package li.nexus.nexus.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import li.nexus.nexus.dto.ClienteGetDTO;
import li.nexus.nexus.dto.ClientePostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.enums.CategoriaCliente;
import li.nexus.nexus.exception.CNPJJaCadastradoException;
import li.nexus.nexus.exception.CNPJNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.mapper.ClienteMapper;
import li.nexus.nexus.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ClienteMapper clienteMapper;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente;
    private ClientePostDTO dto;
    private ClienteGetDTO response;

    private static final String CNPJ = "12345678000195";
    private static final String CNPJ_INEXISTENTE = "99999999000199";

    @BeforeEach
    void configurar() {

        cliente = new Cliente(
            1L,
            CNPJ,
            "Cliente Teste",
            "cliente@email.com",
            "48999999999",
            1000.0,
            CategoriaCliente.BASICO
        );

        dto = new ClientePostDTO(
            "Cliente Teste",
            "cliente@email.com",
            "48999999999",
            1000.0,
            CNPJ,
            CategoriaCliente.BASICO
        );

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
    void deveCadastrarCliente() {

        when(clienteRepository.existsByCnpj(CNPJ))
            .thenReturn(false);

        when(clienteMapper.toEntity(dto))
            .thenReturn(cliente);

        when(clienteRepository.save(cliente))
            .thenReturn(cliente);

        when(clienteMapper.toGetDTO(cliente))
            .thenReturn(response);

        ClienteGetDTO resultado =
            clienteService.saveCliente(dto);

        assertNotNull(resultado);
        assertEquals("Cliente Teste", resultado.getNome());
        assertEquals(CNPJ, resultado.getCnpj());
        assertEquals(CategoriaCliente.BASICO, resultado.getCategoria());

        verify(clienteRepository).save(cliente);
    }

    @Test
    void naoDeveCadastrarCnpjDuplicado() {

        when(clienteRepository.existsByCnpj(CNPJ))
            .thenReturn(true);

        assertThrows(
            CNPJJaCadastradoException.class,
            () -> clienteService.saveCliente(dto)
        );

        verify(clienteRepository, never()).save(any());
        verifyNoInteractions(clienteMapper);
    }

    @Test
    void deveCadastrarClienteVip() {

        dto.setCategoria(CategoriaCliente.VIP);
        cliente.setCategoria(CategoriaCliente.VIP);
        response.setCategoria(CategoriaCliente.VIP);

        when(clienteRepository.existsByCnpj(CNPJ))
            .thenReturn(false);

        when(clienteMapper.toEntity(dto))
            .thenReturn(cliente);

        when(clienteRepository.save(cliente))
            .thenReturn(cliente);

        when(clienteMapper.toGetDTO(cliente))
            .thenReturn(response);

        ClienteGetDTO resultado =
            clienteService.saveCliente(dto);

        assertNotNull(resultado);
        assertEquals(CategoriaCliente.VIP, resultado.getCategoria());

        verify(clienteRepository).save(cliente);
    }

    @Test
    void deveListarClientes() {

        List<Cliente> clientes = List.of(cliente);

        when(clienteRepository.findAll())
            .thenReturn(clientes);

        when(clienteMapper.toGetDTOList(clientes))
            .thenReturn(List.of(response));

        List<ClienteGetDTO> resultado =
            clienteService.getClientes();

        assertEquals(1, resultado.size());
        assertEquals(CNPJ, resultado.get(0).getCnpj());
    }

    @Test
    void naoDeveListarQuandoNaoExistiremClientes() {

        when(clienteRepository.findAll())
            .thenReturn(List.of());

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> clienteService.getClientes()
        );

        verifyNoInteractions(clienteMapper);
    }

    @Test
    void deveBuscarClientePorCnpj() {

        when(clienteRepository.existsByCnpj(CNPJ))
            .thenReturn(true);

        when(clienteRepository.findByCnpj(CNPJ))
            .thenReturn(cliente);

        when(clienteMapper.toGetDTO(cliente))
            .thenReturn(response);

        ClienteGetDTO resultado =
            clienteService.getClienteByCnpj(CNPJ);

        assertNotNull(resultado);
        assertEquals(CNPJ, resultado.getCnpj());
        assertEquals("Cliente Teste", resultado.getNome());

        verify(clienteRepository).findByCnpj(CNPJ);
    }

    @Test
    void naoDeveBuscarClienteInexistente() {

        when(clienteRepository.existsByCnpj(CNPJ_INEXISTENTE))
            .thenReturn(false);

        assertThrows(
            CNPJNaoEncontradoException.class,
            () -> clienteService.getClienteByCnpj(CNPJ_INEXISTENTE)
        );

        verify(clienteRepository, never()).findByCnpj(anyString());
    }

    @Test
    void deveAtualizarCliente() {

        dto.setNome("Cliente Atualizado");
        dto.setLimite(2000.0);

        response.setNome("Cliente Atualizado");
        response.setLimite(2000.0);

        when(clienteRepository.existsByCnpj(CNPJ))
            .thenReturn(true);

        when(clienteRepository.findByCnpj(CNPJ))
            .thenReturn(cliente);

        when(clienteRepository.save(cliente))
            .thenReturn(cliente);

        when(clienteMapper.toGetDTO(cliente))
            .thenReturn(response);

        ClienteGetDTO resultado =
            clienteService.patchCliente(CNPJ, dto);

        assertNotNull(resultado);
        assertEquals("Cliente Atualizado", resultado.getNome());
        assertEquals(2000.0, resultado.getLimite());

        verify(clienteMapper).updateEntity(cliente, dto);
        verify(clienteRepository).save(cliente);
    }

    @Test
    void deveAtualizarClienteParcialmente() {

        ClientePostDTO dtoParcial = new ClientePostDTO();

        dtoParcial.setTelefone("48988888888");

        response.setTelefone("48988888888");

        when(clienteRepository.existsByCnpj(CNPJ))
            .thenReturn(true);

        when(clienteRepository.findByCnpj(CNPJ))
            .thenReturn(cliente);

        when(clienteRepository.save(cliente))
            .thenReturn(cliente);

        when(clienteMapper.toGetDTO(cliente))
            .thenReturn(response);

        ClienteGetDTO resultado =
            clienteService.patchCliente(CNPJ, dtoParcial);

        assertNotNull(resultado);
        assertEquals("48988888888", resultado.getTelefone());

        verify(clienteMapper).updateEntity(cliente, dtoParcial);
        verify(clienteRepository).save(cliente);
    }

    @Test
    void naoDeveAtualizarClienteInexistente() {

        when(clienteRepository.existsByCnpj(CNPJ_INEXISTENTE))
            .thenReturn(false);

        assertThrows(
            CNPJNaoEncontradoException.class,
            () -> clienteService.patchCliente(CNPJ_INEXISTENTE, dto)
        );

        verify(clienteRepository, never()).save(any());
        verifyNoInteractions(clienteMapper);
    }

    @Test
    void deveExcluirCliente() {

        when(clienteRepository.existsByCnpj(CNPJ))
            .thenReturn(true);

        when(clienteRepository.findByCnpj(CNPJ))
            .thenReturn(cliente);

        assertDoesNotThrow(
            () -> clienteService.deleteClienteByCnpj(CNPJ)
        );

        verify(clienteRepository).delete(cliente);
    }

    @Test
    void naoDeveExcluirClienteInexistente() {

        when(clienteRepository.existsByCnpj(CNPJ_INEXISTENTE))
            .thenReturn(false);

        assertThrows(
            CNPJNaoEncontradoException.class,
            () -> clienteService.deleteClienteByCnpj(CNPJ_INEXISTENTE)
        );

        verify(clienteRepository, never()).delete(any());
    }
}
