
package li.nexus.nexus.mapper;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import li.nexus.nexus.dto.PedidoGetDTO;
import li.nexus.nexus.dto.PedidoPostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.entity.Pedido;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.EstadoPedido;
import li.nexus.nexus.enums.FormaPagamento;

class PedidoMapperTest {

    private PedidoMapper pedidoMapper;

    private Pedido pedido;

    private Cliente cliente;

    private Pagamento pagamento;

    private PedidoPostDTO dto;

    private LocalDate dataEmissao;

    private LocalDate dataVencimento;

    @BeforeEach
    void configurar() {

        pedidoMapper = Mappers.getMapper(PedidoMapper.class);

        dataEmissao = LocalDate.now();
        dataVencimento = dataEmissao.plusDays(30);

        cliente = new Cliente();
        cliente.setId(10L);
        cliente.setNome("Cliente Teste");

        pagamento = new Pagamento();
        pagamento.setId(20L);
        pagamento.setEstadoPagamento(EstadoPagamento.PENDENTE);
        pagamento.setFormaPagamento(FormaPagamento.PIX);

        pedido = new Pedido();

        pedido.setId(1L);
        pedido.setDataEmissao(dataEmissao);
        pedido.setDataVencimento(dataVencimento);
        pedido.setEstadoPedido(EstadoPedido.PENDENTE);
        pedido.setCliente(cliente);
        pedido.setPagamento(pagamento);

        dto = new PedidoPostDTO(
            dataVencimento,
            EstadoPedido.PENDENTE,
            "Cliente Teste",
            20L
        );
    }

