
package li.nexus.nexus.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;

import li.nexus.nexus.dto.PagamentoGetDTO;
import li.nexus.nexus.dto.PagamentoPostDTO;
import li.nexus.nexus.entity.Pagamento;

import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.FormaPagamento;

import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.PagamentoNaoEncontradoException;

import li.nexus.nexus.mapper.PagamentoMapperImpl;
import li.nexus.nexus.repository.PagamentoRepository;
import li.nexus.nexus.service.PagamentoService;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
@Import({
    PagamentoService.class,
    PagamentoMapperImpl.class
})
class PagamentoIntegrationTest {

    @Autowired
    private PagamentoService service;

    @Autowired
    private PagamentoRepository repository;

    @Autowired
    private EntityManager entityManager;

    private PagamentoPostDTO dto;

    @BeforeEach
    void configurar() {

        dto = new PagamentoPostDTO();

        dto.setEstadoPagamento(EstadoPagamento.PENDENTE);
        dto.setFormaPagamento(FormaPagamento.PIX);
    }

    private void sincronizarBanco() {

        repository.flush();
        entityManager.clear();
    }

    private Long cadastrarPagamento() {

        service.savePagamento(dto);

        sincronizarBanco();

        return repository.findAll().get(0).getId();
    }

    private Pagamento buscarPagamento(Long id) {

        return repository.findById(id).orElseThrow();
    }

    // TESTES DE CADASTRO

    @Test
    void deveCadastrarPagamentoComSucesso() {

        PagamentoGetDTO resultado =
            service.savePagamento(dto);

        sincronizarBanco();

        assertNotNull(resultado);
        assertEquals(1L, repository.count());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        Long id = cadastrarPagamento();

        assertNotNull(id);
        assertTrue(repository.existsById(id));
    }

    @Test
    void devePersistirTodosOsDadosDoPagamento() {

        Long id = cadastrarPagamento();

        Pagamento pagamento = buscarPagamento(id);

        assertEquals(
            dto.getEstadoPagamento(),
            pagamento.getEstadoPagamento()
        );

        assertEquals(
            dto.getFormaPagamento(),
            pagamento.getFormaPagamento()
        );
    }

    @Test
    void deveRetornarTodosOsDadosNoDTO() {

        PagamentoGetDTO resultado =
            service.savePagamento(dto);

        sincronizarBanco();

        assertEquals(
            dto.getEstadoPagamento(),
            resultado.getEstadoPagamento()
        );

        assertEquals(
            dto.getFormaPagamento(),
            resultado.getFormaPagamento()
        );
    }

    // TESTES DOS ESTADOS DE PAGAMENTO

