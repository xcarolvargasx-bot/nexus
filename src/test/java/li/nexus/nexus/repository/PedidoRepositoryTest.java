
package li.nexus.nexus.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.entity.Pedido;

import li.nexus.nexus.enums.CategoriaCliente;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.EstadoPedido;
import li.nexus.nexus.enums.FormaPagamento;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
class PedidoRepositoryTest {

    @Autowired
    private PedidoRepository repository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private EntityManager entityManager;

    private Pedido pedido;
    private Cliente cliente;
    private Pagamento pagamento;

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

        pagamento = new Pagamento();

        pagamento.setEstadoPagamento(EstadoPagamento.PENDENTE);
        pagamento.setFormaPagamento(FormaPagamento.PIX);

        pagamento = pagamentoRepository.saveAndFlush(pagamento);

        pedido = new Pedido();

        pedido.setDataEmissao(LocalDate.now());
        pedido.setDataVencimento(LocalDate.now().plusDays(30));
        pedido.setEstadoPedido(EstadoPedido.PENDENTE);
        pedido.setCliente(cliente);
        pedido.setPagamento(pagamento);
    }

    private Pedido salvarPedido() {

        Pedido salvo = repository.saveAndFlush(pedido);

        entityManager.clear();

        return salvo;
    }

    private Pedido buscarPedido(Long id) {

        return repository.findById(id).orElseThrow();
    }

    private void excluirPedido(Long id) {

        repository.deleteById(id);
        repository.flush();

        entityManager.clear();
    }

    // TESTES DE CADASTRO

    @Test
    void deveSalvarPedido() {

        Pedido salvo = salvarPedido();

        assertNotNull(salvo);
        assertNotNull(salvo.getId());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        assertNull(pedido.getId());

        Pedido salvo = salvarPedido();

        assertNotNull(salvo.getId());
    }

    @Test
    void devePersistirTodosOsCampos() {

        Pedido salvo = salvarPedido();

        Pedido encontrado = buscarPedido(salvo.getId());

        assertEquals(pedido.getDataEmissao(),
            encontrado.getDataEmissao());

        assertEquals(pedido.getDataVencimento(),
            encontrado.getDataVencimento());

        assertEquals(pedido.getEstadoPedido(),
            encontrado.getEstadoPedido());

        assertEquals(cliente.getId(),
            encontrado.getCliente().getId());

        assertEquals(pagamento.getId(),
            encontrado.getPagamento().getId());
    }

    // TESTES DAS DATAS

    @Test
    void devePersistirDataEmissao() {

        Pedido salvo = salvarPedido();

        Pedido encontrado = buscarPedido(salvo.getId());

        assertEquals(
            LocalDate.now(),
            encontrado.getDataEmissao()
        );
    }

    @Test
    void deveAceitarVencimentoFuturo() {

        pedido.setDataVencimento(
            LocalDate.now().plusDays(60)
        );

        Pedido salvo = salvarPedido();

        assertEquals(
            pedido.getDataVencimento(),
            buscarPedido(salvo.getId()).getDataVencimento()
        );
    }

    @Test
    void deveAceitarVencimentoAmanha() {

        pedido.setDataVencimento(
            LocalDate.now().plusDays(1)
        );

        Pedido salvo = salvarPedido();

        assertEquals(
            pedido.getDataVencimento(),
            buscarPedido(salvo.getId()).getDataVencimento()
        );
    }

    @Test
    void deveRejeitarVencimentoNoDiaAtual() {

        pedido.setDataVencimento(LocalDate.now());

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(pedido)
        );
    }

    @Test
    void deveRejeitarVencimentoPassado() {

        pedido.setDataVencimento(
            LocalDate.now().minusDays(1)
        );

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(pedido)
        );
    }

    @Test
    void deveAceitarVencimentoNuloNaValidacaoAtual() {

        pedido.setDataVencimento(null);

        Pedido salvo = salvarPedido();

        assertNull(
            buscarPedido(salvo.getId()).getDataVencimento()
        );
    }

    @Test
    void deveAceitarDataEmissaoNulaNaValidacaoAtual() {

        pedido.setDataEmissao(null);

        Pedido salvo = salvarPedido();

        assertNull(
            buscarPedido(salvo.getId()).getDataEmissao()
        );
    }

    // TESTES DO ESTADO DO PEDIDO

    @Test
    void deveSalvarPedidoAprovado() {

        pedido.setEstadoPedido(EstadoPedido.APROVADO);

        Pedido salvo = salvarPedido();

        assertEquals(
            EstadoPedido.APROVADO,
            buscarPedido(salvo.getId()).getEstadoPedido()
        );
    }

    @Test
    void deveSalvarPedidoPendente() {

        pedido.setEstadoPedido(EstadoPedido.PENDENTE);

        Pedido salvo = salvarPedido();

        assertEquals(
            EstadoPedido.PENDENTE,
            buscarPedido(salvo.getId()).getEstadoPedido()
        );
    }

    @Test
    void deveSalvarPedidoCancelado() {

        pedido.setEstadoPedido(EstadoPedido.CANCELADO);

        Pedido salvo = salvarPedido();

        assertEquals(
            EstadoPedido.CANCELADO,
            buscarPedido(salvo.getId()).getEstadoPedido()
        );
    }

    @Test
    void deveAceitarEstadoNuloNaValidacaoAtual() {

        pedido.setEstadoPedido(null);

        Pedido salvo = salvarPedido();

        assertNull(
            buscarPedido(salvo.getId()).getEstadoPedido()
        );
    }

    @Test
    void devePersistirEstadoComoString() {

        Pedido salvo = salvarPedido();

        Object estado = entityManager
            .createNativeQuery(
                "SELECT estado_pedido FROM pedido WHERE id = :id"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals("PENDENTE", estado.toString());
    }

    // TESTES DE RELACIONAMENTOS

    @Test
    void devePersistirRelacionamentoComCliente() {

        Pedido salvo = salvarPedido();

        Pedido encontrado = buscarPedido(salvo.getId());

        assertNotNull(encontrado.getCliente());

        assertEquals(
            cliente.getId(),
            encontrado.getCliente().getId()
        );
    }

    @Test
    void devePersistirRelacionamentoComPagamento() {

        Pedido salvo = salvarPedido();

        Pedido encontrado = buscarPedido(salvo.getId());

        assertNotNull(encontrado.getPagamento());

        assertEquals(
            pagamento.getId(),
            encontrado.getPagamento().getId()
        );
    }

    @Test
    void deveRejeitarPedidoSemCliente() {

        pedido.setCliente(null);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(pedido)
        );
    }

    @Test
    void deveAceitarPedidoSemPagamentoNaValidacaoAtual() {

        pedido.setPagamento(null);

        Pedido salvo = salvarPedido();

        assertNull(
            buscarPedido(salvo.getId()).getPagamento()
        );
    }

    @Test
    void deveAcessarDadosDoClienteAtravesDoPedido() {

        Pedido salvo = salvarPedido();

        Cliente encontrado =
            buscarPedido(salvo.getId()).getCliente();

        assertEquals("Cliente Teste", encontrado.getNome());
        assertEquals("12345678000195", encontrado.getCnpj());
        assertEquals(5000.00, encontrado.getLimite());
    }

    @Test
    void deveAcessarDadosDoPagamentoAtravesDoPedido() {

        Pedido salvo = salvarPedido();

        Pagamento encontrado =
            buscarPedido(salvo.getId()).getPagamento();

        assertEquals(
            EstadoPagamento.PENDENTE,
            encontrado.getEstadoPagamento()
        );

        assertEquals(
            FormaPagamento.PIX,
            encontrado.getFormaPagamento()
        );
    }

    @Test
    void devePermitirMultiplosPedidosParaMesmoCliente() {

        salvarPedido();

        Pagamento novoPagamento = new Pagamento();

        novoPagamento.setEstadoPagamento(
            EstadoPagamento.PENDENTE
        );

        novoPagamento.setFormaPagamento(
            FormaPagamento.DINHEIRO
        );

        novoPagamento =
            pagamentoRepository.saveAndFlush(novoPagamento);

        Pedido segundoPedido = new Pedido();

        segundoPedido.setDataEmissao(LocalDate.now());
        segundoPedido.setDataVencimento(
            LocalDate.now().plusDays(60)
        );

        segundoPedido.setEstadoPedido(EstadoPedido.PENDENTE);
        segundoPedido.setCliente(cliente);
        segundoPedido.setPagamento(novoPagamento);

        repository.saveAndFlush(segundoPedido);

        entityManager.clear();

        List<Pedido> pedidos = repository.findAll();

        assertEquals(2, pedidos.size());

        assertTrue(
            pedidos.stream().allMatch(
                p -> p.getCliente().getId().equals(cliente.getId())
            )
        );
    }

    @Test
    void deveRejeitarMesmoPagamentoEmDoisPedidos() {

        salvarPedido();

        Pedido segundoPedido = new Pedido();

        segundoPedido.setDataEmissao(LocalDate.now());
        segundoPedido.setDataVencimento(
            LocalDate.now().plusDays(60)
        );

        segundoPedido.setEstadoPedido(EstadoPedido.PENDENTE);
        segundoPedido.setCliente(cliente);
        segundoPedido.setPagamento(pagamento);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(segundoPedido)
        );
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarPedidoPorId() {

        Pedido salvo = salvarPedido();

        Pedido encontrado = buscarPedido(salvo.getId());

        assertEquals(salvo.getId(), encontrado.getId());
    }

    @Test
    void deveRetornarOptionalVazioQuandoIdNaoExiste() {

        assertTrue(
            repository.findById(Long.MAX_VALUE).isEmpty()
        );
    }

    @Test
    void deveRetornarTrueQuandoPedidoExiste() {

        Pedido salvo = salvarPedido();

        assertTrue(
            repository.existsById(salvo.getId())
        );
    }

    @Test
    void deveRetornarFalseQuandoPedidoNaoExiste() {

        assertFalse(
            repository.existsById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarPedidoCadastrado() {

        salvarPedido();

        List<Pedido> pedidos = repository.findAll();

        assertEquals(1, pedidos.size());

        assertEquals(
            EstadoPedido.PENDENTE,
            pedidos.get(0).getEstadoPedido()
        );
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistemPedidos() {

        assertTrue(repository.findAll().isEmpty());
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarPedidoParaAprovado() {

        Pedido salvo = salvarPedido();

        salvo.setEstadoPedido(EstadoPedido.APROVADO);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        assertEquals(
            EstadoPedido.APROVADO,
            buscarPedido(salvo.getId()).getEstadoPedido()
        );
    }

    @Test
    void deveAtualizarPedidoParaCancelado() {

        Pedido salvo = salvarPedido();

        salvo.setEstadoPedido(EstadoPedido.CANCELADO);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        assertEquals(
            EstadoPedido.CANCELADO,
            buscarPedido(salvo.getId()).getEstadoPedido()
        );
    }

    @Test
    void deveAtualizarDataVencimento() {

        Pedido salvo = salvarPedido();

        LocalDate novaData =
            LocalDate.now().plusDays(90);

        salvo.setDataVencimento(novaData);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        assertEquals(
            novaData,
            buscarPedido(salvo.getId()).getDataVencimento()
        );
    }

    @Test
    void deveRejeitarAtualizacaoParaVencimentoPassado() {

        Pedido salvo = salvarPedido();

        salvo.setDataVencimento(
            LocalDate.now().minusDays(10)
        );

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(salvo)
        );
    }

    @Test
    void deveAtualizarClienteDoPedido() {

        Pedido salvo = salvarPedido();

        Cliente novoCliente = new Cliente();

        novoCliente.setNome("Novo Cliente");
        novoCliente.setCnpj("98765432000199");
        novoCliente.setEmail("novo@email.com");
        novoCliente.setTelefone("48988888888");
        novoCliente.setLimite(10000.00);
        novoCliente.setCategoria(CategoriaCliente.VIP);

        novoCliente =
            clienteRepository.saveAndFlush(novoCliente);

        salvo.setCliente(novoCliente);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        assertEquals(
            "Novo Cliente",
            buscarPedido(salvo.getId()).getCliente().getNome()
        );
    }

    @Test
    void deveAtualizarPagamentoDoPedido() {

        Pedido salvo = salvarPedido();

        Pagamento novoPagamento = new Pagamento();

        novoPagamento.setEstadoPagamento(EstadoPagamento.PAGO);
        novoPagamento.setFormaPagamento(FormaPagamento.DINHEIRO);

        novoPagamento =
            pagamentoRepository.saveAndFlush(novoPagamento);

        salvo.setPagamento(novoPagamento);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Pedido atualizado = buscarPedido(salvo.getId());

        assertEquals(
            novoPagamento.getId(),
            atualizado.getPagamento().getId()
        );

        assertEquals(
            FormaPagamento.DINHEIRO,
            atualizado.getPagamento().getFormaPagamento()
        );
    }

    @Test
    void devePreservarIdAoAtualizarPedido() {

        Pedido salvo = salvarPedido();

        Long idOriginal = salvo.getId();

        salvo.setEstadoPedido(EstadoPedido.APROVADO);

        Pedido atualizado = repository.saveAndFlush(salvo);

        assertEquals(idOriginal, atualizado.getId());
    }

    @Test
    void devePreservarDataEmissaoAoAtualizarEstado() {

        Pedido salvo = salvarPedido();

        LocalDate dataOriginal = salvo.getDataEmissao();

        salvo.setEstadoPedido(EstadoPedido.APROVADO);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        assertEquals(
            dataOriginal,
            buscarPedido(salvo.getId()).getDataEmissao()
        );
    }

    @Test
    void devePreservarRelacionamentosAoAtualizarEstado() {

        Pedido salvo = salvarPedido();

        salvo.setEstadoPedido(EstadoPedido.APROVADO);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Pedido atualizado = buscarPedido(salvo.getId());

        assertEquals(
            cliente.getId(),
            atualizado.getCliente().getId()
        );

        assertEquals(
            pagamento.getId(),
            atualizado.getPagamento().getId()
        );
    }

    // TESTES DE SOFT DELETE

    @Test
    void deveExcluirPedidoLogicamente() {

        Pedido salvo = salvarPedido();

        excluirPedido(salvo.getId());

        assertTrue(
            repository.findById(salvo.getId()).isEmpty()
        );
    }

    @Test
    void naoDeveEncontrarPedidoExcluido() {

        Pedido salvo = salvarPedido();

        excluirPedido(salvo.getId());

        assertFalse(
            repository.existsById(salvo.getId())
        );
    }

    @Test
    void naoDeveListarPedidoExcluido() {

        Pedido salvo = salvarPedido();

        excluirPedido(salvo.getId());

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveManterRegistroFisicoAposSoftDelete() {

        Pedido salvo = salvarPedido();

        excluirPedido(salvo.getId());

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM pedido " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void devePreservarClienteAoExcluirPedido() {

        Pedido salvo = salvarPedido();

        excluirPedido(salvo.getId());

        assertTrue(
            clienteRepository.existsById(cliente.getId())
        );
    }

    @Test
    void devePreservarPagamentoAoExcluirPedido() {

        Pedido salvo = salvarPedido();

        excluirPedido(salvo.getId());

        assertTrue(
            pagamentoRepository.existsById(pagamento.getId())
        );
    }

    // TESTES DE CONTAGEM

    @Test
    void deveContarPedidosCadastrados() {

        salvarPedido();

        assertEquals(1L, repository.count());
    }

    @Test
    void naoDeveContarPedidoExcluido() {

        Pedido salvo = salvarPedido();

        excluirPedido(salvo.getId());

        assertEquals(0L, repository.count());
    }
}