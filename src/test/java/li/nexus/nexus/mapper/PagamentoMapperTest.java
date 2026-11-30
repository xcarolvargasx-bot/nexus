
package li.nexus.nexus.mapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import li.nexus.nexus.dto.PagamentoGetDTO;
import li.nexus.nexus.dto.PagamentoPostDTO;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.FormaPagamento;

class PagamentoMapperTest {

    private PagamentoMapper pagamentoMapper;

    private Pagamento pagamento;

    private PagamentoPostDTO dto;

    @BeforeEach
    void configurar() {

        pagamentoMapper =
            Mappers.getMapper(PagamentoMapper.class);

        pagamento = new Pagamento();

        pagamento.setId(1L);
        pagamento.setEstadoPagamento(EstadoPagamento.PENDENTE);
        pagamento.setFormaPagamento(FormaPagamento.PIX);

        dto = new PagamentoPostDTO(
            EstadoPagamento.PENDENTE,
            FormaPagamento.PIX
        );
    }

    @Test
    void deveConverterDtoParaEntidade() {

        Pagamento resultado =
            pagamentoMapper.toEntity(dto);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(
                dto.getEstadoPagamento(),
                resultado.getEstadoPagamento()
            ),
            () -> assertEquals(
                dto.getFormaPagamento(),
                resultado.getFormaPagamento()
            )
        );
    }

    @Test
    void naoDeveGerarIdAoConverterDtoParaEntidade() {

        Pagamento resultado =
            pagamentoMapper.toEntity(dto);

        assertNotNull(resultado);
        assertNull(resultado.getId());
    }

    @Test
    void deveConverterPagamentoPago() {

        dto.setEstadoPagamento(EstadoPagamento.PAGO);

        Pagamento resultado =
            pagamentoMapper.toEntity(dto);

        assertEquals(
            EstadoPagamento.PAGO,
            resultado.getEstadoPagamento()
        );
    }

    @Test
    void deveConverterPagamentoPendente() {

        dto.setEstadoPagamento(EstadoPagamento.PENDENTE);

        Pagamento resultado =
            pagamentoMapper.toEntity(dto);

        assertEquals(
            EstadoPagamento.PENDENTE,
            resultado.getEstadoPagamento()
        );
    }

    @Test
    void deveConverterPagamentoCancelado() {

        dto.setEstadoPagamento(EstadoPagamento.CANCELADO);

        Pagamento resultado =
            pagamentoMapper.toEntity(dto);

        assertEquals(
            EstadoPagamento.CANCELADO,
            resultado.getEstadoPagamento()
        );
    }

    @Test
    void deveConverterFormaPagamentoPix() {

        dto.setFormaPagamento(FormaPagamento.PIX);

        Pagamento resultado =
            pagamentoMapper.toEntity(dto);

        assertEquals(
            FormaPagamento.PIX,
            resultado.getFormaPagamento()
        );
    }

    @Test
    void deveConverterFormaPagamentoDinheiro() {

        dto.setFormaPagamento(FormaPagamento.DINHEIRO);

        Pagamento resultado =
            pagamentoMapper.toEntity(dto);

        assertEquals(
            FormaPagamento.DINHEIRO,
            resultado.getFormaPagamento()
        );
    }

    @Test
    void deveConverterFormaPagamentoLimite() {

        dto.setFormaPagamento(FormaPagamento.LIMITE);

        Pagamento resultado =
            pagamentoMapper.toEntity(dto);

        assertEquals(
            FormaPagamento.LIMITE,
            resultado.getFormaPagamento()
        );
    }

    @Test
    void deveRetornarNuloAoConverterDtoNulo() {

        Pagamento resultado =
            pagamentoMapper.toEntity(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterEntidadeParaDto() {

        PagamentoGetDTO resultado =
            pagamentoMapper.toGetDTO(pagamento);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(
                pagamento.getEstadoPagamento(),
                resultado.getEstadoPagamento()
            ),
            () -> assertEquals(
                pagamento.getFormaPagamento(),
                resultado.getFormaPagamento()
            )
        );
    }

    @Test
    void deveConverterTodasAsCombinacoesDePagamento() {

        for (EstadoPagamento estado : EstadoPagamento.values()) {

            for (FormaPagamento forma : FormaPagamento.values()) {

                PagamentoPostDTO novoDto =
                    new PagamentoPostDTO(estado, forma);

                Pagamento entidade =
                    pagamentoMapper.toEntity(novoDto);

                PagamentoGetDTO resultado =
                    pagamentoMapper.toGetDTO(entidade);

                assertAll(
                    () -> assertEquals(
                        estado,
                        entidade.getEstadoPagamento()
                    ),
                    () -> assertEquals(
                        forma,
                        entidade.getFormaPagamento()
                    ),
                    () -> assertEquals(
                        estado,
                        resultado.getEstadoPagamento()
                    ),
                    () -> assertEquals(
                        forma,
                        resultado.getFormaPagamento()
                    )
                );
            }
        }
    }

    @Test
    void deveRetornarNuloAoConverterEntidadeNula() {

        PagamentoGetDTO resultado =
            pagamentoMapper.toGetDTO(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterListaDePagamentos() {

        Pagamento segundoPagamento = new Pagamento();

        segundoPagamento.setId(2L);
        segundoPagamento.setEstadoPagamento(EstadoPagamento.PAGO);
        segundoPagamento.setFormaPagamento(FormaPagamento.DINHEIRO);

        Pagamento terceiroPagamento = new Pagamento();

        terceiroPagamento.setId(3L);
        terceiroPagamento.setEstadoPagamento(EstadoPagamento.CANCELADO);
        terceiroPagamento.setFormaPagamento(FormaPagamento.LIMITE);

        List<PagamentoGetDTO> resultado =
            pagamentoMapper.toGetDTOList(
                List.of(
                    pagamento,
                    segundoPagamento,
                    terceiroPagamento
                )
            );

        assertNotNull(resultado);
        assertEquals(3, resultado.size());

        assertAll(
            () -> assertEquals(
                EstadoPagamento.PENDENTE,
                resultado.get(0).getEstadoPagamento()
            ),
            () -> assertEquals(
                FormaPagamento.PIX,
                resultado.get(0).getFormaPagamento()
            ),
            () -> assertEquals(
                EstadoPagamento.PAGO,
                resultado.get(1).getEstadoPagamento()
            ),
            () -> assertEquals(
                FormaPagamento.DINHEIRO,
                resultado.get(1).getFormaPagamento()
            ),
            () -> assertEquals(
                EstadoPagamento.CANCELADO,
                resultado.get(2).getEstadoPagamento()
            ),
            () -> assertEquals(
                FormaPagamento.LIMITE,
                resultado.get(2).getFormaPagamento()
            )
        );
    }

    @Test
    void deveConverterListaVazia() {

        List<PagamentoGetDTO> resultado =
            pagamentoMapper.toGetDTOList(List.of());

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarNuloAoConverterListaNula() {

        List<PagamentoGetDTO> resultado =
            pagamentoMapper.toGetDTOList(null);

        assertNull(resultado);
    }

    @Test
    void deveAtualizarTodosOsCamposDoPagamento() {

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO(
                EstadoPagamento.PAGO,
                FormaPagamento.DINHEIRO
            );

        pagamentoMapper.updateEntity(
            pagamento,
            atualizacao
        );

        assertAll(
            () -> assertEquals(
                EstadoPagamento.PAGO,
                pagamento.getEstadoPagamento()
            ),
            () -> assertEquals(
                FormaPagamento.DINHEIRO,
                pagamento.getFormaPagamento()
            )
        );
    }

    @Test
    void devePreservarIdAoAtualizarPagamento() {

        dto.setEstadoPagamento(EstadoPagamento.PAGO);

        pagamentoMapper.updateEntity(pagamento, dto);

        assertEquals(1L, pagamento.getId());

        assertEquals(
            EstadoPagamento.PAGO,
            pagamento.getEstadoPagamento()
        );
    }

    @Test
    void deveAtualizarSomenteEstadoPagamento() {

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(
            EstadoPagamento.PAGO
        );

        pagamentoMapper.updateEntity(
            pagamento,
            atualizacao
        );

        assertAll(
            () -> assertEquals(
                EstadoPagamento.PAGO,
                pagamento.getEstadoPagamento()
            ),
            () -> assertEquals(
                FormaPagamento.PIX,
                pagamento.getFormaPagamento()
            ),
            () -> assertEquals(1L, pagamento.getId())
        );
    }

    @Test
    void deveAtualizarSomenteFormaPagamento() {

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setFormaPagamento(
            FormaPagamento.LIMITE
        );

        pagamentoMapper.updateEntity(
            pagamento,
            atualizacao
        );

        assertAll(
            () -> assertEquals(
                FormaPagamento.LIMITE,
                pagamento.getFormaPagamento()
            ),
            () -> assertEquals(
                EstadoPagamento.PENDENTE,
                pagamento.getEstadoPagamento()
            ),
            () -> assertEquals(1L, pagamento.getId())
        );
    }

    @Test
    void deveMapearEstadoCanceladoNaAtualizacao() {

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(
            EstadoPagamento.CANCELADO
        );

        pagamentoMapper.updateEntity(
            pagamento,
            atualizacao
        );

        assertEquals(
            EstadoPagamento.CANCELADO,
            pagamento.getEstadoPagamento()
        );

        assertEquals(
            FormaPagamento.PIX,
            pagamento.getFormaPagamento()
        );
    }

    @Test
    void deveIgnorarCamposNulosNaAtualizacao() {

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        pagamentoMapper.updateEntity(
            pagamento,
            atualizacao
        );

        assertAll(
            () -> assertEquals(1L, pagamento.getId()),
            () -> assertEquals(
                EstadoPagamento.PENDENTE,
                pagamento.getEstadoPagamento()
            ),
            () -> assertEquals(
                FormaPagamento.PIX,
                pagamento.getFormaPagamento()
            )
        );
    }

    @Test
    void devePreservarEntidadeQuandoDtoForNulo() {

        pagamentoMapper.updateEntity(pagamento, null);

        assertAll(
            () -> assertEquals(1L, pagamento.getId()),
            () -> assertEquals(
                EstadoPagamento.PENDENTE,
                pagamento.getEstadoPagamento()
            ),
            () -> assertEquals(
                FormaPagamento.PIX,
                pagamento.getFormaPagamento()
            )
        );
    }

    @Test
    void deveConverterEntidadeComCamposNulos() {

        Pagamento pagamentoVazio = new Pagamento();

        PagamentoGetDTO resultado =
            pagamentoMapper.toGetDTO(pagamentoVazio);

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getEstadoPagamento()),
            () -> assertNull(resultado.getFormaPagamento())
        );
    }

    @Test
    void deveConverterDtoComCamposNulos() {

        PagamentoPostDTO dtoVazio =
            new PagamentoPostDTO();

        Pagamento resultado =
            pagamentoMapper.toEntity(dtoVazio);

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getId()),
            () -> assertNull(resultado.getEstadoPagamento()),
            () -> assertNull(resultado.getFormaPagamento())
        );
    }
}