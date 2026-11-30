
package li.nexus.nexus.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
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
import li.nexus.nexus.entity.Item;
import li.nexus.nexus.entity.Material;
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
class ItemRepositoryTest {

    @Autowired
    private ItemRepository repository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private EntityManager entityManager;

    private Item item;
    private Pedido pedido;
    private Material material;

    @BeforeEach
    void configurar() {

        Cliente cliente = new Cliente();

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

        item = new Item();

        item.setPedido(pedido);
        item.setMaterial(material);
        item.setQuantidade(5);
    }

    private Item salvarItem() {

        Item salvo = repository.saveAndFlush(item);

        entityManager.clear();

        return salvo;
    }

    // TESTES DE CADASTRO

    @Test
    void deveSalvarItem() {

        Item salvo = salvarItem();

        assertNotNull(salvo);
        assertNotNull(salvo.getId());
        assertEquals(5, salvo.getQuantidade());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        assertNull(item.getId());

        Item salvo = salvarItem();

        assertNotNull(salvo.getId());
    }

    @Test
    void devePersistirTodosOsCampos() {

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(salvo.getId(), encontrado.getId());
        assertEquals(5, encontrado.getQuantidade());
        assertEquals(pedido.getId(), encontrado.getPedido().getId());
        assertEquals(material.getId(), encontrado.getMaterial().getId());
    }

    @Test
    void deveSalvarItemComQuantidadeMinima() {

        item.setQuantidade(1);

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(1, encontrado.getQuantidade());
    }

    @Test
    void deveSalvarItemComQuantidadeElevada() {

        item.setQuantidade(1000);

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(1000, encontrado.getQuantidade());
    }

    // TESTES DE VALIDACAO DA ENTIDADE

