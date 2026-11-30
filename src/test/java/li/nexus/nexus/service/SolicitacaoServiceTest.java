
package li.nexus.nexus.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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

import li.nexus.nexus.dto.SolicitacaoGetDTO;
import li.nexus.nexus.dto.SolicitacaoPostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.entity.Pedido;
import li.nexus.nexus.entity.Solicitacao;
import li.nexus.nexus.enums.EstadoSolicitacao;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;
import li.nexus.nexus.exception.SolicitacaoNaoEncontradaException;
import li.nexus.nexus.mapper.SolicitacaoMapper;
import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.repository.GerenteRepository;
import li.nexus.nexus.repository.PedidoRepository;
import li.nexus.nexus.repository.SolicitacaoRepository;

@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {

    @Mock
    private SolicitacaoRepository solicitacaoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private GerenteRepository gerenteRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private SolicitacaoMapper solicitacaoMapper;

    @InjectMocks
    private SolicitacaoService solicitacaoService;

    private Solicitacao solicitacao;
    private Cliente cliente;
    private Gerente gerente;
    private Pedido pedido;
    private SolicitacaoPostDTO dto;
    private SolicitacaoGetDTO response;

    @BeforeEach
    void configurar() {

        cliente = new Cliente();
        cliente.setNome("Cliente Teste");

        gerente = new Gerente();
        gerente.setNome("Gerente Teste");

        pedido = new Pedido();
        pedido.setId(1L);

        solicitacao = new Solicitacao();
        solicitacao.setId(1L);
        solicitacao.setDesconto(5);
        solicitacao.setJustificativa("Desconto comercial");
        solicitacao.setEstadoSolicitacao(
            EstadoSolicitacao.PENDENTE
        );

        dto = new SolicitacaoPostDTO();
        dto.setClienteNome("Cliente Teste");
        dto.setGerenteNome("Gerente Teste");
        dto.setPedidoId(1L);
        dto.setDesconto(5);
        dto.setJustificativa("Desconto comercial");
        dto.setEstadoSolicitacao(
            EstadoSolicitacao.PENDENTE
        );

        response = new SolicitacaoGetDTO();
        response.setClienteNome("Cliente Teste");
        response.setGerenteNome("Gerente Teste");
        response.setPedidoId(1L);
        response.setDesconto(5);
        response.setJustificativa("Desconto comercial");
        response.setEstadoSolicitacao(
            EstadoSolicitacao.PENDENTE
        );
    }

    @Test
    void deveCadastrarSolicitacao() {

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(gerenteRepository.existsByNome("Gerente Teste"))
            .thenReturn(true);

        when(pedidoRepository.existsById(1L))
            .thenReturn(true);

        when(clienteRepository.findByNome("Cliente Teste"))
            .thenReturn(cliente);

        when(gerenteRepository.findByNome("Gerente Teste"))
            .thenReturn(gerente);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.of(pedido));

        when(solicitacaoMapper.toEntity(dto))
            .thenReturn(solicitacao);

        when(solicitacaoRepository.save(solicitacao))
            .thenReturn(solicitacao);

        when(solicitacaoMapper.toGetDTO(solicitacao))
            .thenReturn(response);

        SolicitacaoGetDTO resultado =
            solicitacaoService.saveSolicitacao(dto);

        assertNotNull(resultado);
        assertEquals(5, resultado.getDesconto());
        assertSame(cliente, solicitacao.getCliente());
        assertSame(gerente, solicitacao.getGerente());
        assertSame(pedido, solicitacao.getPedido());

        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void naoDeveCadastrarComClienteInexistente() {

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> solicitacaoService.saveSolicitacao(dto)
        );

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void naoDeveCadastrarComGerenteInexistente() {

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(gerenteRepository.existsByNome("Gerente Teste"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> solicitacaoService.saveSolicitacao(dto)
        );

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void naoDeveCadastrarComPedidoInexistente() {

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(gerenteRepository.existsByNome("Gerente Teste"))
            .thenReturn(true);

        when(pedidoRepository.existsById(1L))
            .thenReturn(false);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> solicitacaoService.saveSolicitacao(dto)
        );

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void deveListarSolicitacoes() {

        List<Solicitacao> solicitacoes = List.of(solicitacao);

        when(solicitacaoRepository.findAll())
            .thenReturn(solicitacoes);

        when(solicitacaoMapper.toGetDTOList(solicitacoes))
            .thenReturn(List.of(response));

        List<SolicitacaoGetDTO> resultado =
            solicitacaoService.getSolicitacaos();

        assertEquals(1, resultado.size());
        assertEquals(5, resultado.get(0).getDesconto());
    }

    @Test
    void naoDeveListarQuandoNaoExistiremSolicitacoes() {

        when(solicitacaoRepository.findAll())
            .thenReturn(List.of());

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> solicitacaoService.getSolicitacaos()
        );
    }

    @Test
    void deveBuscarSolicitacaoPorId() {

        when(solicitacaoRepository.existsById(1L))
            .thenReturn(true);

        when(solicitacaoRepository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

        when(solicitacaoMapper.toGetDTO(solicitacao))
            .thenReturn(response);

        SolicitacaoGetDTO resultado =
            solicitacaoService.getSolicitacaoById(1L);

        assertNotNull(resultado);
        assertEquals(5, resultado.getDesconto());
    }

    @Test
    void naoDeveBuscarSolicitacaoInexistente() {

        when(solicitacaoRepository.existsById(99L))
            .thenReturn(false);

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> solicitacaoService.getSolicitacaoById(99L)
        );
    }

    @Test
    void deveAtualizarSolicitacao() {

        when(solicitacaoRepository.existsById(1L))
            .thenReturn(true);

        when(solicitacaoRepository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(clienteRepository.findByNome("Cliente Teste"))
            .thenReturn(cliente);

        when(gerenteRepository.existsByNome("Gerente Teste"))
            .thenReturn(true);

        when(gerenteRepository.findByNome("Gerente Teste"))
            .thenReturn(gerente);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.of(pedido));

        when(solicitacaoRepository.save(solicitacao))
            .thenReturn(solicitacao);

        when(solicitacaoMapper.toGetDTO(solicitacao))
            .thenReturn(response);

        SolicitacaoGetDTO resultado =
            solicitacaoService.patchSolicitacao(1L, dto);

        assertNotNull(resultado);
        assertSame(cliente, solicitacao.getCliente());
        assertSame(gerente, solicitacao.getGerente());
        assertSame(pedido, solicitacao.getPedido());

        verify(solicitacaoMapper).updateEntity(solicitacao, dto);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void deveAtualizarSolicitacaoParcialmente() {

        SolicitacaoPostDTO dtoParcial =
            new SolicitacaoPostDTO();

        dtoParcial.setDesconto(10);

        when(solicitacaoRepository.existsById(1L))
            .thenReturn(true);

        when(solicitacaoRepository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

        when(solicitacaoRepository.save(solicitacao))
            .thenReturn(solicitacao);

        when(solicitacaoMapper.toGetDTO(solicitacao))
            .thenReturn(response);

        SolicitacaoGetDTO resultado =
            solicitacaoService.patchSolicitacao(1L, dtoParcial);

        assertNotNull(resultado);

        verify(solicitacaoMapper)
            .updateEntity(solicitacao, dtoParcial);

        verify(solicitacaoRepository).save(solicitacao);

        verifyNoInteractions(clienteRepository);
        verifyNoInteractions(gerenteRepository);
        verifyNoInteractions(pedidoRepository);
    }

    @Test
    void naoDeveAtualizarSolicitacaoInexistente() {

        when(solicitacaoRepository.existsById(99L))
            .thenReturn(false);

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> solicitacaoService.patchSolicitacao(99L, dto)
        );

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void naoDeveAtualizarComClienteInexistente() {

        when(solicitacaoRepository.existsById(1L))
            .thenReturn(true);

        when(solicitacaoRepository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> solicitacaoService.patchSolicitacao(1L, dto)
        );

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void naoDeveAtualizarComGerenteInexistente() {

        when(solicitacaoRepository.existsById(1L))
            .thenReturn(true);

        when(solicitacaoRepository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(clienteRepository.findByNome("Cliente Teste"))
            .thenReturn(cliente);

        when(gerenteRepository.existsByNome("Gerente Teste"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> solicitacaoService.patchSolicitacao(1L, dto)
        );

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void naoDeveAtualizarComPedidoInexistente() {

        when(solicitacaoRepository.existsById(1L))
            .thenReturn(true);

        when(solicitacaoRepository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

        when(clienteRepository.existsByNome("Cliente Teste"))
            .thenReturn(true);

        when(clienteRepository.findByNome("Cliente Teste"))
            .thenReturn(cliente);

        when(gerenteRepository.existsByNome("Gerente Teste"))
            .thenReturn(true);

        when(gerenteRepository.findByNome("Gerente Teste"))
            .thenReturn(gerente);

        when(pedidoRepository.findById(1L))
            .thenReturn(Optional.empty());

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> solicitacaoService.patchSolicitacao(1L, dto)
        );

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void deveExcluirSolicitacao() {

        when(solicitacaoRepository.existsById(1L))
            .thenReturn(true);

        when(solicitacaoRepository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

        assertDoesNotThrow(
            () -> solicitacaoService.deleteSolicitacaoById(1L)
        );

        verify(solicitacaoRepository).delete(solicitacao);
    }

    @Test
    void naoDeveExcluirSolicitacaoInexistente() {

        when(solicitacaoRepository.existsById(99L))
            .thenReturn(false);

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> solicitacaoService.deleteSolicitacaoById(99L)
        );

        verify(solicitacaoRepository, never()).delete(any());
    }
}
