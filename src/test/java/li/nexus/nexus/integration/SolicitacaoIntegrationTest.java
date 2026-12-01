
package li.nexus.nexus.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import li.nexus.nexus.dto.SolicitacaoGetDTO;
import li.nexus.nexus.dto.SolicitacaoPostDTO;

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

import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;
import li.nexus.nexus.exception.SolicitacaoNaoEncontradaException;

import li.nexus.nexus.mapper.ClienteMapperImpl;
import li.nexus.nexus.mapper.GerenteMapperImpl;
import li.nexus.nexus.mapper.PagamentoMapperImpl;
import li.nexus.nexus.mapper.PedidoMapperImpl;
import li.nexus.nexus.mapper.SolicitacaoMapperImpl;

import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.repository.GerenteRepository;
import li.nexus.nexus.repository.PagamentoRepository;
import li.nexus.nexus.repository.PedidoRepository;
import li.nexus.nexus.repository.SolicitacaoRepository;

import li.nexus.nexus.service.SolicitacaoService;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
@Import({
    SolicitacaoService.class,
    SolicitacaoMapperImpl.class,
    ClienteMapperImpl.class,
    GerenteMapperImpl.class,
    PedidoMapperImpl.class,
    PagamentoMapperImpl.class
})
class SolicitacaoIntegrationTest {

    @Autowired
    private SolicitacaoService service;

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

    private SolicitacaoPostDTO dto;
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
        gerente.setCpf("12345678909");
        gerente.setEmail("gerente@email.com");
        gerente.setTelefone("48988888888");
        gerente.setRole(UserRole.GERENTE);
        gerente.setSenhaHash("hash-de-teste");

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

        dto = new SolicitacaoPostDTO();