    @Test
    void deveCadastrarPagamentoPago() {

        dto.setEstadoPagamento(EstadoPagamento.PAGO);

        Long id = cadastrarPagamento();

        assertEquals(
            EstadoPagamento.PAGO,
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    @Test
    void deveCadastrarPagamentoPendente() {

        dto.setEstadoPagamento(EstadoPagamento.PENDENTE);

        Long id = cadastrarPagamento();

        assertEquals(
            EstadoPagamento.PENDENTE,
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    @Test
    void deveCadastrarPagamentoCancelado() {

        dto.setEstadoPagamento(EstadoPagamento.CANCELADO);

        Long id = cadastrarPagamento();

        assertEquals(
            EstadoPagamento.CANCELADO,
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    // TESTES DAS FORMAS DE PAGAMENTO

    @Test
    void deveCadastrarPagamentoPorPix() {

        dto.setFormaPagamento(FormaPagamento.PIX);

        Long id = cadastrarPagamento();

        assertEquals(
            FormaPagamento.PIX,
            buscarPagamento(id).getFormaPagamento()
        );
    }

    @Test
    void deveCadastrarPagamentoPorDinheiro() {

        dto.setFormaPagamento(FormaPagamento.DINHEIRO);

        Long id = cadastrarPagamento();

        assertEquals(
            FormaPagamento.DINHEIRO,
            buscarPagamento(id).getFormaPagamento()
        );
    }

    @Test
    void deveCadastrarPagamentoPorLimite() {

        dto.setFormaPagamento(FormaPagamento.LIMITE);

        Long id = cadastrarPagamento();

        assertEquals(
            FormaPagamento.LIMITE,
            buscarPagamento(id).getFormaPagamento()
        );
    }

    @Test
    void deveCadastrarTodasAsCombinacoesDePagamento() {

        for (EstadoPagamento estado : EstadoPagamento.values()) {

            for (FormaPagamento forma : FormaPagamento.values()) {

                PagamentoPostDTO novo = new PagamentoPostDTO();

                novo.setEstadoPagamento(estado);
                novo.setFormaPagamento(forma);

                PagamentoGetDTO resultado =
                    service.savePagamento(novo);

                assertEquals(
                    estado,
                    resultado.getEstadoPagamento()
                );

                assertEquals(
                    forma,
                    resultado.getFormaPagamento()
                );
            }
        }

        sincronizarBanco();

        List<Pagamento> pagamentos = repository.findAll();

        assertEquals(9, pagamentos.size());

        for (EstadoPagamento estado : EstadoPagamento.values()) {

            for (FormaPagamento forma : FormaPagamento.values()) {

                assertTrue(
                    pagamentos.stream().anyMatch(
                        p -> p.getEstadoPagamento() == estado
                            && p.getFormaPagamento() == forma
                    )
                );
            }
        }
    }

    // TESTES DE CAMPOS NULOS

    @Test
    void deveAceitarEstadoNuloNaImplementacaoAtual() {

        dto.setEstadoPagamento(null);

        Long id = cadastrarPagamento();

        assertNull(
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    @Test
    void deveAceitarFormaNulaNaImplementacaoAtual() {

        dto.setFormaPagamento(null);

        Long id = cadastrarPagamento();

        assertNull(
            buscarPagamento(id).getFormaPagamento()
        );
    }

    @Test
    void deveAceitarTodosOsCamposNulosNaImplementacaoAtual() {

        dto.setEstadoPagamento(null);
        dto.setFormaPagamento(null);

        Long id = cadastrarPagamento();

        Pagamento pagamento = buscarPagamento(id);

        assertNotNull(pagamento.getId());
        assertNull(pagamento.getEstadoPagamento());
        assertNull(pagamento.getFormaPagamento());
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarPagamentoPorId() {

        Long id = cadastrarPagamento();

        PagamentoGetDTO resultado =
            service.getPagamentoById(id);

        assertNotNull(resultado);

        assertEquals(
            EstadoPagamento.PENDENTE,
            resultado.getEstadoPagamento()
        );

        assertEquals(
            FormaPagamento.PIX,
            resultado.getFormaPagamento()
        );
    }

    @Test
    void deveLancarExceptionQuandoIdNaoExiste() {

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> service.getPagamentoById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarPagamentoCadastrado() {

        cadastrarPagamento();

        List<PagamentoGetDTO> pagamentos =
            service.getPagamentos();

        assertEquals(1, pagamentos.size());

        assertEquals(
            FormaPagamento.PIX,
            pagamentos.get(0).getFormaPagamento()
        );
    }

    @Test
    void deveListarMultiplosPagamentos() {

        cadastrarPagamento();

        PagamentoPostDTO segundo = new PagamentoPostDTO();

        segundo.setEstadoPagamento(EstadoPagamento.PAGO);
        segundo.setFormaPagamento(FormaPagamento.DINHEIRO);

        service.savePagamento(segundo);

        PagamentoPostDTO terceiro = new PagamentoPostDTO();

        terceiro.setEstadoPagamento(EstadoPagamento.CANCELADO);
        terceiro.setFormaPagamento(FormaPagamento.LIMITE);

        service.savePagamento(terceiro);

        sincronizarBanco();

        List<PagamentoGetDTO> pagamentos =
            service.getPagamentos();

        assertEquals(3, pagamentos.size());

        assertTrue(
            pagamentos.stream().anyMatch(
                p -> p.getEstadoPagamento()
                    == EstadoPagamento.PENDENTE
            )
        );

        assertTrue(
            pagamentos.stream().anyMatch(
                p -> p.getEstadoPagamento()
                    == EstadoPagamento.PAGO
            )
        );

        assertTrue(
            pagamentos.stream().anyMatch(
                p -> p.getEstadoPagamento()
                    == EstadoPagamento.CANCELADO
            )
        );
    }

    @Test
    void deveLancarExceptionQuandoListaEstiverVazia() {

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getPagamentos()
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarPagamentoParaPago() {

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PAGO);

        PagamentoGetDTO resultado =
            service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoPagamento.PAGO,
            resultado.getEstadoPagamento()
        );

        assertEquals(
            EstadoPagamento.PAGO,
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    @Test
    void deveAtualizarPagamentoParaCancelado() {

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(
            EstadoPagamento.CANCELADO
        );

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoPagamento.CANCELADO,
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    @Test
    void deveAtualizarFormaParaDinheiro() {

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setFormaPagamento(
            FormaPagamento.DINHEIRO
        );

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            FormaPagamento.DINHEIRO,
            buscarPagamento(id).getFormaPagamento()
        );
    }

    @Test
    void deveAtualizarFormaParaLimite() {

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setFormaPagamento(FormaPagamento.LIMITE);

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            FormaPagamento.LIMITE,
            buscarPagamento(id).getFormaPagamento()
        );
    }

    @Test
    void deveAtualizarTodosOsCampos() {

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PAGO);
        atualizacao.setFormaPagamento(FormaPagamento.DINHEIRO);

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        Pagamento pagamento = buscarPagamento(id);

        assertEquals(
            EstadoPagamento.PAGO,
            pagamento.getEstadoPagamento()
        );

        assertEquals(
            FormaPagamento.DINHEIRO,
            pagamento.getFormaPagamento()
        );
    }

    @Test
    void devePreservarIdAoAtualizarPagamento() {

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PAGO);

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(id, buscarPagamento(id).getId());
        assertEquals(1L, repository.count());
    }

    @Test
    void devePreservarFormaAoAtualizarEstado() {

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PAGO);

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            FormaPagamento.PIX,
            buscarPagamento(id).getFormaPagamento()
        );
    }

    @Test
    void devePreservarEstadoAoAtualizarForma() {

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setFormaPagamento(FormaPagamento.LIMITE);

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoPagamento.PENDENTE,
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    @Test
    void deveIgnorarTodosOsCamposNulosNaAtualizacao() {

        Long id = cadastrarPagamento();

        service.patchPagamento(
            id,
            new PagamentoPostDTO()
        );

        sincronizarBanco();

        Pagamento pagamento = buscarPagamento(id);

        assertEquals(
            EstadoPagamento.PENDENTE,
            pagamento.getEstadoPagamento()
        );

        assertEquals(
            FormaPagamento.PIX,
            pagamento.getFormaPagamento()
        );
    }

    @Test
    void devePermitirRetornarPagamentoPagoParaPendenteNaImplementacaoAtual() {

        dto.setEstadoPagamento(EstadoPagamento.PAGO);

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PENDENTE);

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoPagamento.PENDENTE,
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    @Test
    void devePermitirReativarPagamentoCanceladoNaImplementacaoAtual() {

        dto.setEstadoPagamento(EstadoPagamento.CANCELADO);

        Long id = cadastrarPagamento();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PAGO);

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoPagamento.PAGO,
            buscarPagamento(id).getEstadoPagamento()
        );
    }

    @Test
    void deveLancarExceptionAoAtualizarPagamentoInexistente() {

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PAGO);

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> service.patchPagamento(
                Long.MAX_VALUE,
                atualizacao
            )
        );
    }

    // TESTES DE EXCLUSAO

    @Test
    void deveExcluirPagamentoComSucesso() {

        Long id = cadastrarPagamento();

        service.deletePagamentoById(id);

        sincronizarBanco();

        assertFalse(repository.existsById(id));
    }

    @Test
    void deveManterRegistroFisicoAposExclusao() {

        Long id = cadastrarPagamento();

        service.deletePagamentoById(id);

        sincronizarBanco();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM pagamento " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", id)
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void devePreservarDadosAposExclusao() {

        Long id = cadastrarPagamento();

        service.deletePagamentoById(id);

        sincronizarBanco();

        Object[] dados = (Object[]) entityManager
            .createNativeQuery(
                "SELECT estado_pagamento, forma_pagamento " +
                "FROM pagamento WHERE id = :id"
            )
            .setParameter("id", id)
            .getSingleResult();

        assertEquals("PENDENTE", dados[0].toString());
        assertEquals("PIX", dados[1].toString());
    }

    @Test
    void naoDeveBuscarPagamentoExcluido() {

        Long id = cadastrarPagamento();

        service.deletePagamentoById(id);

        sincronizarBanco();

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> service.getPagamentoById(id)
        );
    }

    @Test
    void naoDeveListarPagamentoExcluido() {

        Long id = cadastrarPagamento();

        service.deletePagamentoById(id);

        sincronizarBanco();

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getPagamentos()
        );
    }

    @Test
    void naoDeveAtualizarPagamentoExcluido() {

        Long id = cadastrarPagamento();

        service.deletePagamentoById(id);

        sincronizarBanco();

        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PAGO);

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> service.patchPagamento(id, atualizacao)
        );
    }

    @Test
    void deveLancarExceptionAoExcluirPagamentoInexistente() {

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> service.deletePagamentoById(Long.MAX_VALUE)
        );
    }

    @Test
    void naoDeveExcluirMesmoPagamentoDuasVezes() {

        Long id = cadastrarPagamento();

        service.deletePagamentoById(id);

        sincronizarBanco();

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> service.deletePagamentoById(id)
        );
    }

    // TESTE DO FLUXO COMPLETO

    @Test
    void deveExecutarFluxoCompletoDoPagamento() {

        // Cadastro
        Long id = cadastrarPagamento();

        assertNotNull(id);

        // Busca
        PagamentoGetDTO encontrado =
            service.getPagamentoById(id);

        assertEquals(
            EstadoPagamento.PENDENTE,
            encontrado.getEstadoPagamento()
        );

        assertEquals(
            FormaPagamento.PIX,
            encontrado.getFormaPagamento()
        );

        // Atualizacao
        PagamentoPostDTO atualizacao =
            new PagamentoPostDTO();

        atualizacao.setEstadoPagamento(EstadoPagamento.PAGO);

        service.patchPagamento(id, atualizacao);

        sincronizarBanco();

        // Verificacao da atualizacao
        PagamentoGetDTO atualizado =
            service.getPagamentoById(id);

        assertEquals(
            EstadoPagamento.PAGO,
            atualizado.getEstadoPagamento()
        );

        // Listagem
        assertEquals(1, service.getPagamentos().size());

        // Exclusao
        service.deletePagamentoById(id);

        sincronizarBanco();

        assertFalse(repository.existsById(id));
        assertEquals(0L, repository.count());
    }
}
