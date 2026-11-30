
package li.nexus.nexus.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import li.nexus.nexus.dto.PagamentoGetDTO;
import li.nexus.nexus.dto.PagamentoPostDTO;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.FormaPagamento;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.PagamentoNaoEncontradoException;
import li.nexus.nexus.mapper.PagamentoMapper;
import li.nexus.nexus.repository.PagamentoRepository;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private PagamentoMapper pagamentoMapper;

    @InjectMocks
    private PagamentoService pagamentoService;

    private Pagamento pagamento;
    private PagamentoPostDTO dto;
    private PagamentoGetDTO response;

    @BeforeEach
    void configurar() {
        pagamento = new Pagamento(
            1L,
            EstadoPagamento.PAGO,
            FormaPagamento.PIX
        );

        dto = new PagamentoPostDTO(
            EstadoPagamento.PAGO,
            FormaPagamento.PIX
        );

        response = new PagamentoGetDTO(
            EstadoPagamento.PAGO,
            FormaPagamento.PIX
        );
    }

    @Test
    void deveCadastrarPagamento() {
        when(pagamentoMapper.toEntity(dto)).thenReturn(pagamento);
        when(pagamentoRepository.save(pagamento)).thenReturn(pagamento);
        when(pagamentoMapper.toGetDTO(pagamento)).thenReturn(response);

        PagamentoGetDTO resultado = pagamentoService.savePagamento(dto);

        assertNotNull(resultado);
        assertEquals(EstadoPagamento.PAGO, resultado.getEstadoPagamento());
        assertEquals(FormaPagamento.PIX, resultado.getFormaPagamento());

        verify(pagamentoRepository).save(pagamento);
    }

    @Test
    void deveListarPagamentos() {
        List<Pagamento> pagamentos = List.of(pagamento);
        List<PagamentoGetDTO> respostas = List.of(response);

        when(pagamentoRepository.findAll()).thenReturn(pagamentos);
        when(pagamentoMapper.toGetDTOList(pagamentos)).thenReturn(respostas);

        List<PagamentoGetDTO> resultado = pagamentoService.getPagamentos();

        assertEquals(1, resultado.size());
        assertEquals(EstadoPagamento.PAGO, resultado.get(0).getEstadoPagamento());

        verify(pagamentoRepository, times(2)).findAll();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremPagamentos() {
        when(pagamentoRepository.findAll()).thenReturn(List.of());

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> pagamentoService.getPagamentos()
        );

        verify(pagamentoMapper, never()).toGetDTOList(any());
    }

    @Test
    void deveBuscarPagamentoPorId() {
        when(pagamentoRepository.existsById(1L)).thenReturn(true);
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamento));
        when(pagamentoMapper.toGetDTO(pagamento)).thenReturn(response);

        PagamentoGetDTO resultado = pagamentoService.getPagamentoById(1L);

        assertNotNull(resultado);
        assertEquals(FormaPagamento.PIX, resultado.getFormaPagamento());

        verify(pagamentoRepository).findById(1L);
    }

    @Test
    void naoDeveBuscarPagamentoInexistente() {
        when(pagamentoRepository.existsById(99L)).thenReturn(false);

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> pagamentoService.getPagamentoById(99L)
        );

        verify(pagamentoRepository, never()).findById(99L);
    }

    @Test
    void deveAtualizarPagamento() {
        PagamentoPostDTO novoDto = new PagamentoPostDTO(
            EstadoPagamento.PENDENTE,
            FormaPagamento.DINHEIRO
        );

        when(pagamentoRepository.existsById(1L)).thenReturn(true);
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamento));
        when(pagamentoRepository.save(pagamento)).thenReturn(pagamento);
        when(pagamentoMapper.toGetDTO(pagamento)).thenReturn(response);

        PagamentoGetDTO resultado =
            pagamentoService.patchPagamento(1L, novoDto);

        assertNotNull(resultado);

        verify(pagamentoMapper).updateEntity(pagamento, novoDto);
        verify(pagamentoRepository).save(pagamento);
    }

    @Test
    void naoDeveAtualizarPagamentoInexistente() {
        when(pagamentoRepository.existsById(99L)).thenReturn(false);

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> pagamentoService.patchPagamento(99L, dto)
        );

        verify(pagamentoRepository, never()).save(any());
    }

    @Test
    void deveExcluirPagamento() {
        when(pagamentoRepository.existsById(1L)).thenReturn(true);
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamento));

        assertDoesNotThrow(
            () -> pagamentoService.deletePagamentoById(1L)
        );

        verify(pagamentoRepository).delete(pagamento);
    }

    @Test
    void naoDeveExcluirPagamentoInexistente() {
        when(pagamentoRepository.existsById(99L)).thenReturn(false);

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> pagamentoService.deletePagamentoById(99L)
        );

        verify(pagamentoRepository, never()).delete(any());
    }
}