    @Test
    void deveConverterDtoParaEntidade() {

        Pedido resultado = pedidoMapper.toEntity(dto);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(
                dataVencimento,
                resultado.getDataVencimento()
            ),
            () -> assertEquals(
                EstadoPedido.PENDENTE,
                resultado.getEstadoPedido()
            )
        );
    }

    @Test
    void naoDeveGerarIdAoConverterDtoParaEntidade() {

        Pedido resultado = pedidoMapper.toEntity(dto);

        assertNull(resultado.getId());
    }

    @Test
    void naoDeveDefinirDataEmissaoNaConversao() {

        Pedido resultado = pedidoMapper.toEntity(dto);

        assertNull(resultado.getDataEmissao());
    }

    @Test
    void deveIgnorarClienteAoConverterDtoParaEntidade() {

        Pedido resultado = pedidoMapper.toEntity(dto);

        assertNull(resultado.getCliente());
    }

    @Test
    void deveIgnorarPagamentoAoConverterDtoParaEntidade() {

        Pedido resultado = pedidoMapper.toEntity(dto);

        assertNull(resultado.getPagamento());
    }

    @Test
    void deveConverterPedidoAprovado() {

        dto.setEstadoPedido(EstadoPedido.APROVADO);

        Pedido resultado = pedidoMapper.toEntity(dto);

        assertEquals(
            EstadoPedido.APROVADO,
            resultado.getEstadoPedido()
        );
    }

    @Test
    void deveConverterPedidoPendente() {

        dto.setEstadoPedido(EstadoPedido.PENDENTE);

        Pedido resultado = pedidoMapper.toEntity(dto);

        assertEquals(
            EstadoPedido.PENDENTE,
            resultado.getEstadoPedido()
        );
    }

    @Test
    void deveConverterPedidoCancelado() {

        dto.setEstadoPedido(EstadoPedido.CANCELADO);

        Pedido resultado = pedidoMapper.toEntity(dto);

        assertEquals(
            EstadoPedido.CANCELADO,
            resultado.getEstadoPedido()
        );
    }

    @Test
    void deveRetornarNuloAoConverterDtoNulo() {

        Pedido resultado = pedidoMapper.toEntity(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterEntidadeParaDto() {

        PedidoGetDTO resultado =
            pedidoMapper.toGetDTO(pedido);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(
                dataVencimento,
                resultado.getDataVencimento()
            ),
            () -> assertEquals(
                EstadoPedido.PENDENTE,
                resultado.getEstadoPedido()
            ),
            () -> assertEquals(
                "Cliente Teste",
                resultado.getClienteNome()
            )
        );
    }

    @Test
    void deveMapearNomeDoCliente() {

        cliente.setNome("Novo Cliente");

        PedidoGetDTO resultado =
            pedidoMapper.toGetDTO(pedido);

        assertEquals(
            "Novo Cliente",
            resultado.getClienteNome()
        );
    }

    @Test
    void deveConverterEntidadeComClienteNulo() {

        pedido.setCliente(null);

        PedidoGetDTO resultado =
            pedidoMapper.toGetDTO(pedido);

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getClienteNome()),
            () -> assertEquals(
                dataVencimento,
                resultado.getDataVencimento()
            ),
            () -> assertEquals(
                EstadoPedido.PENDENTE,
                resultado.getEstadoPedido()
            )
        );
    }

    @Test
    void deveConverterEntidadeComPagamentoNulo() {

        pedido.setPagamento(null);

        PedidoGetDTO resultado =
            pedidoMapper.toGetDTO(pedido);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(
                "Cliente Teste",
                resultado.getClienteNome()
            ),
            () -> assertEquals(
                dataVencimento,
                resultado.getDataVencimento()
            ),
            () -> assertEquals(
                EstadoPedido.PENDENTE,
                resultado.getEstadoPedido()
            )
        );
    }

    @Test
    void deveRetornarNuloAoConverterEntidadeNula() {

        PedidoGetDTO resultado =
            pedidoMapper.toGetDTO(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterListaDePedidos() {

        Cliente segundoCliente = new Cliente();
        segundoCliente.setId(11L);
        segundoCliente.setNome("Segundo Cliente");

        Pedido segundoPedido = new Pedido();

        segundoPedido.setId(2L);
        segundoPedido.setDataEmissao(dataEmissao);
        segundoPedido.setDataVencimento(
            dataVencimento.plusDays(10)
        );
        segundoPedido.setEstadoPedido(
            EstadoPedido.APROVADO
        );
        segundoPedido.setCliente(segundoCliente);

        List<PedidoGetDTO> resultado =
            pedidoMapper.toGetDTOList(
                List.of(pedido, segundoPedido)
            );

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        assertAll(
            () -> assertEquals(
                "Cliente Teste",
                resultado.get(0).getClienteNome()
            ),
            () -> assertEquals(
                EstadoPedido.PENDENTE,
                resultado.get(0).getEstadoPedido()
            ),
            () -> assertEquals(
                dataVencimento,
                resultado.get(0).getDataVencimento()
            ),
            () -> assertEquals(
                "Segundo Cliente",
                resultado.get(1).getClienteNome()
            ),
            () -> assertEquals(
                EstadoPedido.APROVADO,
                resultado.get(1).getEstadoPedido()
            ),
            () -> assertEquals(
                dataVencimento.plusDays(10),
                resultado.get(1).getDataVencimento()
            )
        );
    }

    @Test
    void deveConverterListaVazia() {

        List<PedidoGetDTO> resultado =
            pedidoMapper.toGetDTOList(List.of());

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarNuloAoConverterListaNula() {

        List<PedidoGetDTO> resultado =
            pedidoMapper.toGetDTOList(null);

        assertNull(resultado);
    }

    @Test
    void deveAtualizarTodosOsCamposMapeados() {

        LocalDate novaData =
            dataVencimento.plusDays(15);

        PedidoPostDTO atualizacao =
            new PedidoPostDTO(
                novaData,
                EstadoPedido.APROVADO,
                "Outro Cliente",
                99L
            );

        pedidoMapper.updateEntity(pedido, atualizacao);

        assertAll(
            () -> assertEquals(
                novaData,
                pedido.getDataVencimento()
            ),
            () -> assertEquals(
                EstadoPedido.APROVADO,
                pedido.getEstadoPedido()
            )
        );
    }

    @Test
    void devePreservarIdAoAtualizarPedido() {

        dto.setEstadoPedido(EstadoPedido.APROVADO);

        pedidoMapper.updateEntity(pedido, dto);

        assertEquals(1L, pedido.getId());

        assertEquals(
            EstadoPedido.APROVADO,
            pedido.getEstadoPedido()
        );
    }

    @Test
    void devePreservarDataEmissaoAoAtualizarPedido() {

        dto.setDataVencimento(
            dataVencimento.plusDays(15)
        );

        pedidoMapper.updateEntity(pedido, dto);

        assertEquals(
            dataEmissao,
            pedido.getDataEmissao()
        );
    }

    @Test
    void deveAtualizarSomenteDataVencimento() {

        LocalDate novaData =
            dataVencimento.plusDays(60);

        PedidoPostDTO atualizacao =
            new PedidoPostDTO();

        atualizacao.setDataVencimento(novaData);

        pedidoMapper.updateEntity(pedido, atualizacao);

        assertAll(
            () -> assertEquals(
                novaData,
                pedido.getDataVencimento()
            ),
            () -> assertEquals(
                EstadoPedido.PENDENTE,
                pedido.getEstadoPedido()
            ),
            () -> assertEquals(
                dataEmissao,
                pedido.getDataEmissao()
            ),
            () -> assertSame(cliente, pedido.getCliente()),
            () -> assertSame(pagamento, pedido.getPagamento())
        );
    }

    @Test
    void deveAtualizarSomenteEstadoPedido() {

        PedidoPostDTO atualizacao =
            new PedidoPostDTO();

        atualizacao.setEstadoPedido(
            EstadoPedido.APROVADO
        );

        pedidoMapper.updateEntity(pedido, atualizacao);

        assertAll(
            () -> assertEquals(
                EstadoPedido.APROVADO,
                pedido.getEstadoPedido()
            ),
            () -> assertEquals(
                dataVencimento,
                pedido.getDataVencimento()
            ),
            () -> assertEquals(
                dataEmissao,
                pedido.getDataEmissao()
            )
        );
    }

    @Test
    void deveMapearEstadoCanceladoNaAtualizacao() {

        PedidoPostDTO atualizacao =
            new PedidoPostDTO();

        atualizacao.setEstadoPedido(
            EstadoPedido.CANCELADO
        );

        pedidoMapper.updateEntity(pedido, atualizacao);

        assertEquals(
            EstadoPedido.CANCELADO,
            pedido.getEstadoPedido()
        );
    }

    @Test
    void devePreservarClienteAoAtualizarPedido() {

        PedidoPostDTO atualizacao =
            new PedidoPostDTO();

        atualizacao.setClienteNome("Outro Cliente");

        pedidoMapper.updateEntity(pedido, atualizacao);

        assertSame(cliente, pedido.getCliente());

        assertEquals(
            "Cliente Teste",
            pedido.getCliente().getNome()
        );
    }

    @Test
    void devePreservarPagamentoAoAtualizarPedido() {

        PedidoPostDTO atualizacao =
            new PedidoPostDTO();

        atualizacao.setPagamentoId(99L);

        pedidoMapper.updateEntity(pedido, atualizacao);

        assertSame(pagamento, pedido.getPagamento());

        assertEquals(
            20L,
            pedido.getPagamento().getId()
        );
    }

    @Test
    void deveIgnorarCamposNulosNaAtualizacao() {

        PedidoPostDTO atualizacao =
            new PedidoPostDTO();

        pedidoMapper.updateEntity(pedido, atualizacao);

        assertAll(
            () -> assertEquals(1L, pedido.getId()),
            () -> assertEquals(
                dataEmissao,
                pedido.getDataEmissao()
            ),
            () -> assertEquals(
                dataVencimento,
                pedido.getDataVencimento()
            ),
            () -> assertEquals(
                EstadoPedido.PENDENTE,
                pedido.getEstadoPedido()
            ),
            () -> assertSame(cliente, pedido.getCliente()),
            () -> assertSame(pagamento, pedido.getPagamento())
        );
    }

    @Test
    void devePreservarEntidadeQuandoDtoForNulo() {

        pedidoMapper.updateEntity(pedido, null);

        assertAll(
            () -> assertEquals(1L, pedido.getId()),
            () -> assertEquals(
                dataEmissao,
                pedido.getDataEmissao()
            ),
            () -> assertEquals(
                dataVencimento,
                pedido.getDataVencimento()
            ),
            () -> assertEquals(
                EstadoPedido.PENDENTE,
                pedido.getEstadoPedido()
            ),
            () -> assertSame(cliente, pedido.getCliente()),
            () -> assertSame(pagamento, pedido.getPagamento())
        );
    }

    @Test
    void deveConverterEntidadeComCamposNulos() {

        Pedido pedidoVazio = new Pedido();

        PedidoGetDTO resultado =
            pedidoMapper.toGetDTO(pedidoVazio);

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getDataVencimento()),
            () -> assertNull(resultado.getEstadoPedido()),
            () -> assertNull(resultado.getClienteNome())
        );
    }

    @Test
    void deveConverterDtoComCamposNulos() {

        PedidoPostDTO dtoVazio =
            new PedidoPostDTO();

        Pedido resultado =
            pedidoMapper.toEntity(dtoVazio);

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getId()),
            () -> assertNull(resultado.getDataEmissao()),
            () -> assertNull(resultado.getDataVencimento()),
            () -> assertNull(resultado.getEstadoPedido()),
            () -> assertNull(resultado.getCliente()),
            () -> assertNull(resultado.getPagamento())
        );
    }
}