
package li.nexus.nexus.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import li.nexus.nexus.dto.PedidoGetDTO;
import li.nexus.nexus.dto.PedidoPostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.entity.Pedido;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.exception.PagamentoNaoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;
import li.nexus.nexus.mapper.PedidoMapper;
import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.repository.PagamentoRepository;
import li.nexus.nexus.repository.PedidoRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private PedidoMapper pedidoMapper;

    @InjectMocks
    private PedidoService pedidoService;

    private Pedido pedido;
    private Cliente cliente;
    private Pagamento pagamento;
    private PedidoPostDTO dto;
    private PedidoGetDTO response;

    @BeforeEach
    void configurar() {
        cliente = new Cliente();
        cliente.setNome("Cliente Teste");

        pagamento = new Pagamento();

        pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setPagamento(pagamento);

        dto = new PedidoPostDTO();
        dto.setClienteNome("Cliente Teste");
        dto.setPagamentoId(1L);
        dto.setDataVencimento(LocalDate.now().plusDays(10));

        response = new PedidoGetDTO();
        response.setClienteNome("Cliente Teste");
        response.setDataVencimento(dto.getDataVencimento());
    }

    @Test
    void deveCadastrarPedido() {
        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(pagamentoRepository.existsById(1L))
            .thenReturn(true);

        when(clienteRepository.findByNome("Cliente Teste"))
            .thenReturn(cliente);

        when(pagamentoRepository.findById(1L))
            .thenReturn(Optional.of(pagamento));

        when(pedidoMapper.toEntity(dto))
            .thenReturn(pedido);

        when(pedidoRepository.save(pedido))
            .thenReturn(pedido);

        when(pedidoMapper.toGetDTO(pedido))
            .thenReturn(response);

        PedidoGetDTO resultado = pedidoService.savePedido(dto);

        assertNotNull(resultado);
        assertEquals("Cliente Teste", resultado.getClienteNome());
        assertEquals(cliente, pedido.getCliente());
        assertEquals(pagamento, pedido.getPagamento());

        verify(pedidoRepository).save(pedido);
    }

    @Test
    void naoDeveCadastrarPedidoComClienteInexistente() {
        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> pedidoService.savePedido(dto)
        );

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void naoDeveCadastrarPedidoComPagamentoInexistente() {
        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(pagamentoRepository.existsById(1L))
            .thenReturn(false);

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> pedidoService.savePedido(dto)
        );

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void deveListarPedidos() {
        List<Pedido> pedidos = List.of(pedido);

        when(pedidoRepository.findAll())
            .thenReturn(pedidos);

        when(pedidoMapper.toGetDTOList(pedidos))
            .thenReturn(List.of(response));

        List<PedidoGetDTO> resultado =
            pedidoService.getPedidos();

        assertEquals(1, resultado.size());
        assertEquals("Cliente Teste", resultado.get(0).getClienteNome());
    }

    @Test
    void naoDeveListarQuandoNaoExistiremPedidos() {
        when(pedidoRepository.findAll())
            .thenReturn(List.of());

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> pedidoService.getPedidos()
        );
    }

    @Test
    void deveBuscarPedidoPorId() {
        when(pedidoRepository.existsById(1L))
            .thenReturn(true);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.of(pedido));

        when(pedidoMapper.toGetDTO(pedido))
            .thenReturn(response);

        PedidoGetDTO resultado =
            pedidoService.getPedidoById(1L);

        assertNotNull(resultado);
        assertEquals("Cliente Teste", resultado.getClienteNome());
    }

    @Test
    void naoDeveBuscarPedidoInexistente() {
        when(pedidoRepository.existsById(99L))
            .thenReturn(false);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> pedidoService.getPedidoById(99L)
        );
    }

    @Test
    void deveAtualizarPedido() {
        when(pedidoRepository.existsById(1L))
            .thenReturn(true);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.of(pedido));

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(clienteRepository.findByNome("Cliente Teste"))
            .thenReturn(cliente);

        when(pagamentoRepository.findById(1L))
            .thenReturn(Optional.of(pagamento));

        when(pedidoRepository.save(pedido))
            .thenReturn(pedido);

        when(pedidoMapper.toGetDTO(pedido))
            .thenReturn(response);

        PedidoGetDTO resultado =
            pedidoService.patchPedido(1L, dto);

        assertNotNull(resultado);

        verify(pedidoMapper).updateEntity(pedido, dto);
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void deveAtualizarPedidoParcialmente() {
        PedidoPostDTO dtoParcial = new PedidoPostDTO();

        dtoParcial.setDataVencimento(
            LocalDate.now().plusDays(20)
        );

        when(pedidoRepository.existsById(1L))
            .thenReturn(true);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.of(pedido));

        when(pedidoRepository.save(pedido))
            .thenReturn(pedido);

        when(pedidoMapper.toGetDTO(pedido))
            .thenReturn(response);

        PedidoGetDTO resultado =
            pedidoService.patchPedido(1L, dtoParcial);

        assertNotNull(resultado);

        verify(pedidoMapper).updateEntity(pedido, dtoParcial);
        verify(pedidoRepository).save(pedido);

        verifyNoInteractions(clienteRepository);
        verifyNoInteractions(pagamentoRepository);
    }

    @Test
    void naoDeveAtualizarPedidoInexistente() {
        when(pedidoRepository.existsById(99L))
            .thenReturn(false);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> pedidoService.patchPedido(99L, dto)
        );

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void naoDeveAtualizarPedidoComClienteInexistente() {
        when(pedidoRepository.existsById(1L))
            .thenReturn(true);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.of(pedido));

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> pedidoService.patchPedido(1L, dto)
        );

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void naoDeveAtualizarPedidoComPagamentoInexistente() {
        when(pedidoRepository.existsById(1L))
            .thenReturn(true);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.of(pedido));

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(clienteRepository.findByNome("Cliente Teste"))
            .thenReturn(cliente);

        when(pagamentoRepository.findById(1L))
            .thenReturn(Optional.empty());

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> pedidoService.patchPedido(1L, dto)
        );

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void deveExcluirPedido() {
        when(pedidoRepository.existsById(1L))
            .thenReturn(true);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.of(pedido));

        assertDoesNotThrow(
            () -> pedidoService.deletePedidoById(1L)
        );

        verify(pedidoRepository).delete(pedido);
    }

    @Test
    void naoDeveExcluirPedidoInexistente() {
        when(pedidoRepository.existsById(99L))
            .thenReturn(false);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> pedidoService.deletePedidoById(99L)
        );

        verify(pedidoRepository, never()).delete(any());
    }
}
