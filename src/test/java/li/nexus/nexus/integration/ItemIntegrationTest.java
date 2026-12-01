
package li.nexus.nexus.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import li.nexus.nexus.dto.ItemGetDTO;
import li.nexus.nexus.dto.ItemPostDTO;

import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Item;
import li.nexus.nexus.entity.Material;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.entity.Pedido;

import li.nexus.nexus.enums.CategoriaCliente;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.EstadoPedido;
import li.nexus.nexus.enums.FormaPagamento;

import li.nexus.nexus.exception.ItemNaoEncontradoException;
import li.nexus.nexus.exception.MaterialNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;

import li.nexus.nexus.mapper.ItemMapperImpl;
import li.nexus.nexus.mapper.PedidoMapperImpl;
import li.nexus.nexus.mapper.MaterialMapperImpl;
import li.nexus.nexus.mapper.ClienteMapperImpl;
import li.nexus.nexus.mapper.PagamentoMapperImpl;

import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.repository.ItemRepository;
import li.nexus.nexus.repository.MaterialRepository;
import li.nexus.nexus.repository.PagamentoRepository;
import li.nexus.nexus.repository.PedidoRepository;

import li.nexus.nexus.service.ItemService;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
@Import({
    ItemService.class,
    ItemMapperImpl.class,
    PedidoMapperImpl.class,
    MaterialMapperImpl.class,
    ClienteMapperImpl.class,
    PagamentoMapperImpl.class
})
class ItemIntegrationTest {

    @Autowired
    private ItemService service;

    @Autowired
    private ItemRepository repository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private EntityManager entityManager;

    private ItemPostDTO dto;
    private Cliente cliente;
    private Pedido pedido;
    private Material material;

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

        material = new Material();

        material.setNome("Cimento Portland");
        material.setQuantidade(100);
        material.setValor(new BigDecimal("35.90"));
        material.setDescricao("Saco de cimento de 50 kg");

        material = materialRepository.saveAndFlush(material);

        dto = new ItemPostDTO();

