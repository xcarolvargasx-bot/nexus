
package li.nexus.nexus.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import jakarta.persistence.EntityManager;

import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.enums.CategoriaCliente;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository repository;

    @Autowired
    private EntityManager entityManager;

    private Cliente cliente;

    @BeforeEach
    void configurar() {

        cliente = new Cliente();

        cliente.setCnpj("12345678000195");
        cliente.setNome("Cliente Teste");
        cliente.setEmail("cliente@email.com");
        cliente.setTelefone("48999999999");
        cliente.setLimite(5000.00);
        cliente.setCategoria(CategoriaCliente.BASICO);
    }

    private Cliente salvarCliente() {

        Cliente salvo = repository.saveAndFlush(cliente);

        entityManager.clear();

        return salvo;
    }

    // TESTES DE CADASTRO

    @Test
    void deveSalvarCliente() {

        Cliente salvo = salvarCliente();

        assertNotNull(salvo);
        assertNotNull(salvo.getId());
        assertEquals("Cliente Teste", salvo.getNome());
        assertEquals("12345678000195", salvo.getCnpj());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        assertNull(cliente.getId());

        Cliente salvo = salvarCliente();

        assertNotNull(salvo.getId());
    }

    @Test
    void devePersistirTodosOsCampos() {

        Cliente salvo = salvarCliente();

        Cliente encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(cliente.getCnpj(), encontrado.getCnpj());
        assertEquals(cliente.getNome(), encontrado.getNome());
        assertEquals(cliente.getEmail(), encontrado.getEmail());
        assertEquals(cliente.getTelefone(), encontrado.getTelefone());
        assertEquals(cliente.getLimite(), encontrado.getLimite());
        assertEquals(cliente.getCategoria(), encontrado.getCategoria());
    }

    @Test
    void deveSalvarClienteVip() {

        cliente.setCategoria(CategoriaCliente.VIP);

        Cliente salvo = salvarCliente();

        Cliente encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            CategoriaCliente.VIP,
            encontrado.getCategoria()
        );
    }

    // TESTES DE EXISTS BY CNPJ

    @Test
    void deveRetornarTrueQuandoCnpjExiste() {

        salvarCliente();

        assertTrue(
            repository.existsByCnpj("12345678000195")
        );
    }

    @Test
    void deveRetornarFalseQuandoCnpjNaoExiste() {

        assertFalse(
            repository.existsByCnpj("99999999000199")
        );
    }

    // TESTES DE EXISTS BY NOME

    @Test
    void deveRetornarTrueQuandoNomeExiste() {

        salvarCliente();

        assertTrue(
            repository.existsByNome("Cliente Teste")
        );
    }

    @Test
    void deveRetornarFalseQuandoNomeNaoExiste() {

        assertFalse(
            repository.existsByNome("Cliente Inexistente")
        );
    }

    // TESTES DE BUSCA POR CNPJ

    @Test
    void deveBuscarClientePorCnpj() {

        salvarCliente();

        Cliente encontrado =
            repository.findByCnpj("12345678000195");

        assertNotNull(encontrado);
        assertEquals("Cliente Teste", encontrado.getNome());
        assertEquals("cliente@email.com", encontrado.getEmail());
    }

    @Test
    void deveRetornarNullQuandoCnpjNaoExiste() {

        Cliente encontrado =
            repository.findByCnpj("99999999000199");

        assertNull(encontrado);
    }

    // TESTES DE BUSCA POR NOME

    @Test
    void deveBuscarClientePorNome() {

        salvarCliente();

        Cliente encontrado =
            repository.findByNome("Cliente Teste");

        assertNotNull(encontrado);
        assertEquals("12345678000195", encontrado.getCnpj());
    }

    @Test
    void deveRetornarNullQuandoNomeNaoExiste() {

        Cliente encontrado =
            repository.findByNome("Cliente Inexistente");

        assertNull(encontrado);
    }

    // TESTES DE BUSCA POR ID

    @Test
    void deveBuscarClientePorId() {

        Cliente salvo = salvarCliente();

        Cliente encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(salvo.getId(), encontrado.getId());
        assertEquals(salvo.getNome(), encontrado.getNome());
    }

    @Test
    void deveRetornarOptionalVazioQuandoIdNaoExiste() {

        assertTrue(
            repository.findById(Long.MAX_VALUE).isEmpty()
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarClienteCadastrado() {

        salvarCliente();

        List<Cliente> clientes = repository.findAll();

        assertEquals(1, clientes.size());
        assertEquals("Cliente Teste", clientes.get(0).getNome());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistemClientes() {

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveListarMultiplosClientes() {

        salvarCliente();

        Cliente segundoCliente = new Cliente();

        segundoCliente.setCnpj("98765432000199");
        segundoCliente.setNome("Segundo Cliente");
        segundoCliente.setEmail("segundo@email.com");
        segundoCliente.setTelefone("48988888888");
        segundoCliente.setLimite(10000.00);
        segundoCliente.setCategoria(CategoriaCliente.VIP);

        repository.saveAndFlush(segundoCliente);

        entityManager.clear();

        List<Cliente> clientes = repository.findAll();

        assertEquals(2, clientes.size());

        assertTrue(
            clientes.stream().anyMatch(
                c -> c.getNome().equals("Cliente Teste")
            )
        );

        assertTrue(
            clientes.stream().anyMatch(
                c -> c.getNome().equals("Segundo Cliente")
            )
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarNomeDoCliente() {

        Cliente salvo = salvarCliente();

        salvo.setNome("Cliente Atualizado");

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Cliente atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            "Cliente Atualizado",
            atualizado.getNome()
        );
    }

    @Test
    void deveAtualizarLimiteDoCliente() {

        Cliente salvo = salvarCliente();

        salvo.setLimite(15000.00);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Cliente atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(15000.00, atualizado.getLimite());
    }

    @Test
    void deveAtualizarCategoriaDoCliente() {

        Cliente salvo = salvarCliente();

        salvo.setCategoria(CategoriaCliente.VIP);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Cliente atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            CategoriaCliente.VIP,
            atualizado.getCategoria()
        );
    }

    @Test
    void devePreservarIdAoAtualizarCliente() {

        Cliente salvo = salvarCliente();

        Long idOriginal = salvo.getId();

        salvo.setNome("Novo Nome");

        Cliente atualizado =
            repository.saveAndFlush(salvo);

        assertEquals(idOriginal, atualizado.getId());
    }

    // TESTES DE SOFT DELETE

    @Test
    void deveExcluirClienteLogicamente() {

        Cliente salvo = salvarCliente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(
            repository.findById(salvo.getId()).isEmpty()
        );
    }

    @Test
    void naoDeveEncontrarCnpjDeClienteExcluido() {

        Cliente salvo = salvarCliente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertFalse(
            repository.existsByCnpj(salvo.getCnpj())
        );

        assertNull(
            repository.findByCnpj(salvo.getCnpj())
        );
    }

    @Test
    void naoDeveEncontrarNomeDeClienteExcluido() {

        Cliente salvo = salvarCliente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertFalse(
            repository.existsByNome(salvo.getNome())
        );

        assertNull(
            repository.findByNome(salvo.getNome())
        );
    }

    @Test
    void naoDeveListarClienteExcluido() {

        Cliente salvo = salvarCliente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveManterRegistroFisicoAposSoftDelete() {

        Cliente salvo = salvarCliente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM cliente " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    // TESTES DE CONTAGEM

    @Test
    void deveContarClientesCadastrados() {

        salvarCliente();

        assertEquals(1L, repository.count());
    }

    @Test
    void naoDeveContarClienteExcluido() {

        Cliente salvo = salvarCliente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertEquals(0L, repository.count());
    }
}