        dto.setClienteNome(cliente.getNome());
        dto.setGerenteNome(gerente.getNome());
        dto.setPedidoId(pedido.getId());
        dto.setDesconto(5);
        dto.setJustificativa("Desconto comercial");
        dto.setEstadoSolicitacao(EstadoSolicitacao.PENDENTE);
    }

    private void sincronizarBanco() {

        repository.flush();
        entityManager.clear();
    }

    private Long cadastrarSolicitacao() {

        service.saveSolicitacao(dto);

        sincronizarBanco();

        return repository.findAll().get(0).getId();
    }

    private Solicitacao buscarSolicitacao(Long id) {

        return repository.findById(id).orElseThrow();
    }

    private Cliente cadastrarSegundoCliente() {

        Cliente segundo = new Cliente();

        segundo.setNome("Segundo Cliente");
        segundo.setCnpj("98765432000199");
        segundo.setEmail("segundo@email.com");
        segundo.setTelefone("48977777777");
        segundo.setLimite(10000.00);
        segundo.setCategoria(CategoriaCliente.VIP);

        return clienteRepository.saveAndFlush(segundo);
    }

    private Gerente cadastrarSegundoGerente() {

        Gerente segundo = new Gerente();

        segundo.setNome("Segundo Gerente");
        segundo.setCpf("98765432100");
        segundo.setEmail("segundo.gerente@email.com");
        segundo.setTelefone("48966666666");
        segundo.setRole(UserRole.GERENTE);
        segundo.setSenhaHash("segundo-hash-de-teste");

        return gerenteRepository.saveAndFlush(segundo);
    }

    private Pedido cadastrarSegundoPedido() {

        Pagamento pagamento = new Pagamento();

        pagamento.setEstadoPagamento(EstadoPagamento.PENDENTE);
        pagamento.setFormaPagamento(FormaPagamento.DINHEIRO);

        pagamento = pagamentoRepository.saveAndFlush(pagamento);

        Pedido segundo = new Pedido();

        segundo.setDataEmissao(LocalDate.now());
        segundo.setDataVencimento(LocalDate.now().plusDays(60));
        segundo.setEstadoPedido(EstadoPedido.PENDENTE);

        segundo.setCliente(
            clienteRepository.findById(cliente.getId()).orElseThrow()
        );

        segundo.setPagamento(pagamento);

        return pedidoRepository.saveAndFlush(segundo);
    }

    // TESTES DE CADASTRO

    @Test
    void deveCadastrarSolicitacaoComSucesso() {

        SolicitacaoGetDTO resultado =
            service.saveSolicitacao(dto);

        sincronizarBanco();

        assertNotNull(resultado);
        assertEquals(1L, repository.count());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        Long id = cadastrarSolicitacao();

        assertNotNull(id);
        assertTrue(repository.existsById(id));
    }

    @Test
    void devePersistirTodosOsDadosDaSolicitacao() {

        Long id = cadastrarSolicitacao();

        Solicitacao solicitacao = buscarSolicitacao(id);

        assertEquals(5, solicitacao.getDesconto());

        assertEquals(
            dto.getJustificativa(),
            solicitacao.getJustificativa()
        );

        assertEquals(
            dto.getEstadoSolicitacao(),
            solicitacao.getEstadoSolicitacao()
        );

        assertEquals(
            cliente.getId(),
            solicitacao.getCliente().getId()
        );

        assertEquals(
            gerente.getId(),
            solicitacao.getGerente().getId()
        );

        assertEquals(
            pedido.getId(),
            solicitacao.getPedido().getId()
        );
    }

    @Test
    void deveRetornarTodosOsDadosNoDTO() {

        SolicitacaoGetDTO resultado =
            service.saveSolicitacao(dto);

        sincronizarBanco();

        assertEquals(
            dto.getClienteNome(),
            resultado.getClienteNome()
        );

        assertEquals(
            dto.getGerenteNome(),
            resultado.getGerenteNome()
        );

        assertEquals(
            dto.getPedidoId(),
            resultado.getPedidoId()
        );

        assertEquals(5, resultado.getDesconto());

        assertEquals(
            dto.getJustificativa(),
            resultado.getJustificativa()
        );

        assertEquals(
            dto.getEstadoSolicitacao(),
            resultado.getEstadoSolicitacao()
        );

        assertNull(resultado.getDataDecisao());
    }

    @Test
    void deveRejeitarClienteInexistente() {

        dto.setClienteNome("Cliente Inexistente");

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.saveSolicitacao(dto)
        );
    }

    @Test
    void deveRejeitarGerenteInexistente() {

        dto.setGerenteNome("Gerente Inexistente");

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.saveSolicitacao(dto)
        );
    }

    @Test
    void deveRejeitarPedidoInexistente() {

        dto.setPedidoId(Long.MAX_VALUE);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.saveSolicitacao(dto)
        );
    }

    // TESTES DE DESCONTO

    @Test
    void deveCadastrarDescontoDe5PorCento() {

        dto.setDesconto(5);

        Long id = cadastrarSolicitacao();

        assertEquals(
            5,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void deveCadastrarDescontoDe10PorCento() {

        dto.setDesconto(10);

        Long id = cadastrarSolicitacao();

        assertEquals(
            10,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void deveAceitarDescontoZeroNaImplementacaoAtual() {

        dto.setDesconto(0);

        Long id = cadastrarSolicitacao();

        assertEquals(
            0,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void deveAceitarDescontoNegativoNaImplementacaoAtual() {

        dto.setDesconto(-5);

        Long id = cadastrarSolicitacao();

        assertEquals(
            -5,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void deveAceitarDescontoAcimaDe10NaChamadaDiretaDoService() {

        dto.setDesconto(15);

        Long id = cadastrarSolicitacao();

        assertEquals(
            15,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void deveAceitarDescontoDe7PorCentoNaImplementacaoAtual() {

        dto.setDesconto(7);

        Long id = cadastrarSolicitacao();

        assertEquals(
            7,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void deveConverterDescontoNuloParaZeroNaImplementacaoAtual() {

        dto.setDesconto(null);

        Long id = cadastrarSolicitacao();

        assertEquals(
            0,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void devePermitirDescontoDe10ParaClienteVipNaImplementacaoAtual() {

        cliente.setCategoria(CategoriaCliente.VIP);

        clienteRepository.saveAndFlush(cliente);

        dto.setDesconto(10);

        Long id = cadastrarSolicitacao();

        Solicitacao solicitacao = buscarSolicitacao(id);

        assertEquals(10, solicitacao.getDesconto());

        assertEquals(
            CategoriaCliente.VIP,
            solicitacao.getCliente().getCategoria()
        );
    }

    @Test
    void devePermitirMultiplasSolicitacoesParaMesmoPedido() {

        dto.setDesconto(10);

        cadastrarSolicitacao();

        service.saveSolicitacao(dto);

        sincronizarBanco();

        List<Solicitacao> solicitacoes = repository.findAll();

        assertEquals(2, solicitacoes.size());

        assertTrue(
            solicitacoes.stream().allMatch(
                s -> s.getPedido().getId().equals(pedido.getId())
            )
        );

        assertEquals(
            20,
            solicitacoes.stream()
                .mapToInt(Solicitacao::getDesconto)
                .sum()
        );
    }

    // TESTES DE JUSTIFICATIVA

    @Test
    void deveCadastrarJustificativaValida() {

        Long id = cadastrarSolicitacao();

        assertEquals(
            "Desconto comercial",
            buscarSolicitacao(id).getJustificativa()
        );
    }

    @Test
    void deveAceitarJustificativaCom500Caracteres() {

        dto.setJustificativa("A".repeat(500));

        Long id = cadastrarSolicitacao();

        assertEquals(
            500,
            buscarSolicitacao(id).getJustificativa().length()
        );
    }

    @Test
    void deveRejeitarJustificativaComMaisDe500Caracteres() {

        dto.setJustificativa("A".repeat(501));

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarSolicitacao()
        );
    }

    @Test
    void deveAceitarJustificativaNulaNaImplementacaoAtual() {

        dto.setJustificativa(null);

        Long id = cadastrarSolicitacao();

        assertNull(
            buscarSolicitacao(id).getJustificativa()
        );
    }

    @Test
    void deveAceitarJustificativaVaziaNaImplementacaoAtual() {

        dto.setJustificativa("");

        Long id = cadastrarSolicitacao();

        assertEquals(
            "",
            buscarSolicitacao(id).getJustificativa()
        );
    }

    // TESTES DOS ESTADOS

    @Test
    void deveCadastrarSolicitacaoPendente() {

        dto.setEstadoSolicitacao(EstadoSolicitacao.PENDENTE);

        Long id = cadastrarSolicitacao();

        assertEquals(
            EstadoSolicitacao.PENDENTE,
            buscarSolicitacao(id).getEstadoSolicitacao()
        );
    }

    @Test
    void deveCadastrarSolicitacaoAprovada() {

        dto.setEstadoSolicitacao(EstadoSolicitacao.APROVADA);

        Long id = cadastrarSolicitacao();

        assertEquals(
            EstadoSolicitacao.APROVADA,
            buscarSolicitacao(id).getEstadoSolicitacao()
        );
    }

    @Test
    void deveCadastrarSolicitacaoCancelada() {

        dto.setEstadoSolicitacao(EstadoSolicitacao.CANCELADA);

        Long id = cadastrarSolicitacao();

        assertEquals(
            EstadoSolicitacao.CANCELADA,
            buscarSolicitacao(id).getEstadoSolicitacao()
        );
    }

    @Test
    void deveAceitarEstadoNuloNaImplementacaoAtual() {

        dto.setEstadoSolicitacao(null);

        Long id = cadastrarSolicitacao();

        assertNull(
            buscarSolicitacao(id).getEstadoSolicitacao()
        );
    }

    // TESTES DE DATAS

    @Test
    void devePreencherDataSolicitacaoAutomaticamente() {

        LocalDateTime antes = LocalDateTime.now().minusSeconds(1);

        Long id = cadastrarSolicitacao();

        LocalDateTime data =
            buscarSolicitacao(id).getDataSolicitacao();

        assertNotNull(data);
        assertFalse(data.isBefore(antes));

        assertFalse(
            data.isAfter(LocalDateTime.now().plusSeconds(1))
        );
    }

    @Test
    void deveCadastrarComDataDecisaoNula() {

        Long id = cadastrarSolicitacao();

        assertNull(
            buscarSolicitacao(id).getDataDecisao()
        );
    }

    @Test
    void deveIgnorarDataDecisaoInformadaNoCadastro() {

        dto.setDataDecisao(LocalDateTime.now());

        Long id = cadastrarSolicitacao();

        assertNull(
            buscarSolicitacao(id).getDataDecisao()
        );
    }

    // TESTES DE RELACIONAMENTOS

    @Test
    void deveVincularClienteCorreto() {

        Long id = cadastrarSolicitacao();

        assertEquals(
            cliente.getId(),
            buscarSolicitacao(id).getCliente().getId()
        );
    }

    @Test
    void deveVincularGerenteCorreto() {

        Long id = cadastrarSolicitacao();

        assertEquals(
            gerente.getId(),
            buscarSolicitacao(id).getGerente().getId()
        );
    }

    @Test
    void deveVincularPedidoCorreto() {

        Long id = cadastrarSolicitacao();

        assertEquals(
            pedido.getId(),
            buscarSolicitacao(id).getPedido().getId()
        );
    }

    @Test
    void devePermitirClienteDiferenteDoClienteDoPedidoNaImplementacaoAtual() {

        Cliente segundo = cadastrarSegundoCliente();

        dto.setClienteNome(segundo.getNome());

        Long id = cadastrarSolicitacao();

        Solicitacao solicitacao = buscarSolicitacao(id);

        assertEquals(
            segundo.getId(),
            solicitacao.getCliente().getId()
        );

        assertNotEquals(
            solicitacao.getCliente().getId(),
            solicitacao.getPedido().getCliente().getId()
        );
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarSolicitacaoPorId() {

        Long id = cadastrarSolicitacao();

        SolicitacaoGetDTO resultado =
            service.getSolicitacaoById(id);

        assertNotNull(resultado);
        assertEquals(5, resultado.getDesconto());

        assertEquals(
            cliente.getNome(),
            resultado.getClienteNome()
        );

        assertEquals(
            gerente.getNome(),
            resultado.getGerenteNome()
        );

        assertEquals(
            pedido.getId(),
            resultado.getPedidoId()
        );
    }

    @Test
    void deveLancarExceptionQuandoSolicitacaoNaoExiste() {

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> service.getSolicitacaoById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarSolicitacaoCadastrada() {

        cadastrarSolicitacao();

        List<SolicitacaoGetDTO> solicitacoes =
            service.getSolicitacaos();

        assertEquals(1, solicitacoes.size());
        assertEquals(5, solicitacoes.get(0).getDesconto());
    }

    @Test
    void deveListarMultiplasSolicitacoes() {

        cadastrarSolicitacao();

        dto.setDesconto(10);
        dto.setJustificativa("Segundo desconto");

        service.saveSolicitacao(dto);

        sincronizarBanco();

        List<SolicitacaoGetDTO> solicitacoes =
            service.getSolicitacaos();

        assertEquals(2, solicitacoes.size());

        assertTrue(
            solicitacoes.stream().anyMatch(
                s -> s.getDesconto() == 5
            )
        );

        assertTrue(
            solicitacoes.stream().anyMatch(
                s -> s.getDesconto() == 10
            )
        );
    }

    @Test
    void deveLancarExceptionQuandoListaEstiverVazia() {

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getSolicitacaos()
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarDesconto() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(10);

        SolicitacaoGetDTO resultado =
            service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(10, resultado.getDesconto());

        assertEquals(
            10,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void deveAtualizarJustificativa() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setJustificativa("Justificativa atualizada");

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            "Justificativa atualizada",
            buscarSolicitacao(id).getJustificativa()
        );
    }

    @Test
    void deveAtualizarEstadoParaAprovada() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoSolicitacao.APROVADA,
            buscarSolicitacao(id).getEstadoSolicitacao()
        );
    }

    @Test
    void deveAtualizarEstadoParaCancelada() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setEstadoSolicitacao(
            EstadoSolicitacao.CANCELADA
        );

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoSolicitacao.CANCELADA,
            buscarSolicitacao(id).getEstadoSolicitacao()
        );
    }

    @Test
    void deveAtualizarDataDecisao() {

        Long id = cadastrarSolicitacao();

        LocalDateTime data =
            LocalDateTime.now().withNano(0);

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDataDecisao(data);

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            data,
            buscarSolicitacao(id).getDataDecisao()
        );
    }

    @Test
    void deveAtualizarClienteDaSolicitacao() {

        Long id = cadastrarSolicitacao();

        Cliente segundo = cadastrarSegundoCliente();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setClienteNome(segundo.getNome());

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            segundo.getId(),
            buscarSolicitacao(id).getCliente().getId()
        );
    }

    @Test
    void deveAtualizarGerenteDaSolicitacao() {

        Long id = cadastrarSolicitacao();

        Gerente segundo = cadastrarSegundoGerente();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setGerenteNome(segundo.getNome());

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            segundo.getId(),
            buscarSolicitacao(id).getGerente().getId()
        );
    }

    @Test
    void deveAtualizarPedidoDaSolicitacao() {

        Long id = cadastrarSolicitacao();

        Pedido segundo = cadastrarSegundoPedido();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setPedidoId(segundo.getId());

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            segundo.getId(),
            buscarSolicitacao(id).getPedido().getId()
        );
    }

    @Test
    void devePreservarIdAoAtualizarSolicitacao() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(10);

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(id, buscarSolicitacao(id).getId());
        assertEquals(1L, repository.count());
    }

    @Test
    void devePreservarDataSolicitacaoAoAtualizar() {

        Long id = cadastrarSolicitacao();

        LocalDateTime dataOriginal =
            buscarSolicitacao(id).getDataSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(10);

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            dataOriginal,
            buscarSolicitacao(id).getDataSolicitacao()
        );
    }

    @Test
    void devePreservarRelacionamentosAoAtualizarDesconto() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(10);

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        Solicitacao solicitacao = buscarSolicitacao(id);

        assertEquals(
            cliente.getId(),
            solicitacao.getCliente().getId()
        );

        assertEquals(
            gerente.getId(),
            solicitacao.getGerente().getId()
        );

        assertEquals(
            pedido.getId(),
            solicitacao.getPedido().getId()
        );
    }

    @Test
    void deveIgnorarTodosOsCamposNulosNaAtualizacao() {

        Long id = cadastrarSolicitacao();

        service.patchSolicitacao(
            id,
            new SolicitacaoPostDTO()
        );

        sincronizarBanco();

        Solicitacao solicitacao = buscarSolicitacao(id);

        assertEquals(5, solicitacao.getDesconto());

        assertEquals(
            dto.getJustificativa(),
            solicitacao.getJustificativa()
        );

        assertEquals(
            dto.getEstadoSolicitacao(),
            solicitacao.getEstadoSolicitacao()
        );

        assertEquals(
            cliente.getId(),
            solicitacao.getCliente().getId()
        );

        assertEquals(
            gerente.getId(),
            solicitacao.getGerente().getId()
        );

        assertEquals(
            pedido.getId(),
            solicitacao.getPedido().getId()
        );
    }

    @Test
    void deveRejeitarAtualizacaoComClienteInexistente() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setClienteNome("Cliente Inexistente");

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.patchSolicitacao(id, atualizacao)
        );
    }

    @Test
    void deveRejeitarAtualizacaoComGerenteInexistente() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setGerenteNome("Gerente Inexistente");

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.patchSolicitacao(id, atualizacao)
        );
    }

    @Test
    void deveRejeitarAtualizacaoComPedidoInexistente() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setPedidoId(Long.MAX_VALUE);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.patchSolicitacao(id, atualizacao)
        );
    }

    @Test
    void deveRejeitarAtualizacaoComJustificativaMuitoLonga() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setJustificativa("A".repeat(501));

        assertThrows(
            ConstraintViolationException.class,
            () -> {
                service.patchSolicitacao(id, atualizacao);
                repository.flush();
            }
        );
    }

    @Test
    void deveAceitarAtualizacaoComDescontoAcimaDe10NaImplementacaoAtual() {

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(20);

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            20,
            buscarSolicitacao(id).getDesconto()
        );
    }

    @Test
    void devePermitirReativarSolicitacaoCanceladaNaImplementacaoAtual() {

        dto.setEstadoSolicitacao(EstadoSolicitacao.CANCELADA);

        Long id = cadastrarSolicitacao();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            EstadoSolicitacao.APROVADA,
            buscarSolicitacao(id).getEstadoSolicitacao()
        );
    }

    @Test
    void deveLancarExceptionAoAtualizarSolicitacaoInexistente() {

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(10);

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> service.patchSolicitacao(
                Long.MAX_VALUE,
                atualizacao
            )
        );
    }

    // TESTES DE EXCLUSAO

    @Test
    void deveExcluirSolicitacaoComSucesso() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        assertFalse(repository.existsById(id));
    }

    @Test
    void deveManterRegistroFisicoAposExclusao() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM solicitacao " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", id)
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void devePreservarClienteAoExcluirSolicitacao() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        assertTrue(
            clienteRepository.existsById(cliente.getId())
        );
    }

    @Test
    void devePreservarGerenteAoExcluirSolicitacao() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        assertTrue(
            gerenteRepository.existsById(gerente.getId())
        );
    }

    @Test
    void devePreservarPedidoAoExcluirSolicitacao() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        assertTrue(
            pedidoRepository.existsById(pedido.getId())
        );
    }

    @Test
    void naoDeveBuscarSolicitacaoExcluida() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> service.getSolicitacaoById(id)
        );
    }

    @Test
    void naoDeveListarSolicitacaoExcluida() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getSolicitacaos()
        );
    }

    @Test
    void naoDeveAtualizarSolicitacaoExcluida() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(10);

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> service.patchSolicitacao(id, atualizacao)
        );
    }

    @Test
    void deveLancarExceptionAoExcluirSolicitacaoInexistente() {

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> service.deleteSolicitacaoById(Long.MAX_VALUE)
        );
    }

    @Test
    void naoDeveExcluirMesmaSolicitacaoDuasVezes() {

        Long id = cadastrarSolicitacao();

        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        assertThrows(
            SolicitacaoNaoEncontradaException.class,
            () -> service.deleteSolicitacaoById(id)
        );
    }

    // TESTE DO FLUXO COMPLETO

    @Test
    void deveExecutarFluxoCompletoDaSolicitacao() {

        // Cadastro
        Long id = cadastrarSolicitacao();

        assertNotNull(id);

        // Busca
        SolicitacaoGetDTO encontrada =
            service.getSolicitacaoById(id);

        assertEquals(5, encontrada.getDesconto());

        assertEquals(
            EstadoSolicitacao.PENDENTE,
            encontrada.getEstadoSolicitacao()
        );

        // Atualizacao
        LocalDateTime dataDecisao =
            LocalDateTime.now().withNano(0);

        SolicitacaoPostDTO atualizacao =
            new SolicitacaoPostDTO();

        atualizacao.setDesconto(10);

        atualizacao.setEstadoSolicitacao(
            EstadoSolicitacao.APROVADA
        );

        atualizacao.setDataDecisao(dataDecisao);

        service.patchSolicitacao(id, atualizacao);

        sincronizarBanco();

        // Verificacao da atualizacao
        SolicitacaoGetDTO atualizada =
            service.getSolicitacaoById(id);

        assertEquals(10, atualizada.getDesconto());

        assertEquals(
            EstadoSolicitacao.APROVADA,
            atualizada.getEstadoSolicitacao()
        );

        assertEquals(
            dataDecisao,
            atualizada.getDataDecisao()
        );

        // Listagem
        assertEquals(1, service.getSolicitacaos().size());

        // Exclusao
        service.deleteSolicitacaoById(id);

        sincronizarBanco();

        assertFalse(repository.existsById(id));
        assertEquals(0L, repository.count());

        // Preservacao dos relacionamentos
        assertTrue(
            clienteRepository.existsById(cliente.getId())
        );

        assertTrue(
            gerenteRepository.existsById(gerente.getId())
        );

        assertTrue(
            pedidoRepository.existsById(pedido.getId())
        );
    }
}