        dto.setPedidoId(pedido.getId());
        dto.setNomeMaterial(material.getNome());
        dto.setQuantidade(5);
    }

    private void sincronizarBanco() {

        repository.flush();
        entityManager.clear();
    }

    private Long cadastrarItem() {

        service.saveItem(dto);

        sincronizarBanco();

        return repository.findAll().get(0).getId();
    }

    private Item buscarItem(Long id) {

        return repository.findById(id).orElseThrow();
    }

    private Material cadastrarSegundoMaterial() {

        Material segundo = new Material();

        segundo.setNome("Areia");
        segundo.setQuantidade(200);
        segundo.setValor(new BigDecimal("25.00"));
        segundo.setDescricao("Areia para construcao");

        return materialRepository.saveAndFlush(segundo);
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
    void deveCadastrarItemComSucesso() {

        ItemGetDTO resultado = service.saveItem(dto);

        sincronizarBanco();

        assertNotNull(resultado);
        assertEquals(1L, repository.count());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        Long id = cadastrarItem();

        assertNotNull(id);
        assertTrue(repository.existsById(id));
    }

    @Test
    void devePersistirTodosOsDadosDoItem() {

        Long id = cadastrarItem();

        Item item = buscarItem(id);

        assertEquals(dto.getQuantidade(), item.getQuantidade());

        assertEquals(
            pedido.getId(),
            item.getPedido().getId()
        );

        assertEquals(
            material.getId(),
            item.getMaterial().getId()
        );
    }

    @Test
    void deveRetornarTodosOsDadosNoDTO() {

        ItemGetDTO resultado = service.saveItem(dto);

        sincronizarBanco();

        assertEquals(
            dto.getPedidoId(),
            resultado.getPedidoId()
        );

        assertEquals(
            dto.getNomeMaterial(),
            resultado.getNomeMaterial()
        );

        assertEquals(
            dto.getQuantidade(),
            resultado.getQuantidade()
        );
    }

    @Test
    void deveRejeitarCadastroComPedidoInexistente() {

        dto.setPedidoId(Long.MAX_VALUE);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> service.saveItem(dto)
        );
    }

    @Test
    void deveRejeitarCadastroComMaterialInexistente() {

        dto.setNomeMaterial("Material Inexistente");

        assertThrows(
            MaterialNaoEncontradoException.class,
            () -> service.saveItem(dto)
        );
    }

    // TESTES DE QUANTIDADE

    @Test
    void deveCadastrarItemComQuantidadePositiva() {

        dto.setQuantidade(20);

        Long id = cadastrarItem();

        assertEquals(
            20,
            buscarItem(id).getQuantidade()
        );
    }

    @Test
    void deveAceitarQuantidadeMinimaPositiva() {

        dto.setQuantidade(1);

        Long id = cadastrarItem();

        assertEquals(
            1,
            buscarItem(id).getQuantidade()
        );
    }

    @Test
    void deveRejeitarQuantidadeZero() {

        dto.setQuantidade(0);

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarItem()
        );
    }

    @Test
    void deveRejeitarQuantidadeNegativa() {

        dto.setQuantidade(-5);

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarItem()
        );
    }

    @Test
    void deveAceitarQuantidadeNulaNaImplementacaoAtual() {

        dto.setQuantidade(null);

        Long id = cadastrarItem();

        assertNull(
            buscarItem(id).getQuantidade()
        );
    }

    @Test
    void deveAceitarQuantidadeSuperiorAoEstoqueNaImplementacaoAtual() {

        dto.setQuantidade(150);

        Long id = cadastrarItem();

        assertEquals(
            150,
            buscarItem(id).getQuantidade()
        );
    }

    // TESTES DE ESTOQUE

    @Test
    void deveManterEstoqueAposCadastroNaImplementacaoAtual() {

        cadastrarItem();

        Material encontrado = materialRepository
            .findById(material.getId())
            .orElseThrow();

        assertEquals(100, encontrado.getQuantidade());
    }

    @Test
    void deveManterEstoqueAposAtualizacaoNaImplementacaoAtual() {

        Long id = cadastrarItem();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(20);

        service.patchItem(id, atualizacao);

        sincronizarBanco();

        Material encontrado = materialRepository
            .findById(material.getId())
            .orElseThrow();

        assertEquals(100, encontrado.getQuantidade());
    }

    @Test
    void deveManterEstoqueAposExclusaoNaImplementacaoAtual() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        Material encontrado = materialRepository
            .findById(material.getId())
            .orElseThrow();

        assertEquals(100, encontrado.getQuantidade());
    }

    // TESTES DE RELACIONAMENTOS

    @Test
    void deveVincularItemAoPedidoCorreto() {

        Long id = cadastrarItem();

        Pedido encontrado = buscarItem(id).getPedido();

        assertNotNull(encontrado);
        assertEquals(pedido.getId(), encontrado.getId());
    }

    @Test
    void deveVincularItemAoMaterialCorreto() {

        Long id = cadastrarItem();

        Material encontrado = buscarItem(id).getMaterial();

        assertNotNull(encontrado);
        assertEquals(material.getId(), encontrado.getId());
        assertEquals(material.getNome(), encontrado.getNome());
    }

    @Test
    void deveAcessarClienteRelacionadoAoPedido() {

        Long id = cadastrarItem();

        Cliente encontrado =
            buscarItem(id).getPedido().getCliente();

        assertEquals(
            cliente.getId(),
            encontrado.getId()
        );

        assertEquals(
            cliente.getNome(),
            encontrado.getNome()
        );
    }

    @Test
    void devePermitirMultiplosItensNoMesmoPedido() {

        cadastrarItem();

        Material segundo = cadastrarSegundoMaterial();

        ItemPostDTO novo = new ItemPostDTO();

        novo.setPedidoId(pedido.getId());
        novo.setNomeMaterial(segundo.getNome());
        novo.setQuantidade(10);

        service.saveItem(novo);

        sincronizarBanco();

        List<Item> itens = repository.findAll();

        assertEquals(2, itens.size());

        assertTrue(
            itens.stream().allMatch(
                i -> i.getPedido().getId().equals(pedido.getId())
            )
        );
    }

    @Test
    void devePermitirMesmoMaterialEmPedidosDiferentes() {

        cadastrarItem();

        Pedido segundo = cadastrarSegundoPedido();

        ItemPostDTO novo = new ItemPostDTO();

        novo.setPedidoId(segundo.getId());
        novo.setNomeMaterial(material.getNome());
        novo.setQuantidade(10);

        service.saveItem(novo);

        sincronizarBanco();

        List<Item> itens = repository.findAll();

        assertEquals(2, itens.size());

        assertTrue(
            itens.stream().allMatch(
                i -> i.getMaterial().getId().equals(material.getId())
            )
        );
    }

    @Test
    void devePermitirMaterialRepetidoNoMesmoPedidoNaImplementacaoAtual() {

        cadastrarItem();

        service.saveItem(dto);

        sincronizarBanco();

        assertEquals(2L, repository.count());
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarItemPorId() {

        Long id = cadastrarItem();

        ItemGetDTO resultado = service.getItemById(id);

        assertNotNull(resultado);
        assertEquals(dto.getPedidoId(), resultado.getPedidoId());
        assertEquals(dto.getNomeMaterial(), resultado.getNomeMaterial());
        assertEquals(dto.getQuantidade(), resultado.getQuantidade());
    }

    @Test
    void deveLancarExceptionQuandoItemNaoExiste() {

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> service.getItemById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarItemCadastrado() {

        cadastrarItem();

        List<ItemGetDTO> itens = service.getItens();

        assertEquals(1, itens.size());

        assertEquals(
            material.getNome(),
            itens.get(0).getNomeMaterial()
        );
    }

    @Test
    void deveListarMultiplosItens() {

        cadastrarItem();

        Material segundo = cadastrarSegundoMaterial();

        ItemPostDTO novo = new ItemPostDTO();

        novo.setPedidoId(pedido.getId());
        novo.setNomeMaterial(segundo.getNome());
        novo.setQuantidade(15);

        service.saveItem(novo);

        sincronizarBanco();

        List<ItemGetDTO> itens = service.getItens();

        assertEquals(2, itens.size());

        assertTrue(
            itens.stream().anyMatch(
                i -> i.getNomeMaterial().equals(material.getNome())
            )
        );

        assertTrue(
            itens.stream().anyMatch(
                i -> i.getNomeMaterial().equals(segundo.getNome())
            )
        );
    }

    @Test
    void deveLancarExceptionQuandoListaEstiverVazia() {

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getItens()
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarQuantidadeDoItem() {

        Long id = cadastrarItem();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(25);

        ItemGetDTO resultado =
            service.patchItem(id, atualizacao);

        sincronizarBanco();

        assertEquals(25, resultado.getQuantidade());

        assertEquals(
            25,
            buscarItem(id).getQuantidade()
        );
    }

    @Test
    void devePreservarIdAoAtualizarItem() {

        Long id = cadastrarItem();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(15);

        service.patchItem(id, atualizacao);

        sincronizarBanco();

        assertEquals(id, buscarItem(id).getId());
        assertEquals(1L, repository.count());
    }

    @Test
    void devePreservarPedidoAoAtualizarQuantidade() {

        Long id = cadastrarItem();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(15);

        service.patchItem(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            pedido.getId(),
            buscarItem(id).getPedido().getId()
        );
    }

    @Test
    void devePreservarMaterialAoAtualizarQuantidade() {

        Long id = cadastrarItem();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(15);

        service.patchItem(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            material.getId(),
            buscarItem(id).getMaterial().getId()
        );
    }

    @Test
    void deveIgnorarTodosOsCamposNulosNaAtualizacao() {

        Long id = cadastrarItem();

        service.patchItem(id, new ItemPostDTO());

        sincronizarBanco();

        Item item = buscarItem(id);

        assertEquals(
            dto.getQuantidade(),
            item.getQuantidade()
        );

        assertEquals(
            pedido.getId(),
            item.getPedido().getId()
        );

        assertEquals(
            material.getId(),
            item.getMaterial().getId()
        );
    }

    @Test
    void deveIgnorarAlteracaoDePedidoNaImplementacaoAtual() {

        Long id = cadastrarItem();

        Pedido segundo = cadastrarSegundoPedido();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setPedidoId(segundo.getId());

        service.patchItem(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            pedido.getId(),
            buscarItem(id).getPedido().getId()
        );
    }

    @Test
    void deveIgnorarAlteracaoDeMaterialNaImplementacaoAtual() {

        Long id = cadastrarItem();

        Material segundo = cadastrarSegundoMaterial();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setNomeMaterial(segundo.getNome());

        service.patchItem(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            material.getId(),
            buscarItem(id).getMaterial().getId()
        );
    }

    @Test
    void deveRejeitarAtualizacaoParaQuantidadeZero() {

        Long id = cadastrarItem();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(0);

        assertThrows(
            ConstraintViolationException.class,
            () -> {
                service.patchItem(id, atualizacao);
                repository.flush();
            }
        );
    }

    @Test
    void deveRejeitarAtualizacaoParaQuantidadeNegativa() {

        Long id = cadastrarItem();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(-10);

        assertThrows(
            ConstraintViolationException.class,
            () -> {
                service.patchItem(id, atualizacao);
                repository.flush();
            }
        );
    }

    @Test
    void deveAceitarAtualizacaoAcimaDoEstoqueNaImplementacaoAtual() {

        Long id = cadastrarItem();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(500);

        service.patchItem(id, atualizacao);

        sincronizarBanco();

        assertEquals(
            500,
            buscarItem(id).getQuantidade()
        );
    }

    @Test
    void deveLancarExceptionAoAtualizarItemInexistente() {

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(10);

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> service.patchItem(Long.MAX_VALUE, atualizacao)
        );
    }

    // TESTES DE EXCLUSAO

    @Test
    void deveExcluirItemComSucesso() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        assertFalse(repository.existsById(id));
    }

    @Test
    void deveManterRegistroFisicoAposExclusao() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM item " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", id)
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void devePreservarPedidoAoExcluirItem() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        assertTrue(
            pedidoRepository.existsById(pedido.getId())
        );
    }

    @Test
    void devePreservarMaterialAoExcluirItem() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        assertTrue(
            materialRepository.existsById(material.getId())
        );
    }

    @Test
    void naoDeveBuscarItemExcluido() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> service.getItemById(id)
        );
    }

    @Test
    void naoDeveListarItemExcluido() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getItens()
        );
    }

    @Test
    void naoDeveAtualizarItemExcluido() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(20);

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> service.patchItem(id, atualizacao)
        );
    }

    @Test
    void deveLancarExceptionAoExcluirItemInexistente() {

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> service.deleteItemById(Long.MAX_VALUE)
        );
    }

    @Test
    void naoDeveExcluirMesmoItemDuasVezes() {

        Long id = cadastrarItem();

        service.deleteItemById(id);

        sincronizarBanco();

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> service.deleteItemById(id)
        );
    }

    // TESTE DO FLUXO COMPLETO

    @Test
    void deveExecutarFluxoCompletoDoItem() {

        // Cadastro
        Long id = cadastrarItem();

        assertNotNull(id);

        // Busca
        ItemGetDTO encontrado = service.getItemById(id);

        assertEquals(5, encontrado.getQuantidade());

        assertEquals(
            material.getNome(),
            encontrado.getNomeMaterial()
        );

        // Atualizacao
        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(30);

        service.patchItem(id, atualizacao);

        sincronizarBanco();

        // Verificacao da atualizacao
        ItemGetDTO atualizado = service.getItemById(id);

        assertEquals(30, atualizado.getQuantidade());

        // Listagem
        assertEquals(1, service.getItens().size());

        // Exclusao
        service.deleteItemById(id);

        sincronizarBanco();

        assertFalse(repository.existsById(id));
        assertEquals(0L, repository.count());

        // Preservacao dos relacionamentos
        assertTrue(
            pedidoRepository.existsById(pedido.getId())
        );

        assertTrue(
            materialRepository.existsById(material.getId())
        );
    }
}
