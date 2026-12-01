
package li.nexus.nexus.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import li.nexus.nexus.dto.PedidoGetDTO;
import li.nexus.nexus.dto.PedidoPostDTO;

import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.entity.Pedido;

import li.nexus.nexus.enums.CategoriaCliente;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.EstadoPedido;
import li.nexus.nexus.enums.FormaPagamento;

import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.exception.PagamentoNaoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;

import li.nexus.nexus.mapper.ClienteMapperImpl;
import li.nexus.nexus.mapper.PagamentoMapperImpl;
import li.nexus.nexus.mapper.PedidoMapperImpl;

import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.repository.PagamentoRepository;
import li.nexus.nexus.repository.PedidoRepository;

import li.nexus.nexus.service.PedidoService;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
@Import({
    PedidoService.class,
    PedidoMapperImpl.class,
    ClienteMapperImpl.class,
    PagamentoMapperImpl.class
})
class PedidoIntegrationTest {

    @Autowired
    private PedidoService service;

    @Autowired
    private PedidoRepository repository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private EntityManager entityManager;

    private PedidoPostDTO dto;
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

        dto = new PedidoPostDTO();

        dto.setDataVencimento(LocalDate.now().plusDays(30));
        dto.setEstadoPedido(EstadoPedido.PENDENTE);
        dto.setClienteNome(cliente.getNome());
        dto.setPagamentoId(pagamento.getId());
    }

    private void sincronizarBanco() {

        repository.flush();
        entityManager.clear();
    }

    private Long cadastrarPedido() {

        service.savePedido(dto);

        sincronizarBanco();

        return repository.findAll().get(0).getId();
    }

    private Pedido buscarPedido(Long id) {

        return repository.findById(id).orElseThrow();
    }

    private Cliente cadastrarSegundoCliente() {

        Cliente segundo = new Cliente();

        segundo.setNome("Segundo Cliente");
        segundo.setCnpj("98765432000199");
        segundo.setEmail("segundo@email.com");
        segundo.setTelefone("48988888888");
        segundo.setLimite(10000.00);
        segundo.setCategoria(CategoriaCliente.VIP);

        return clienteRepository.saveAndFlush(segundo);
    }

    private Pagamento cadastrarSegundoPagamento() {

        Pagamento segundo = new Pagamento();

        segundo.setEstadoPagamento(EstadoPagamento.PAGO);
        segundo.setFormaPagamento(FormaPagamento.DINHEIRO);

        return pagamentoRepository.saveAndFlush(segundo);
    }

    // TESTES DE CADASTRO

    @Test
    void deveCadastrarPedidoComSucesso() {

        PedidoGetDTO resultado = service.savePedido(dto);

        sincronizarBanco();

        assertNotNull(resultado);
        assertEquals(1L, repository.count());
        assertEquals(cliente.getNome(), resultado.getClienteNome());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        Long id = cadastrarPedido();

        assertNotNull(id);
        assertTrue(repository.existsById(id));
    }

    @Test
    void devePersistirTodosOsDadosDoPedido() {

        Long id = cadastrarPedido();

        Pedido pedido = buscarPedido(id);

        assertEquals(
            dto.getDataVencimento(),
            pedido.getDataVencimento()
        );

        assertEquals(
            dto.getEstadoPedido(),
            pedido.getEstadoPedido()
        );

        assertEquals(
            cliente.getId(),
            pedido.getCliente().getId()
        );

        assertEquals(
            pagamento.getId(),
            pedido.getPagamento().getId()
        );
    }

    @Test
    void deveRetornarTodosOsDadosNoDTO() {

        PedidoGetDTO resultado = service.savePedido(dto);

        sincronizarBanco();

        assertEquals(
            dto.getDataVencimento(),
            resultado.getDataVencimento()
        );

        assertEquals(
            dto.getEstadoPedido(),
            resultado.getEstadoPedido()
        );

        assertEquals(
            dto.getClienteNome(),
            resultado.getClienteNome()
        );
    }

    @Test
    void deveRejeitarCadastroComClienteInexistente() {

        dto.setClienteNome("Cliente Inexistente");

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.savePedido(dto)
        );
    }

    @Test
    void deveRejeitarCadastroComPagamentoInexistente() {

        dto.setPagamentoId(Long.MAX_VALUE);

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> service.savePedido(dto)
        );
    }

    @Test
    void deveRejeitarDoisPedidosComMesmoPagamento() {

        cadastrarPedido();

        assertThrows(
            DataIntegrityViolationException.class,
            () -> {
                service.savePedido(dto);
                repository.flush();
            }
        );
    }

    // TESTES DAS DATAS

    @Test
    void deveCadastrarPedidoComVencimentoFuturo() {

        dto.setDataVencimento(
            LocalDate.now().plusDays(60)
        );

        Long id = cadastrarPedido();

        assertEquals(
            dto.getDataVencimento(),
            buscarPedido(id).getDataVencimento()
        );
    }

    @Test
    void deveCadastrarPedidoComVencimentoAmanha() {

        dto.setDataVencimento(
            LocalDate.now().plusDays(1)
        );

        Long id = cadastrarPedido();

        assertEquals(
            dto.getDataVencimento(),
            buscarPedido(id).getDataVencimento()
        );
    }

    @Test
    void deveRejeitarVencimentoNaDataAtual() {

        dto.setDataVencimento(LocalDate.now());

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarPedido()
        );
    }

    @Test
    void deveRejeitarVencimentoNoPassado() {

        dto.setDataVencimento(
            LocalDate.now().minusDays(1)
        );

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarPedido()
        );
    }

    @Test
    void deveAceitarVencimentoNuloNaImplementacaoAtual() {

        dto.setDataVencimento(null);

        Long id = cadastrarPedido();

        assertNull(
            buscarPedido(id).getDataVencimento()
        );
    }

    @Test
    void deveManterDataEmissaoNulaNaImplementacaoAtual() {

        Long id = cadastrarPedido();

        assertNull(
            buscarPedido(id).getDataEmissao()
        );
    }

    // TESTES DOS ESTADOS

    @Test
    void deveCadastrarPedidoPendente() {

        dto.setEstadoPedido(EstadoPedido.PENDENTE);

        Long id = cadastrarPedido();

        assertEquals(
            EstadoPedido.PENDENTE,
            buscarPedido(id).getEstadoPedido()
        );
    }

    @Test
    void deveCadastrarPedidoAprovado() {

        dto.setEstadoPedido(EstadoPedido.APROVADO);

        Long id = cadastrarPedido();

        assertEquals(
            EstadoPedido.APROVADO,
            buscarPedido(id).getEstadoPedido()
        );
    }

    @Test
    void deveCadastrarPedidoCancelado() {

        dto.setEstadoPedido(EstadoPedido.CANCELADO);

        Long id = cadastrarPedido();

        assertEquals(
            EstadoPedido.CANCELADO,
            buscarPedido(id).getEstadoPedido()
        );
    }

    @Test
    void deveAceitarEstadoNuloNaImplementacaoAtual() {

        dto.setEstadoPedido(null);

        Long id = cadastrarPedido();

        assertNull(
            buscarPedido(id).getEstadoPedido()
        );
    }

    @Test
    void devePermitirPedidoAprovadoComPagamentoPendente() {

        dto.setEstadoPedido(EstadoPedido.APROVADO);

        Long id = cadastrarPedido();

        Pedido pedido = buscarPedido(id);

        assertEquals(
            EstadoPedido.APROVADO,
            pedido.getEstadoPedido()
        );

        assertEquals(
            EstadoPagamento.PENDENTE,
            pedido.getPagamento().getEstadoPagamento()
        );
    }

    // TESTES DE RELACIONAMENTOS

    @Test
    void deveVincularPedidoAoClienteCorreto() {

        Long id = cadastrarPedido();

        Cliente encontrado = buscarPedido(id).getCliente();

        assertNotNull(encontrado);
        assertEquals(cliente.getId(), encontrado.getId());
        assertEquals(cliente.getNome(), encontrado.getNome());
    }

    @Test
    void deveVincularPedidoAoPagamentoCorreto() {

        Long id = cadastrarPedido();

        Pagamento encontrado =
            buscarPedido(id).getPagamento();

        assertNotNull(encontrado);
        assertEquals(pagamento.getId(), encontrado.getId());
        assertEquals(FormaPagamento.PIX, encontrado.getFormaPagamento());
    }

    @Test
    void devePermitirMultiplosPedidosParaMesmoCliente() {

        cadastrarPedido();

        Pagamento segundo = cadastrarSegundoPagamento();

        dto.setPagamentoId(segundo.getId());

        service.savePedido(dto);

        sincronizarBanco();

        List<Pedido> pedidos = repository.findAll();

        assertEquals(2, pedidos.size());

        assertTrue(
            pedidos.stream().allMatch(
                p -> p.getCliente().getId().equals(cliente.getId())
            )
        );
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarPedidoPorId() {

        Long id = cadastrarPedido();

        PedidoGetDTO resultado = service.getPedidoById(id);

        assertNotNull(resultado);

        assertEquals(
            cliente.getNome(),
            resultado.getClienteNome()
        );

        assertEquals(
            EstadoPedido.PENDENTE,
            resultado.getEstadoPedido()
        );
    }

    @Test
    void deveLancarExceptionQuandoPedidoNaoExiste() {

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.getPedidoById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarPedidoCadastrado() {

        cadastrarPedido();

        List<PedidoGetDTO> pedidos = service.getPedidos();

        assertEquals(1, pedidos.size());

        assertEquals(
            cliente.getNome(),
            pedidos.get(0).getClienteNome()
        );
    }

    @Test
    void deveListarMultiplosPedidos() {

        cadastrarPedido();

        Cliente segundoCliente = cadastrarSegundoCliente();

        Pagamento segundoPagamento =
            cadastrarSegundoPagamento();

        PedidoPostDTO segundo = new PedidoPostDTO();

        segundo.setClienteNome(segundoCliente.getNome());
        segundo.setPagamentoId(segundoPagamento.getId());
        segundo.setEstadoPedido(EstadoPedido.APROVADO);
        segundo.setDataVencimento(LocalDate.now().plusDays(60));

        service.savePedido(segundo);

        sincronizarBanco();

        List<PedidoGetDTO> pedidos = service.getPedidos();

        assertEquals(2, pedidos.size());

        assertTrue(
            pedidos.stream().anyMatch(
                p -> p.getClienteNome().equals(cliente.getNome())
            )
        );

        assertTrue(
            pedidos.stream().anyMatch(
                p -> p.getClienteNome().equals(segundoCliente.getNome())
            )
        );
    }

    @Test
    void deveLancarExceptionQuandoListaEstiverVazia() {

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getPedidos()
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarPedidoParaAprovado() {

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        PedidoGetDTO resultado =
            service.patchPedido(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoPedido.APROVADO,
            resultado.getEstadoPedido()
        );

        assertEquals(
            EstadoPedido.APROVADO,
            buscarPedido(id).getEstadoPedido()
        );
    }

    @Test
    void deveAtualizarPedidoParaCancelado() {

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.CANCELADO);

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoPedido.CANCELADO,
            buscarPedido(id).getEstadoPedido()
        );
    }

    @Test
    void deveAtualizarDataVencimento() {

        Long id = cadastrarPedido();

        LocalDate novaData = LocalDate.now().plusDays(90);

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setDataVencimento(novaData);

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            novaData,
            buscarPedido(id).getDataVencimento()
        );
    }

    @Test
    void deveAtualizarClienteDoPedido() {

        Long id = cadastrarPedido();

        Cliente segundo = cadastrarSegundoCliente();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setClienteNome(segundo.getNome());

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            segundo.getId(),
            buscarPedido(id).getCliente().getId()
        );
    }

    @Test
    void deveAtualizarPagamentoDoPedido() {

        Long id = cadastrarPedido();

        Pagamento segundo = cadastrarSegundoPagamento();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setPagamentoId(segundo.getId());

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            segundo.getId(),
            buscarPedido(id).getPagamento().getId()
        );
    }

    @Test
    void deveAtualizarTodosOsCampos() {

        Long id = cadastrarPedido();

        Cliente segundoCliente = cadastrarSegundoCliente();

        Pagamento segundoPagamento =
            cadastrarSegundoPagamento();

        LocalDate novaData = LocalDate.now().plusDays(60);

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setClienteNome(segundoCliente.getNome());
        atualizacao.setPagamentoId(segundoPagamento.getId());
        atualizacao.setDataVencimento(novaData);
        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        Pedido pedido = buscarPedido(id);

        assertEquals(
            segundoCliente.getId(),
            pedido.getCliente().getId()
        );

        assertEquals(
            segundoPagamento.getId(),
            pedido.getPagamento().getId()
        );

        assertEquals(novaData, pedido.getDataVencimento());

        assertEquals(
            EstadoPedido.APROVADO,
            pedido.getEstadoPedido()
        );
    }

    @Test
    void devePreservarIdAoAtualizarPedido() {

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        assertEquals(id, buscarPedido(id).getId());
        assertEquals(1L, repository.count());
    }

    @Test
    void devePreservarRelacionamentosAoAtualizarEstado() {

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        Pedido pedido = buscarPedido(id);

        assertEquals(
            cliente.getId(),
            pedido.getCliente().getId()
        );

        assertEquals(
            pagamento.getId(),
            pedido.getPagamento().getId()
        );
    }

    @Test
    void devePreservarDataAoAtualizarEstado() {

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            dto.getDataVencimento(),
            buscarPedido(id).getDataVencimento()
        );
    }

    @Test
    void deveIgnorarTodosOsCamposNulosNaAtualizacao() {

        Long id = cadastrarPedido();

        service.patchPedido(id, new PedidoPostDTO());

        sincronizarBanco();

        Pedido pedido = buscarPedido(id);

        assertEquals(
            dto.getEstadoPedido(),
            pedido.getEstadoPedido()
        );

        assertEquals(
            dto.getDataVencimento(),
            pedido.getDataVencimento()
        );

        assertEquals(
            cliente.getId(),
            pedido.getCliente().getId()
        );

        assertEquals(
            pagamento.getId(),
            pedido.getPagamento().getId()
        );
    }

    @Test
    void deveRejeitarAtualizacaoComDataPassada() {

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setDataVencimento(
            LocalDate.now().minusDays(1)
        );

        assertThrows(
            ConstraintViolationException.class,
            () -> {
                service.patchPedido(id, atualizacao);
                repository.flush();
            }
        );
    }

    @Test
    void deveRejeitarAtualizacaoComClienteInexistente() {

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setClienteNome("Cliente Inexistente");

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.patchPedido(id, atualizacao)
        );
    }

    @Test
    void deveRejeitarAtualizacaoComPagamentoInexistente() {

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setPagamentoId(Long.MAX_VALUE);

        assertThrows(
            PagamentoNaoEncontradoException.class,
            () -> service.patchPedido(id, atualizacao)
        );
    }

    @Test
    void deveLancarExceptionAoAtualizarPedidoInexistente() {

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.patchPedido(Long.MAX_VALUE, atualizacao)
        );
    }

    @Test
    void devePermitirReativarPedidoCanceladoNaImplementacaoAtual() {

        dto.setEstadoPedido(EstadoPedido.CANCELADO);

        Long id = cadastrarPedido();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoPedido.APROVADO,
            buscarPedido(id).getEstadoPedido()
        );
    }

    // TESTES DE EXCLUSAO

    @Test
    void deveExcluirPedidoComSucesso() {

        Long id = cadastrarPedido();

        service.deletePedidoById(id);

        sincronizarBanco();

        assertFalse(repository.existsById(id));
    }

    @Test
    void deveManterRegistroFisicoAposExclusao() {

        Long id = cadastrarPedido();

        service.deletePedidoById(id);

        sincronizarBanco();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM pedido " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", id)
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void devePreservarClienteAoExcluirPedido() {

        Long id = cadastrarPedido();

        service.deletePedidoById(id);

        sincronizarBanco();

        assertTrue(
            clienteRepository.existsById(cliente.getId())
        );
    }

    @Test
    void devePreservarPagamentoAoExcluirPedido() {

        Long id = cadastrarPedido();

        service.deletePedidoById(id);

        sincronizarBanco();

        assertTrue(
            pagamentoRepository.existsById(pagamento.getId())
        );
    }

    @Test
    void naoDeveBuscarPedidoExcluido() {

        Long id = cadastrarPedido();

        service.deletePedidoById(id);

        sincronizarBanco();

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.getPedidoById(id)
        );
    }

    @Test
    void naoDeveListarPedidoExcluido() {

        Long id = cadastrarPedido();

        service.deletePedidoById(id);

        sincronizarBanco();

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getPedidos()
        );
    }

    @Test
    void naoDeveAtualizarPedidoExcluido() {

        Long id = cadastrarPedido();

        service.deletePedidoById(id);

        sincronizarBanco();

        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.patchPedido(id, atualizacao)
        );
    }

    @Test
    void deveLancarExceptionAoExcluirPedidoInexistente() {

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.deletePedidoById(Long.MAX_VALUE)
        );
    }

    @Test
    void naoDeveExcluirMesmoPedidoDuasVezes() {

        Long id = cadastrarPedido();

        service.deletePedidoById(id);

        sincronizarBanco();

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.deletePedidoById(id)
        );
    }

    // TESTE DO FLUXO COMPLETO

    @Test
    void deveExecutarFluxoCompletoDoPedido() {

        // Cadastro
        Long id = cadastrarPedido();

        assertNotNull(id);

        // Busca
        PedidoGetDTO encontrado = service.getPedidoById(id);

        assertEquals(
            EstadoPedido.PENDENTE,
            encontrado.getEstadoPedido()
        );

        assertEquals(
            cliente.getNome(),
            encontrado.getClienteNome()
        );

        // Atualizacao
        PedidoPostDTO atualizacao = new PedidoPostDTO();

        atualizacao.setEstadoPedido(EstadoPedido.APROVADO);

        atualizacao.setDataVencimento(
            LocalDate.now().plusDays(60)
        );

        service.patchPedido(id, atualizacao);

        sincronizarBanco();

        // Verificacao da atualizacao
        PedidoGetDTO atualizado = service.getPedidoById(id);

        assertEquals(
            EstadoPedido.APROVADO,
            atualizado.getEstadoPedido()
        );

        assertEquals(
            atualizacao.getDataVencimento(),
            atualizado.getDataVencimento()
        );

        // Listagem
        assertEquals(1, service.getPedidos().size());

        // Exclusao
        service.deletePedidoById(id);

        sincronizarBanco();

        assertFalse(repository.existsById(id));
        assertEquals(0L, repository.count());

        // Preservacao dos relacionamentos
        assertTrue(
            clienteRepository.existsById(cliente.getId())
        );

        assertTrue(
            pagamentoRepository.existsById(pagamento.getId())
        );
    }
}