    @Test
    void deveRejeitarQuantidadeZero() {

        item.setQuantidade(0);

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(item)
        );
    }

    @Test
    void deveRejeitarQuantidadeNegativa() {

        item.setQuantidade(-5);

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(item)
        );
    }

    @Test
    void deveAceitarQuantidadeNulaNaValidacaoAtual() {

        item.setQuantidade(null);

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNull(encontrado.getQuantidade());
    }

    @Test
    void deveRejeitarItemSemPedido() {

        item.setPedido(null);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(item)
        );
    }

    @Test
    void deveRejeitarItemSemMaterial() {

        item.setMaterial(null);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(item)
        );
    }

    // TESTES DE RELACIONAMENTOS

    @Test
    void devePersistirRelacionamentoComPedido() {

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNotNull(encontrado.getPedido());

        assertEquals(
            pedido.getId(),
            encontrado.getPedido().getId()
        );
    }

    @Test
    void devePersistirRelacionamentoComMaterial() {

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNotNull(encontrado.getMaterial());

        assertEquals(
            "Cimento Portland",
            encontrado.getMaterial().getNome()
        );
    }

    @Test
    void deveAcessarClienteAtravesDoPedido() {

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            "Cliente Teste",
            encontrado.getPedido().getCliente().getNome()
        );
    }

    @Test
    void deveAcessarPagamentoAtravesDoPedido() {

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            FormaPagamento.PIX,
            encontrado.getPedido()
                .getPagamento()
                .getFormaPagamento()
        );
    }

    @Test
    void devePermitirMultiplosItensNoMesmoPedido() {

        salvarItem();

        Item segundoItem = new Item();

        segundoItem.setPedido(pedido);
        segundoItem.setMaterial(material);
        segundoItem.setQuantidade(10);

        repository.saveAndFlush(segundoItem);

        entityManager.clear();

        List<Item> itens = repository.findAll();

        assertEquals(2, itens.size());

        assertTrue(
            itens.stream().allMatch(
                i -> i.getPedido().getId().equals(pedido.getId())
            )
        );
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarItemPorId() {

        Item salvo = salvarItem();

        Item encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(salvo.getId(), encontrado.getId());
        assertEquals(5, encontrado.getQuantidade());
    }

    @Test
    void deveRetornarOptionalVazioQuandoIdNaoExiste() {

        assertTrue(
            repository.findById(Long.MAX_VALUE).isEmpty()
        );
    }

    @Test
    void deveRetornarTrueQuandoItemExiste() {

        Item salvo = salvarItem();

        assertTrue(
            repository.existsById(salvo.getId())
        );
    }

    @Test
    void deveRetornarFalseQuandoItemNaoExiste() {

        assertFalse(
            repository.existsById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarItemCadastrado() {

        salvarItem();

        List<Item> itens = repository.findAll();

        assertEquals(1, itens.size());
        assertEquals(5, itens.get(0).getQuantidade());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistemItens() {

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveListarMultiplosItens() {

        salvarItem();

        Item segundoItem = new Item();

        segundoItem.setPedido(pedido);
        segundoItem.setMaterial(material);
        segundoItem.setQuantidade(20);

        repository.saveAndFlush(segundoItem);

        entityManager.clear();

        List<Item> itens = repository.findAll();

        assertEquals(2, itens.size());

        assertTrue(
            itens.stream().anyMatch(
                i -> i.getQuantidade().equals(5)
            )
        );

        assertTrue(
            itens.stream().anyMatch(
                i -> i.getQuantidade().equals(20)
            )
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarQuantidadeDoItem() {

        Item salvo = salvarItem();

        salvo.setQuantidade(15);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Item atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(15, atualizado.getQuantidade());
    }

    @Test
    void devePreservarIdAoAtualizarItem() {

        Item salvo = salvarItem();

        Long idOriginal = salvo.getId();

        salvo.setQuantidade(25);

        Item atualizado = repository.saveAndFlush(salvo);

        assertEquals(idOriginal, atualizado.getId());
    }

    @Test
    void devePreservarRelacionamentosAoAtualizarQuantidade() {

        Item salvo = salvarItem();

        salvo.setQuantidade(30);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Item atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(30, atualizado.getQuantidade());

        assertEquals(
            pedido.getId(),
            atualizado.getPedido().getId()
        );

        assertEquals(
            material.getId(),
            atualizado.getMaterial().getId()
        );
    }

    @Test
    void deveAtualizarMaterialDoItem() {

        Item salvo = salvarItem();

        Material novoMaterial = new Material();

        novoMaterial.setNome("Areia");
        novoMaterial.setQuantidade(200);
        novoMaterial.setValor(new BigDecimal("25.00"));
        novoMaterial.setDescricao("Areia para construcao");

        novoMaterial = materialRepository
            .saveAndFlush(novoMaterial);

        salvo.setMaterial(novoMaterial);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Item atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            "Areia",
            atualizado.getMaterial().getNome()
        );
    }

    // TESTES DE SOFT DELETE

    @Test
    void deveExcluirItemLogicamente() {

        Item salvo = salvarItem();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(
            repository.findById(salvo.getId()).isEmpty()
        );
    }

    @Test
    void naoDeveEncontrarItemExcluido() {

        Item salvo = salvarItem();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertFalse(
            repository.existsById(salvo.getId())
        );
    }

    @Test
    void naoDeveListarItemExcluido() {

        Item salvo = salvarItem();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveManterRegistroFisicoAposSoftDelete() {

        Item salvo = salvarItem();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM item " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void devePreservarPedidoAoExcluirItem() {

        Item salvo = salvarItem();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(
            pedidoRepository.existsById(pedido.getId())
        );
    }

    @Test
    void devePreservarMaterialAoExcluirItem() {

        Item salvo = salvarItem();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(
            materialRepository.existsById(material.getId())
        );
    }

    // TESTES DE CONTAGEM

    @Test
    void deveContarItensCadastrados() {

        salvarItem();

        assertEquals(1L, repository.count());
    }

    @Test
    void naoDeveContarItemExcluido() {

        Item salvo = salvarItem();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertEquals(0L, repository.count());
    }
}
