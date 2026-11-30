
package li.nexus.nexus.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import jakarta.persistence.EntityManager;

import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.FormaPagamento;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
class PagamentoRepositoryTest {

    @Autowired
    private PagamentoRepository repository;

    @Autowired
    private EntityManager entityManager;

    private Pagamento pagamento;

    @BeforeEach
    void configurar() {

        pagamento = new Pagamento();

        pagamento.setEstadoPagamento(EstadoPagamento.PENDENTE);
        pagamento.setFormaPagamento(FormaPagamento.PIX);
    }

    private Pagamento salvarPagamento() {

        Pagamento salvo = repository.saveAndFlush(pagamento);

        entityManager.clear();

        return salvo;
    }

    // TESTES DE CADASTRO

    @Test
    void deveSalvarPagamento() {

        Pagamento salvo = salvarPagamento();

        assertNotNull(salvo);
        assertNotNull(salvo.getId());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        assertNull(pagamento.getId());

        Pagamento salvo = salvarPagamento();

        assertNotNull(salvo.getId());
    }

    @Test
    void devePersistirTodosOsCampos() {

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(salvo.getId(), encontrado.getId());

        assertEquals(
            EstadoPagamento.PENDENTE,
            encontrado.getEstadoPagamento()
        );

        assertEquals(
            FormaPagamento.PIX,
            encontrado.getFormaPagamento()
        );
    }

    // TESTES DOS ESTADOS DE PAGAMENTO

