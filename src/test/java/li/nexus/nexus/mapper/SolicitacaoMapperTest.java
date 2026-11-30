
package li.nexus.nexus.mapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import li.nexus.nexus.dto.SolicitacaoGetDTO;
import li.nexus.nexus.dto.SolicitacaoPostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.entity.Pedido;
import li.nexus.nexus.entity.Solicitacao;
import li.nexus.nexus.enums.EstadoSolicitacao;

class SolicitacaoMapperTest {

    private SolicitacaoMapper solicitacaoMapper;

    private Solicitacao solicitacao;

    private Cliente cliente;

    private Gerente gerente;

    private Pedido pedido;

    private SolicitacaoPostDTO dto;

    private LocalDateTime dataSolicitacao;

    private LocalDateTime dataDecisao;

    @BeforeEach
    void configurar() {

        solicitacaoMapper =
            Mappers.getMapper(SolicitacaoMapper.class);

        dataSolicitacao = LocalDateTime.now();
        dataDecisao = dataSolicitacao.plusHours(2);

        cliente = new Cliente();
        cliente.setId(10L);
        cliente.setNome("Cliente Teste");

        gerente = new Gerente();
        gerente.setId(20L);
        gerente.setNome("Gerente Teste");

        pedido = new Pedido();
        pedido.setId(30L);

        solicitacao = new Solicitacao();

        solicitacao.setId(1L);
        solicitacao.setCliente(cliente);
        solicitacao.setGerente(gerente);
        solicitacao.setPedido(pedido);
        solicitacao.setDesconto(5);
        solicitacao.setJustificativa("Desconto comercial");
        solicitacao.setEstadoSolicitacao(
            EstadoSolicitacao.PENDENTE
        );
        solicitacao.setDataSolicitacao(dataSolicitacao);
        solicitacao.setDataDecisao(null);

        dto = new SolicitacaoPostDTO(
            "Cliente Teste",
            "Gerente Teste",
            5,
            "Desconto comercial",
            EstadoSolicitacao.PENDENTE,
            null,
            30L
        );
    }

