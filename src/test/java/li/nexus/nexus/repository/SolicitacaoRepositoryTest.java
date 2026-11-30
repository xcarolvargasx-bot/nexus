
package li.nexus.nexus.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.entity.Pedido;
import li.nexus.nexus.entity.Solicitacao;

import li.nexus.nexus.enums.CategoriaCliente;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.EstadoPedido;
import li.nexus.nexus.enums.EstadoSolicitacao;
import li.nexus.nexus.enums.FormaPagamento;
import li.nexus.nexus.enums.UserRole;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
class SolicitacaoRepositoryTest {

    @Autowired
    private SolicitacaoRepository repository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private GerenteRepository gerenteRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private EntityManager entityManager;

    private Solicitacao solicitacao;
    private Cliente cliente;
    private Gerente gerente;
    private Pedido pedido;

    @BeforeEach
    void configurar() {

        cliente = new Cliente();

        cliente.setNome("Cliente Teste");
        cliente.setCnpj("12345678000195");
        cliente.setEmail("cliente@email.com");
        cliente.setTelefone("48999999999");
        cliente.setLimite(5000.00);
        cliente.setCategoria(CategoriaCliente.BASICO);

        cliente = clienteRepository.saveAndFlush(cliente);

        gerente = new Gerente();

        gerente.setNome("Gerente Teste");
        gerente.setEmail("gerente@email.com");
        gerente.setTelefone("48988888888");
        gerente.setCpf("12345678909");
        gerente.setRole(UserRole.GERENTE);
        gerente.setSenhaHash("hashSenhaTeste");

        gerente = gerenteRepository.saveAndFlush(gerente);

        Pagamento pagamento = new Pagamento();

        pagamento.setEstadoPagamento(EstadoPagamento.PENDENTE);
        pagamento.setFormaPagamento(FormaPagamento.PIX);

        pagamento = pagamentoRepository.saveAndFlush(pagamento);

        pedido = new Pedido();

        pedido.setDataEmissao(LocalDate.now());
        pedido.setDataVencimento(LocalDate.now().plusDays(30));
        pedido.setEstadoPedido(EstadoPedido.PENDENTE);
        pedido.setCliente(cliente);
        pedido.setPagamento(pagamento);

        pedido = pedidoRepository.saveAndFlush(pedido);

        solicitacao = new Solicitacao();

        solicitacao.setCliente(cliente);
        solicitacao.setGerente(gerente);
        solicitacao.setPedido(pedido);
        solicitacao.setDesconto(5);
        solicitacao.setJustificativa("Desconto solicitado pelo cliente");
        solicitacao.setEstadoSolicitacao(EstadoSolicitacao.PENDENTE);

        solicitacao.setDataSolicitacao(
            LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)
        );
    }

    private Solicitacao salvarSolicitacao() {

        Solicitacao salva =
            repository.saveAndFlush(solicitacao);

        entityManager.clear();

        return salva;
    }

    private Solicitacao buscarSolicitacao(Long id) {

        return repository.findById(id).orElseThrow();
    }

    private void excluirSolicitacao(Long id) {

        repository.deleteById(id);
        repository.flush();

        entityManager.clear();
    }

    // TESTES DE CADASTRO

    @Test
    void deveSalvarSolicitacao() {

        Solicitacao salva = salvarSolicitacao();

        assertNotNull(salva);
        assertNotNull(salva.getId());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        assertNull(solicitacao.getId());

        Solicitacao salva = salvarSolicitacao();

        assertNotNull(salva.getId());
    }

    @Test
    void devePersistirTodosOsCampos() {

        Solicitacao salva = salvarSolicitacao();

        Solicitacao encontrada =
            buscarSolicitacao(salva.getId());

        assertEquals(5, encontrada.getDesconto());

        assertEquals(
            solicitacao.getJustificativa(),
            encontrada.getJustificativa()
        );

        assertEquals(
            EstadoSolicitacao.PENDENTE,
            encontrada.getEstadoSolicitacao()
        );

        assertEquals(
            solicitacao.getDataSolicitacao(),
            encontrada.getDataSolicitacao()
        );

        assertEquals(
            cliente.getId(),
            encontrada.getCliente().getId()
        );

        assertEquals(
            gerente.getId(),
            encontrada.getGerente().getId()
        );

        assertEquals(
            pedido.getId(),
            encontrada.getPedido().getId()
        );
    }

    // TESTES DE DESCONTO

    @Test
    void deveSalvarDescontoDeCincoPorCento() {

        solicitacao.setDesconto(5);

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            5,
            buscarSolicitacao(salva.getId()).getDesconto()
        );
    }

    @Test
    void deveSalvarDescontoDeDezPorCento() {

        solicitacao.setDesconto(10);

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            10,
            buscarSolicitacao(salva.getId()).getDesconto()
        );
    }

    @Test
    void deveAceitarDescontoZeroNaValidacaoAtual() {

        solicitacao.setDesconto(0);

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            0,
            buscarSolicitacao(salva.getId()).getDesconto()
        );
    }

    @Test
    void deveAceitarDescontoNegativoNaValidacaoAtual() {

        solicitacao.setDesconto(-5);

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            -5,
            buscarSolicitacao(salva.getId()).getDesconto()
        );
    }

    @Test
    void deveAceitarDescontoAcimaDeDezNaValidacaoAtual() {

        solicitacao.setDesconto(15);

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            15,
            buscarSolicitacao(salva.getId()).getDesconto()
        );
    }

    @Test
    void deveAceitarDescontoDiferenteDeCincoEDez() {

        solicitacao.setDesconto(7);

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            7,
            buscarSolicitacao(salva.getId()).getDesconto()
        );
    }

    // TESTES DA JUSTIFICATIVA

    @Test
    void devePersistirJustificativa() {

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            "Desconto solicitado pelo cliente",
            buscarSolicitacao(salva.getId()).getJustificativa()
        );
    }

    @Test
    void deveAceitarJustificativaCom500Caracteres() {

        solicitacao.setJustificativa("A".repeat(500));

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            500,
            buscarSolicitacao(salva.getId())
                .getJustificativa().length()
        );
    }

    @Test
    void deveRejeitarJustificativaComMaisDe500Caracteres() {

        solicitacao.setJustificativa("A".repeat(501));

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(solicitacao)
        );
    }

    @Test
    void deveAceitarJustificativaNulaNaValidacaoAtual() {

        solicitacao.setJustificativa(null);

        Solicitacao salva = salvarSolicitacao();

        assertNull(
            buscarSolicitacao(salva.getId()).getJustificativa()
        );
    }

    @Test
    void deveAceitarJustificativaVaziaNaValidacaoAtual() {

        solicitacao.setJustificativa("");

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            "",
            buscarSolicitacao(salva.getId()).getJustificativa()
        );
    }

    // TESTES DOS ESTADOS

    @Test
    void deveSalvarSolicitacaoPendente() {

        solicitacao.setEstadoSolicitacao(
            EstadoSolicitacao.PENDENTE
        );

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            EstadoSolicitacao.PENDENTE,
            buscarSolicitacao(salva.getId()).getEstadoSolicitacao()
        );
    }

    @Test
    void deveSalvarSolicitacaoAprovada() {

        solicitacao.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            EstadoSolicitacao.APROVADA,
            buscarSolicitacao(salva.getId()).getEstadoSolicitacao()
        );
    }

    @Test
    void deveSalvarSolicitacaoCancelada() {

        solicitacao.setEstadoSolicitacao(
            EstadoSolicitacao.CANCELADA
        );

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            EstadoSolicitacao.CANCELADA,
            buscarSolicitacao(salva.getId()).getEstadoSolicitacao()
        );
    }

    @Test
    void deveAceitarEstadoNuloNaValidacaoAtual() {

        solicitacao.setEstadoSolicitacao(null);

        Solicitacao salva = salvarSolicitacao();

        assertNull(
            buscarSolicitacao(salva.getId()).getEstadoSolicitacao()
        );
    }

    @Test
    void devePersistirEstadoComoString() {

        Solicitacao salva = salvarSolicitacao();

        Object estado = entityManager
            .createNativeQuery(
                "SELECT estado_solicitacao FROM solicitacao " +
                "WHERE id = :id"
            )
            .setParameter("id", salva.getId())
            .getSingleResult();

        assertEquals("PENDENTE", estado.toString());
    }

    // TESTES DAS DATAS

    @Test
    void deveInicializarDataSolicitacaoAutomaticamente() {

        LocalDateTime antes = LocalDateTime.now();

        Solicitacao nova = new Solicitacao();

        LocalDateTime depois = LocalDateTime.now();

        assertNotNull(nova.getDataSolicitacao());

        assertFalse(
            nova.getDataSolicitacao().isBefore(antes)
        );

        assertFalse(
            nova.getDataSolicitacao().isAfter(depois)
        );
    }

    @Test
    void devePersistirDataSolicitacao() {

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            solicitacao.getDataSolicitacao(),
            buscarSolicitacao(salva.getId()).getDataSolicitacao()
        );
    }

    @Test
    void deveAceitarDataDecisaoNula() {

        Solicitacao salva = salvarSolicitacao();

        assertNull(
            buscarSolicitacao(salva.getId()).getDataDecisao()
        );
    }

    @Test
    void devePersistirDataDecisao() {

        LocalDateTime data =
            LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        solicitacao.setDataDecisao(data);

        Solicitacao salva = salvarSolicitacao();

        assertEquals(
            data,
            buscarSolicitacao(salva.getId()).getDataDecisao()
        );
    }

    @Test
    void deveAceitarDataSolicitacaoNulaNaValidacaoAtual() {

        solicitacao.setDataSolicitacao(null);

        Solicitacao salva = salvarSolicitacao();

        assertNull(
            buscarSolicitacao(salva.getId()).getDataSolicitacao()
        );
    }

    // TESTES DE RELACIONAMENTOS

    @Test
    void devePersistirRelacionamentoComCliente() {

        Solicitacao salva = salvarSolicitacao();

        Cliente encontrado =
            buscarSolicitacao(salva.getId()).getCliente();

        assertNotNull(encontrado);
        assertEquals(cliente.getId(), encontrado.getId());
        assertEquals("Cliente Teste", encontrado.getNome());
    }

    @Test
    void devePersistirRelacionamentoComGerente() {

        Solicitacao salva = salvarSolicitacao();

        Gerente encontrado =
            buscarSolicitacao(salva.getId()).getGerente();

        assertNotNull(encontrado);
        assertEquals(gerente.getId(), encontrado.getId());
        assertEquals("Gerente Teste", encontrado.getNome());
    }

    @Test
    void devePersistirRelacionamentoComPedido() {

        Solicitacao salva = salvarSolicitacao();

        Pedido encontrado =
            buscarSolicitacao(salva.getId()).getPedido();

        assertNotNull(encontrado);
        assertEquals(pedido.getId(), encontrado.getId());
    }

    @Test
    void deveRejeitarSolicitacaoSemCliente() {

        solicitacao.setCliente(null);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(solicitacao)
        );
    }

    @Test
    void deveRejeitarSolicitacaoSemGerente() {

        solicitacao.setGerente(null);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(solicitacao)
        );
    }

    @Test
    void deveRejeitarSolicitacaoSemPedido() {

        solicitacao.setPedido(null);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(solicitacao)
        );
    }

    @Test
    void devePermitirMultiplasSolicitacoesNoMesmoPedido() {

        salvarSolicitacao();

        Solicitacao segunda = new Solicitacao();

        segunda.setCliente(cliente);
        segunda.setGerente(gerente);
        segunda.setPedido(pedido);
        segunda.setDesconto(10);
        segunda.setJustificativa("Segunda solicitacao");
        segunda.setEstadoSolicitacao(EstadoSolicitacao.PENDENTE);

        repository.saveAndFlush(segunda);

        entityManager.clear();

        List<Solicitacao> solicitacoes = repository.findAll();

        assertEquals(2, solicitacoes.size());

        assertTrue(
            solicitacoes.stream().allMatch(
                s -> s.getPedido().getId().equals(pedido.getId())
            )
        );
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarSolicitacaoPorId() {

        Solicitacao salva = salvarSolicitacao();

        Solicitacao encontrada =
            buscarSolicitacao(salva.getId());

        assertEquals(salva.getId(), encontrada.getId());
    }

    @Test
    void deveRetornarOptionalVazioQuandoIdNaoExiste() {

        assertTrue(
            repository.findById(Long.MAX_VALUE).isEmpty()
        );
    }

    @Test
    void deveRetornarTrueQuandoSolicitacaoExiste() {

        Solicitacao salva = salvarSolicitacao();

        assertTrue(
            repository.existsById(salva.getId())
        );
    }

    @Test
    void deveRetornarFalseQuandoSolicitacaoNaoExiste() {

        assertFalse(
            repository.existsById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarSolicitacaoCadastrada() {

        salvarSolicitacao();

        List<Solicitacao> solicitacoes = repository.findAll();

        assertEquals(1, solicitacoes.size());
        assertEquals(5, solicitacoes.get(0).getDesconto());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistemSolicitacoes() {

        assertTrue(repository.findAll().isEmpty());
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarDesconto() {

        Solicitacao salva = salvarSolicitacao();

        salva.setDesconto(10);

        repository.saveAndFlush(salva);

        entityManager.clear();

        assertEquals(
            10,
            buscarSolicitacao(salva.getId()).getDesconto()
        );
    }

    @Test
    void deveAtualizarJustificativa() {

        Solicitacao salva = salvarSolicitacao();

        salva.setJustificativa("Justificativa atualizada");

        repository.saveAndFlush(salva);

        entityManager.clear();

        assertEquals(
            "Justificativa atualizada",
            buscarSolicitacao(salva.getId()).getJustificativa()
        );
    }

    @Test
    void deveAtualizarSolicitacaoParaAprovada() {

        Solicitacao salva = salvarSolicitacao();

        salva.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        repository.saveAndFlush(salva);

        entityManager.clear();

        assertEquals(
            EstadoSolicitacao.APROVADA,
            buscarSolicitacao(salva.getId()).getEstadoSolicitacao()
        );
    }

    @Test
    void deveAtualizarSolicitacaoParaCancelada() {

        Solicitacao salva = salvarSolicitacao();

        salva.setEstadoSolicitacao(
            EstadoSolicitacao.CANCELADA
        );

        repository.saveAndFlush(salva);

        entityManager.clear();

        assertEquals(
            EstadoSolicitacao.CANCELADA,
            buscarSolicitacao(salva.getId()).getEstadoSolicitacao()
        );
    }

    @Test
    void deveAtualizarDataDecisao() {

        Solicitacao salva = salvarSolicitacao();

        LocalDateTime data =
            LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        salva.setDataDecisao(data);

        repository.saveAndFlush(salva);

        entityManager.clear();

        assertEquals(
            data,
            buscarSolicitacao(salva.getId()).getDataDecisao()
        );
    }

    @Test
    void devePreservarIdAoAtualizarSolicitacao() {

        Solicitacao salva = salvarSolicitacao();

        Long idOriginal = salva.getId();

        salva.setDesconto(10);

        Solicitacao atualizada =
            repository.saveAndFlush(salva);

        assertEquals(idOriginal, atualizada.getId());
    }

    @Test
    void devePreservarDataSolicitacaoAoAtualizarEstado() {

        Solicitacao salva = salvarSolicitacao();

        LocalDateTime dataOriginal =
            salva.getDataSolicitacao();

        salva.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        repository.saveAndFlush(salva);

        entityManager.clear();

        assertEquals(
            dataOriginal,
            buscarSolicitacao(salva.getId()).getDataSolicitacao()
        );
    }

    @Test
    void devePreservarRelacionamentosAoAtualizarDesconto() {

        Solicitacao salva = salvarSolicitacao();

        salva.setDesconto(10);

        repository.saveAndFlush(salva);

        entityManager.clear();

        Solicitacao atualizada =
            buscarSolicitacao(salva.getId());

        assertEquals(
            cliente.getId(),
            atualizada.getCliente().getId()
        );

        assertEquals(
            gerente.getId(),
            atualizada.getGerente().getId()
        );

        assertEquals(
            pedido.getId(),
            atualizada.getPedido().getId()
        );
    }

    // TESTES DE SOFT DELETE

    @Test
    void deveExcluirSolicitacaoLogicamente() {

        Solicitacao salva = salvarSolicitacao();

        excluirSolicitacao(salva.getId());

        assertTrue(
            repository.findById(salva.getId()).isEmpty()
        );
    }

    @Test
    void naoDeveEncontrarSolicitacaoExcluida() {

        Solicitacao salva = salvarSolicitacao();

        excluirSolicitacao(salva.getId());

        assertFalse(
            repository.existsById(salva.getId())
        );
    }

    @Test
    void naoDeveListarSolicitacaoExcluida() {

        Solicitacao salva = salvarSolicitacao();

        excluirSolicitacao(salva.getId());

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveManterRegistroFisicoAposSoftDelete() {

        Solicitacao salva = salvarSolicitacao();

        excluirSolicitacao(salva.getId());

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM solicitacao " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", salva.getId())
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void devePreservarClienteAoExcluirSolicitacao() {

        Solicitacao salva = salvarSolicitacao();

        excluirSolicitacao(salva.getId());

        assertTrue(
            clienteRepository.existsById(cliente.getId())
        );
    }

    @Test
    void devePreservarGerenteAoExcluirSolicitacao() {

        Solicitacao salva = salvarSolicitacao();

        excluirSolicitacao(salva.getId());

        assertTrue(
            gerenteRepository.existsById(gerente.getId())
        );
    }

    @Test
    void devePreservarPedidoAoExcluirSolicitacao() {

        Solicitacao salva = salvarSolicitacao();

        excluirSolicitacao(salva.getId());

        assertTrue(
            pedidoRepository.existsById(pedido.getId())
        );
    }

    // TESTES DE CONTAGEM

    @Test
    void deveContarSolicitacoesCadastradas() {

        salvarSolicitacao();

        assertEquals(1L, repository.count());
    }

    @Test
    void naoDeveContarSolicitacaoExcluida() {

        Solicitacao salva = salvarSolicitacao();

        excluirSolicitacao(salva.getId());

        assertEquals(0L, repository.count());
    }
}