    @Test
    void deveSalvarPagamentoPago() {

        pagamento.setEstadoPagamento(EstadoPagamento.PAGO);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            EstadoPagamento.PAGO,
            encontrado.getEstadoPagamento()
        );
    }

    @Test
    void deveSalvarPagamentoPendente() {

        pagamento.setEstadoPagamento(EstadoPagamento.PENDENTE);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            EstadoPagamento.PENDENTE,
            encontrado.getEstadoPagamento()
        );
    }

    @Test
    void deveSalvarPagamentoCancelado() {

        pagamento.setEstadoPagamento(EstadoPagamento.CANCELADO);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            EstadoPagamento.CANCELADO,
            encontrado.getEstadoPagamento()
        );
    }

    // TESTES DAS FORMAS DE PAGAMENTO

    @Test
    void deveSalvarPagamentoPorLimite() {

        pagamento.setFormaPagamento(FormaPagamento.LIMITE);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            FormaPagamento.LIMITE,
            encontrado.getFormaPagamento()
        );
    }

    @Test
    void deveSalvarPagamentoPorDinheiro() {

        pagamento.setFormaPagamento(FormaPagamento.DINHEIRO);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            FormaPagamento.DINHEIRO,
            encontrado.getFormaPagamento()
        );
    }

    @Test
    void deveSalvarPagamentoPorPix() {

        pagamento.setFormaPagamento(FormaPagamento.PIX);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            FormaPagamento.PIX,
            encontrado.getFormaPagamento()
        );
    }

    @Test
    void devePersistirTodasAsCombinacoesDePagamento() {

        for (EstadoPagamento estado : EstadoPagamento.values()) {

            for (FormaPagamento forma : FormaPagamento.values()) {

                Pagamento novoPagamento = new Pagamento();

                novoPagamento.setEstadoPagamento(estado);
                novoPagamento.setFormaPagamento(forma);

                Pagamento salvo =
                    repository.saveAndFlush(novoPagamento);

                entityManager.clear();

                Pagamento encontrado = repository
                    .findById(salvo.getId())
                    .orElseThrow();

                assertEquals(
                    estado,
                    encontrado.getEstadoPagamento()
                );

                assertEquals(
                    forma,
                    encontrado.getFormaPagamento()
                );
            }
        }

        assertEquals(9L, repository.count());
    }

    // TESTES DE CAMPOS NULOS

    @Test
    void deveAceitarEstadoNuloNaValidacaoAtual() {

        pagamento.setEstadoPagamento(null);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNull(encontrado.getEstadoPagamento());
    }

    @Test
    void deveAceitarFormaNulaNaValidacaoAtual() {

        pagamento.setFormaPagamento(null);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNull(encontrado.getFormaPagamento());
    }

    @Test
    void deveAceitarTodosOsCamposNulosNaValidacaoAtual() {

        pagamento.setEstadoPagamento(null);
        pagamento.setFormaPagamento(null);

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNotNull(encontrado.getId());
        assertNull(encontrado.getEstadoPagamento());
        assertNull(encontrado.getFormaPagamento());
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarPagamentoPorId() {

        Pagamento salvo = salvarPagamento();

        Pagamento encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(salvo.getId(), encontrado.getId());
    }

    @Test
    void deveRetornarOptionalVazioQuandoIdNaoExiste() {

        assertTrue(
            repository.findById(Long.MAX_VALUE).isEmpty()
        );
    }

    @Test
    void deveRetornarTrueQuandoPagamentoExiste() {

        Pagamento salvo = salvarPagamento();

        assertTrue(
            repository.existsById(salvo.getId())
        );
    }

    @Test
    void deveRetornarFalseQuandoPagamentoNaoExiste() {

        assertFalse(
            repository.existsById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarPagamentoCadastrado() {

        salvarPagamento();

        List<Pagamento> pagamentos = repository.findAll();

        assertEquals(1, pagamentos.size());

        assertEquals(
            FormaPagamento.PIX,
            pagamentos.get(0).getFormaPagamento()
        );
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistemPagamentos() {

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveListarMultiplosPagamentos() {

        salvarPagamento();

        Pagamento segundoPagamento = new Pagamento();

        segundoPagamento.setEstadoPagamento(EstadoPagamento.PAGO);
        segundoPagamento.setFormaPagamento(FormaPagamento.DINHEIRO);

        repository.saveAndFlush(segundoPagamento);

        Pagamento terceiroPagamento = new Pagamento();

        terceiroPagamento.setEstadoPagamento(EstadoPagamento.CANCELADO);
        terceiroPagamento.setFormaPagamento(FormaPagamento.LIMITE);

        repository.saveAndFlush(terceiroPagamento);

        entityManager.clear();

        List<Pagamento> pagamentos = repository.findAll();

        assertEquals(3, pagamentos.size());

        assertTrue(
            pagamentos.stream().anyMatch(
                p -> p.getEstadoPagamento() == EstadoPagamento.PENDENTE
            )
        );

        assertTrue(
            pagamentos.stream().anyMatch(
                p -> p.getEstadoPagamento() == EstadoPagamento.PAGO
            )
        );

        assertTrue(
            pagamentos.stream().anyMatch(
                p -> p.getEstadoPagamento() == EstadoPagamento.CANCELADO
            )
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarPagamentoParaPago() {

        Pagamento salvo = salvarPagamento();

        salvo.setEstadoPagamento(EstadoPagamento.PAGO);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Pagamento atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            EstadoPagamento.PAGO,
            atualizado.getEstadoPagamento()
        );
    }

    @Test
    void deveAtualizarPagamentoParaCancelado() {

        Pagamento salvo = salvarPagamento();

        salvo.setEstadoPagamento(EstadoPagamento.CANCELADO);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Pagamento atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            EstadoPagamento.CANCELADO,
            atualizado.getEstadoPagamento()
        );
    }

    @Test
    void deveAtualizarFormaDePagamento() {

        Pagamento salvo = salvarPagamento();

        salvo.setFormaPagamento(FormaPagamento.DINHEIRO);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Pagamento atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            FormaPagamento.DINHEIRO,
            atualizado.getFormaPagamento()
        );
    }

    @Test
    void deveAtualizarTodosOsCampos() {

        Pagamento salvo = salvarPagamento();

        salvo.setEstadoPagamento(EstadoPagamento.PAGO);
        salvo.setFormaPagamento(FormaPagamento.LIMITE);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Pagamento atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            EstadoPagamento.PAGO,
            atualizado.getEstadoPagamento()
        );

        assertEquals(
            FormaPagamento.LIMITE,
            atualizado.getFormaPagamento()
        );
    }

    @Test
    void devePreservarIdAoAtualizarPagamento() {

        Pagamento salvo = salvarPagamento();

        Long idOriginal = salvo.getId();

        salvo.setEstadoPagamento(EstadoPagamento.PAGO);

        Pagamento atualizado =
            repository.saveAndFlush(salvo);

        assertEquals(idOriginal, atualizado.getId());
    }

    @Test
    void devePreservarFormaAoAtualizarEstado() {

        Pagamento salvo = salvarPagamento();

        salvo.setEstadoPagamento(EstadoPagamento.PAGO);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Pagamento atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            FormaPagamento.PIX,
            atualizado.getFormaPagamento()
        );
    }

    @Test
    void devePreservarEstadoAoAtualizarForma() {

        Pagamento salvo = salvarPagamento();

        salvo.setFormaPagamento(FormaPagamento.LIMITE);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Pagamento atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            EstadoPagamento.PENDENTE,
            atualizado.getEstadoPagamento()
        );
    }

    // TESTES DE PERSISTENCIA DOS ENUMS

    @Test
    void devePersistirEstadoComoString() {

        Pagamento salvo = salvarPagamento();

        Object estado = entityManager
            .createNativeQuery(
                "SELECT estado_pagamento FROM pagamento " +
                "WHERE id = :id"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals("PENDENTE", estado.toString());
    }

    @Test
    void devePersistirFormaComoString() {

        Pagamento salvo = salvarPagamento();

        Object forma = entityManager
            .createNativeQuery(
                "SELECT forma_pagamento FROM pagamento " +
                "WHERE id = :id"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals("PIX", forma.toString());
    }

    // TESTES DE SOFT DELETE

    @Test
    void deveExcluirPagamentoLogicamente() {

        Pagamento salvo = salvarPagamento();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(
            repository.findById(salvo.getId()).isEmpty()
        );
    }

    @Test
    void naoDeveEncontrarPagamentoExcluido() {

        Pagamento salvo = salvarPagamento();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertFalse(
            repository.existsById(salvo.getId())
        );
    }

    @Test
    void naoDeveListarPagamentoExcluido() {

        Pagamento salvo = salvarPagamento();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveManterRegistroFisicoAposSoftDelete() {

        Pagamento salvo = salvarPagamento();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM pagamento " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void devePreservarDadosAposSoftDelete() {

        Pagamento salvo = salvarPagamento();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        Object[] dados = (Object[]) entityManager
            .createNativeQuery(
                "SELECT estado_pagamento, forma_pagamento " +
                "FROM pagamento WHERE id = :id"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals("PENDENTE", dados[0].toString());
        assertEquals("PIX", dados[1].toString());
    }

    // TESTES DE CONTAGEM

    @Test
    void deveContarPagamentosCadastrados() {

        salvarPagamento();

        assertEquals(1L, repository.count());
    }

    @Test
    void naoDeveContarPagamentoExcluido() {

        Pagamento salvo = salvarPagamento();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertEquals(0L, repository.count());
    }
}