    @Test
    void deveConverterDtoParaEntidade() {

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(
                5,
                resultado.getDesconto()
            ),
            () -> assertEquals(
                "Desconto comercial",
                resultado.getJustificativa()
            ),
            () -> assertEquals(
                EstadoSolicitacao.PENDENTE,
                resultado.getEstadoSolicitacao()
            )
        );
    }

    @Test
    void naoDeveGerarIdAoConverterDtoParaEntidade() {

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertNull(resultado.getId());
    }

    @Test
    void deveIgnorarClienteNaConversao() {

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertNull(resultado.getCliente());
    }

    @Test
    void deveIgnorarGerenteNaConversao() {

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertNull(resultado.getGerente());
    }

    @Test
    void deveIgnorarPedidoNaConversao() {

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertNull(resultado.getPedido());
    }

    @Test
    void deveIgnorarDataDecisaoNaCriacao() {

        dto.setDataDecisao(dataDecisao);

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertNull(resultado.getDataDecisao());
    }

    @Test
    void deveManterInicializacaoDaDataSolicitacao() {

        LocalDateTime antes = LocalDateTime.now();

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        LocalDateTime depois = LocalDateTime.now();

        assertNotNull(resultado.getDataSolicitacao());

        assertFalse(
            resultado.getDataSolicitacao().isBefore(antes)
        );

        assertFalse(
            resultado.getDataSolicitacao().isAfter(depois)
        );
    }

    @Test
    void deveMapearDescontoDeCincoPorCento() {

        dto.setDesconto(5);

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertEquals(5, resultado.getDesconto());
    }

    @Test
    void deveMapearDescontoDeDezPorCento() {

        dto.setDesconto(10);

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertEquals(10, resultado.getDesconto());
    }

    @Test
    void deveConverterSolicitacaoAprovada() {

        dto.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertEquals(
            EstadoSolicitacao.APROVADA,
            resultado.getEstadoSolicitacao()
        );
    }

    @Test
    void deveConverterSolicitacaoPendente() {

        dto.setEstadoSolicitacao(
            EstadoSolicitacao.PENDENTE
        );

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertEquals(
            EstadoSolicitacao.PENDENTE,
            resultado.getEstadoSolicitacao()
        );
    }

    @Test
    void deveConverterSolicitacaoCancelada() {

        dto.setEstadoSolicitacao(
            EstadoSolicitacao.CANCELADA
        );

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dto);

        assertEquals(
            EstadoSolicitacao.CANCELADA,
            resultado.getEstadoSolicitacao()
        );
    }

    @Test
    void deveRetornarNuloAoConverterDtoNulo() {

        assertNull(
            solicitacaoMapper.toEntity(null)
        );
    }

    @Test
    void deveConverterEntidadeParaDto() {

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(solicitacao);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(
                "Cliente Teste",
                resultado.getClienteNome()
            ),
            () -> assertEquals(
                "Gerente Teste",
                resultado.getGerenteNome()
            ),
            () -> assertEquals(
                30L,
                resultado.getPedidoId()
            ),
            () -> assertEquals(
                5,
                resultado.getDesconto()
            ),
            () -> assertEquals(
                "Desconto comercial",
                resultado.getJustificativa()
            ),
            () -> assertEquals(
                EstadoSolicitacao.PENDENTE,
                resultado.getEstadoSolicitacao()
            ),
            () -> assertNull(
                resultado.getDataDecisao()
            )
        );
    }

    @Test
    void deveMapearNomeDoCliente() {

        cliente.setNome("Novo Cliente");

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(solicitacao);

        assertEquals(
            "Novo Cliente",
            resultado.getClienteNome()
        );
    }

    @Test
    void deveMapearNomeDoGerente() {

        gerente.setNome("Novo Gerente");

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(solicitacao);

        assertEquals(
            "Novo Gerente",
            resultado.getGerenteNome()
        );
    }

    @Test
    void deveMapearIdDoPedido() {

        pedido.setId(99L);

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(solicitacao);

        assertEquals(99L, resultado.getPedidoId());
    }

    @Test
    void deveMapearDataDecisaoParaDto() {

        solicitacao.setDataDecisao(dataDecisao);

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(solicitacao);

        assertEquals(
            dataDecisao,
            resultado.getDataDecisao()
        );
    }

    @Test
    void deveConverterEntidadeComClienteNulo() {

        solicitacao.setCliente(null);

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(solicitacao);

        assertNotNull(resultado);
        assertNull(resultado.getClienteNome());

        assertEquals(
            "Gerente Teste",
            resultado.getGerenteNome()
        );
    }

    @Test
    void deveConverterEntidadeComGerenteNulo() {

        solicitacao.setGerente(null);

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(solicitacao);

        assertNotNull(resultado);
        assertNull(resultado.getGerenteNome());

        assertEquals(
            "Cliente Teste",
            resultado.getClienteNome()
        );
    }

    @Test
    void deveConverterEntidadeComPedidoNulo() {

        solicitacao.setPedido(null);

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(solicitacao);

        assertNotNull(resultado);
        assertNull(resultado.getPedidoId());
        assertEquals(5, resultado.getDesconto());
    }

    @Test
    void deveRetornarNuloAoConverterEntidadeNula() {

        assertNull(
            solicitacaoMapper.toGetDTO(null)
        );
    }

    @Test
    void deveConverterListaDeSolicitacoes() {

        Solicitacao segundaSolicitacao =
            new Solicitacao();

        segundaSolicitacao.setId(2L);
        segundaSolicitacao.setCliente(cliente);
        segundaSolicitacao.setGerente(gerente);
        segundaSolicitacao.setPedido(pedido);
        segundaSolicitacao.setDesconto(10);
        segundaSolicitacao.setJustificativa(
            "Desconto especial"
        );
        segundaSolicitacao.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );
        segundaSolicitacao.setDataDecisao(dataDecisao);

        List<SolicitacaoGetDTO> resultado =
            solicitacaoMapper.toGetDTOList(
                List.of(
                    solicitacao,
                    segundaSolicitacao
                )
            );

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        assertAll(
            () -> assertEquals(
                5,
                resultado.get(0).getDesconto()
            ),
            () -> assertEquals(
                EstadoSolicitacao.PENDENTE,
                resultado.get(0).getEstadoSolicitacao()
            ),
            () -> assertEquals(
                10,
                resultado.get(1).getDesconto()
            ),
            () -> assertEquals(
                EstadoSolicitacao.APROVADA,
                resultado.get(1).getEstadoSolicitacao()
            ),
            () -> assertEquals(
                dataDecisao,
                resultado.get(1).getDataDecisao()
            )
        );
    }

    @Test
    void deveConverterListaVazia() {

        List<SolicitacaoGetDTO> resultado =
            solicitacaoMapper.toGetDTOList(List.of());

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarNuloAoConverterListaNula() {

        assertNull(
            solicitacaoMapper.toGetDTOList(null)
        );
    }

    @Test
    void deveAtualizarTodosOsCamposMapeados() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO(
                "Outro Cliente",
                "Outro Gerente",
                10,
                "Desconto aprovado",
                EstadoSolicitacao.APROVADA,
                dataDecisao,
                99L
            );

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertAll(
            () -> assertEquals(
                10,
                solicitacao.getDesconto()
            ),
            () -> assertEquals(
                "Desconto aprovado",
                solicitacao.getJustificativa()
            ),
            () -> assertEquals(
                EstadoSolicitacao.APROVADA,
                solicitacao.getEstadoSolicitacao()
            ),
            () -> assertEquals(
                dataDecisao,
                solicitacao.getDataDecisao()
            )
        );
    }

    @Test
    void devePreservarIdNaAtualizacao() {

        dto.setDesconto(10);

        solicitacaoMapper.updateEntity(
            solicitacao,
            dto
        );

        assertEquals(1L, solicitacao.getId());
        assertEquals(10, solicitacao.getDesconto());
    }

    @Test
    void devePreservarDataSolicitacaoNaAtualizacao() {

        dto.setJustificativa("Nova justificativa");

        solicitacaoMapper.updateEntity(
            solicitacao,
            dto
        );

        assertEquals(
            dataSolicitacao,
            solicitacao.getDataSolicitacao()
        );
    }

    @Test
    void deveAtualizarSomenteDesconto() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(10);

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertAll(
            () -> assertEquals(
                10,
                solicitacao.getDesconto()
            ),
            () -> assertEquals(
                "Desconto comercial",
                solicitacao.getJustificativa()
            ),
            () -> assertEquals(
                EstadoSolicitacao.PENDENTE,
                solicitacao.getEstadoSolicitacao()
            )
        );
    }

    @Test
    void deveAtualizarSomenteJustificativa() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setJustificativa(
            "Nova justificativa"
        );

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertAll(
            () -> assertEquals(
                "Nova justificativa",
                solicitacao.getJustificativa()
            ),
            () -> assertEquals(
                5,
                solicitacao.getDesconto()
            ),
            () -> assertEquals(
                EstadoSolicitacao.PENDENTE,
                solicitacao.getEstadoSolicitacao()
            )
        );
    }

    @Test
    void deveMapearEstadoAprovadoNaAtualizacao() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertEquals(
            EstadoSolicitacao.APROVADA,
            solicitacao.getEstadoSolicitacao()
        );

        assertEquals(5, solicitacao.getDesconto());
    }

    @Test
    void deveMapearEstadoCanceladoNaAtualizacao() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setEstadoSolicitacao(
            EstadoSolicitacao.CANCELADA
        );

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertEquals(
            EstadoSolicitacao.CANCELADA,
            solicitacao.getEstadoSolicitacao()
        );
    }

    @Test
    void deveAtualizarDataDecisao() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDataDecisao(dataDecisao);

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertEquals(
            dataDecisao,
            solicitacao.getDataDecisao()
        );
    }

    @Test
    void devePreservarClienteNaAtualizacao() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setClienteNome("Outro Cliente");

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertSame(cliente, solicitacao.getCliente());

        assertEquals(
            "Cliente Teste",
            solicitacao.getCliente().getNome()
        );
    }

    @Test
    void devePreservarGerenteNaAtualizacao() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setGerenteNome("Outro Gerente");

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertSame(gerente, solicitacao.getGerente());

        assertEquals(
            "Gerente Teste",
            solicitacao.getGerente().getNome()
        );
    }

    @Test
    void devePreservarPedidoNaAtualizacao() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setPedidoId(99L);

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertSame(pedido, solicitacao.getPedido());

        assertEquals(
            30L,
            solicitacao.getPedido().getId()
        );
    }

    @Test
    void deveIgnorarDescontoNuloNaAtualizacao() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(null);

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertEquals(5, solicitacao.getDesconto());
    }

    @Test
    void devePreservarDataDecisaoQuandoCampoForNulo() {

        solicitacao.setDataDecisao(dataDecisao);

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        assertEquals(
            dataDecisao,
            solicitacao.getDataDecisao()
        );
    }

    @Test
    void deveIgnorarCamposNulosNaAtualizacao() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        solicitacaoMapper.updateEntity(
            solicitacao,
            atualizacao
        );

        verificarDadosOriginais();
    }

    @Test
    void devePreservarEntidadeQuandoDtoForNulo() {

        solicitacaoMapper.updateEntity(
            solicitacao,
            null
        );

        verificarDadosOriginais();
    }

    @Test
    void deveConverterEntidadeComCamposNulos() {

        Solicitacao solicitacaoVazia =
            new Solicitacao();

        SolicitacaoGetDTO resultado =
            solicitacaoMapper.toGetDTO(
                solicitacaoVazia
            );

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getClienteNome()),
            () -> assertNull(resultado.getGerenteNome()),
            () -> assertNull(resultado.getPedidoId()),
            () -> assertEquals(0, resultado.getDesconto()),
            () -> assertNull(resultado.getJustificativa()),
            () -> assertNull(resultado.getEstadoSolicitacao()),
            () -> assertNull(resultado.getDataDecisao())
        );
    }

    @Test
    void deveConverterDtoComCamposNulos() {

        SolicitacaoPostDTO dtoVazio =
            new SolicitacaoPostDTO();

        Solicitacao resultado =
            solicitacaoMapper.toEntity(dtoVazio);

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getId()),
            () -> assertNull(resultado.getCliente()),
            () -> assertNull(resultado.getGerente()),
            () -> assertNull(resultado.getPedido()),
            () -> assertEquals(0, resultado.getDesconto()),
            () -> assertNull(resultado.getJustificativa()),
            () -> assertNull(resultado.getEstadoSolicitacao()),
            () -> assertNull(resultado.getDataDecisao()),
            () -> assertNotNull(resultado.getDataSolicitacao())
        );
    }

    private void verificarDadosOriginais() {

        assertAll(
            () -> assertEquals(1L, solicitacao.getId()),
            () -> assertSame(cliente, solicitacao.getCliente()),
            () -> assertSame(gerente, solicitacao.getGerente()),
            () -> assertSame(pedido, solicitacao.getPedido()),
            () -> assertEquals(5, solicitacao.getDesconto()),
            () -> assertEquals(
                "Desconto comercial",
                solicitacao.getJustificativa()
            ),
            () -> assertEquals(
                EstadoSolicitacao.PENDENTE,
                solicitacao.getEstadoSolicitacao()
            ),
            () -> assertEquals(
                dataSolicitacao,
                solicitacao.getDataSolicitacao()
            ),
            () -> assertNull(solicitacao.getDataDecisao())
        );
    }
}
