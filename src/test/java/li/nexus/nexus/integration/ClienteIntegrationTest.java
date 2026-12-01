
package li.nexus.nexus.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;

import li.nexus.nexus.dto.ClienteGetDTO;
import li.nexus.nexus.dto.ClientePostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.enums.CategoriaCliente;

import li.nexus.nexus.exception.CNPJJaCadastradoException;
import li.nexus.nexus.exception.CNPJNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;

import li.nexus.nexus.mapper.ClienteMapperImpl;
import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.service.ClienteService;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
@Import({
    ClienteService.class,
    ClienteMapperImpl.class
})
class ClienteIntegrationTest {

    @Autowired
    private ClienteService service;

    @Autowired
    private ClienteRepository repository;

    @Autowired
    private EntityManager entityManager;

    private ClientePostDTO dto;

    private static final String CNPJ = "12345678000195";

    @BeforeEach
    void configurar() {

        dto = new ClientePostDTO();

        dto.setNome("Cliente Teste");
        dto.setEmail("cliente@email.com");
        dto.setTelefone("48999999999");
        dto.setLimite(5000.00);
        dto.setCnpj(CNPJ);
        dto.setCategoria(CategoriaCliente.BASICO);
    }

    private ClienteGetDTO cadastrarCliente() {

        ClienteGetDTO resultado = service.saveCliente(dto);

        repository.flush();
        entityManager.clear();

        return resultado;
    }

    // TESTES DE CADASTRO

    @Test
    void deveCadastrarClienteComSucesso() {

        ClienteGetDTO resultado = cadastrarCliente();

        assertNotNull(resultado);
        assertEquals("Cliente Teste", resultado.getNome());
        assertEquals(CNPJ, resultado.getCnpj());

        assertTrue(repository.existsByCnpj(CNPJ));
    }

    @Test
    void devePersistirTodosOsDadosDoCliente() {

        cadastrarCliente();

        Cliente cliente = repository.findByCnpj(CNPJ);

        assertNotNull(cliente);
        assertNotNull(cliente.getId());

        assertEquals(dto.getNome(), cliente.getNome());
        assertEquals(dto.getEmail(), cliente.getEmail());
        assertEquals(dto.getTelefone(), cliente.getTelefone());
        assertEquals(dto.getLimite(), cliente.getLimite());
        assertEquals(dto.getCnpj(), cliente.getCnpj());
        assertEquals(dto.getCategoria(), cliente.getCategoria());
    }

    @Test
    void deveRetornarTodosOsDadosNoDTO() {

        ClienteGetDTO resultado = cadastrarCliente();

        assertEquals(dto.getNome(), resultado.getNome());
        assertEquals(dto.getEmail(), resultado.getEmail());
        assertEquals(dto.getTelefone(), resultado.getTelefone());
        assertEquals(dto.getLimite(), resultado.getLimite());
        assertEquals(dto.getCnpj(), resultado.getCnpj());
        assertEquals(dto.getCategoria(), resultado.getCategoria());
    }

    @Test
    void deveCadastrarClienteVip() {

        dto.setCategoria(CategoriaCliente.VIP);

        ClienteGetDTO resultado = cadastrarCliente();

        assertEquals(
            CategoriaCliente.VIP,
            resultado.getCategoria()
        );

        assertEquals(
            CategoriaCliente.VIP,
            repository.findByCnpj(CNPJ).getCategoria()
        );
    }

    @Test
    void deveRejeitarCnpjDuplicado() {

        cadastrarCliente();

        dto.setNome("Outro Cliente");
        dto.setEmail("outro@email.com");

        assertThrows(
            CNPJJaCadastradoException.class,
            () -> service.saveCliente(dto)
        );
    }

    @Test
    void deveRejeitarNomeDuplicadoNoBanco() {

        cadastrarCliente();

        dto.setCnpj("98765432000199");
        dto.setEmail("outro@email.com");

        assertThrows(
            DataIntegrityViolationException.class,
            () -> {
                service.saveCliente(dto);
                repository.flush();
            }
        );
    }

    @Test
    void deveRejeitarEmailDuplicadoNoBanco() {

        cadastrarCliente();

        dto.setCnpj("98765432000199");
        dto.setNome("Outro Cliente");

        assertThrows(
            DataIntegrityViolationException.class,
            () -> {
                service.saveCliente(dto);
                repository.flush();
            }
        );
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarClientePorCnpj() {

        cadastrarCliente();

        ClienteGetDTO resultado =
            service.getClienteByCnpj(CNPJ);

        assertNotNull(resultado);
        assertEquals("Cliente Teste", resultado.getNome());
        assertEquals(CNPJ, resultado.getCnpj());
    }

    @Test
    void deveLancarExceptionQuandoCnpjNaoExiste() {

        assertThrows(
            CNPJNaoEncontradoException.class,
            () -> service.getClienteByCnpj("99999999000199")
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarClienteCadastrado() {

        cadastrarCliente();

        List<ClienteGetDTO> clientes =
            service.getClientes();

        assertEquals(1, clientes.size());

        assertEquals(
            "Cliente Teste",
            clientes.get(0).getNome()
        );
    }

    @Test
    void deveListarMultiplosClientes() {

        cadastrarCliente();

        ClientePostDTO segundo = new ClientePostDTO();

        segundo.setNome("Segundo Cliente");
        segundo.setEmail("segundo@email.com");
        segundo.setTelefone("48988888888");
        segundo.setLimite(10000.00);
        segundo.setCnpj("98765432000199");
        segundo.setCategoria(CategoriaCliente.VIP);

        service.saveCliente(segundo);

        repository.flush();
        entityManager.clear();

        List<ClienteGetDTO> clientes =
            service.getClientes();

        assertEquals(2, clientes.size());

        assertTrue(
            clientes.stream().anyMatch(
                c -> c.getCnpj().equals(CNPJ)
            )
        );

        assertTrue(
            clientes.stream().anyMatch(
                c -> c.getCnpj().equals("98765432000199")
            )
        );
    }

    @Test
    void deveLancarExceptionQuandoListaEstiverVazia() {

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getClientes()
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarNomeDoCliente() {

        cadastrarCliente();

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setNome("Cliente Atualizado");

        ClienteGetDTO resultado =
            service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        assertEquals(
            "Cliente Atualizado",
            resultado.getNome()
        );

        assertEquals(
            "Cliente Atualizado",
            repository.findByCnpj(CNPJ).getNome()
        );
    }

    @Test
    void deveAtualizarEmailDoCliente() {

        cadastrarCliente();

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setEmail("novo@email.com");

        service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        assertEquals(
            "novo@email.com",
            repository.findByCnpj(CNPJ).getEmail()
        );
    }

    @Test
    void deveAtualizarTelefoneDoCliente() {

        cadastrarCliente();

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setTelefone("48977777777");

        service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        assertEquals(
            "48977777777",
            repository.findByCnpj(CNPJ).getTelefone()
        );
    }

    @Test
    void deveAtualizarLimiteDoCliente() {

        cadastrarCliente();

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setLimite(15000.00);

        service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        assertEquals(
            15000.00,
            repository.findByCnpj(CNPJ).getLimite()
        );
    }

    @Test
    void deveAtualizarCategoriaParaVip() {

        cadastrarCliente();

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setCategoria(CategoriaCliente.VIP);

        service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        assertEquals(
            CategoriaCliente.VIP,
            repository.findByCnpj(CNPJ).getCategoria()
        );
    }

    @Test
    void devePreservarCamposNaoInformadosNaAtualizacao() {

        cadastrarCliente();

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setNome("Novo Nome");

        service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        Cliente cliente = repository.findByCnpj(CNPJ);

        assertEquals("Novo Nome", cliente.getNome());
        assertEquals(dto.getEmail(), cliente.getEmail());
        assertEquals(dto.getTelefone(), cliente.getTelefone());
        assertEquals(dto.getLimite(), cliente.getLimite());
        assertEquals(dto.getCnpj(), cliente.getCnpj());
        assertEquals(dto.getCategoria(), cliente.getCategoria());
    }

    @Test
    void devePreservarIdAoAtualizarCliente() {

        cadastrarCliente();

        Long idOriginal =
            repository.findByCnpj(CNPJ).getId();

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setNome("Novo Nome");

        service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        assertEquals(
            idOriginal,
            repository.findByCnpj(CNPJ).getId()
        );
    }

    @Test
    void deveIgnorarTodosOsCamposNulosNaAtualizacao() {

        cadastrarCliente();

        ClientePostDTO atualizacao = new ClientePostDTO();

        service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        Cliente cliente = repository.findByCnpj(CNPJ);

        assertEquals(dto.getNome(), cliente.getNome());
        assertEquals(dto.getEmail(), cliente.getEmail());
        assertEquals(dto.getTelefone(), cliente.getTelefone());
        assertEquals(dto.getLimite(), cliente.getLimite());
        assertEquals(dto.getCnpj(), cliente.getCnpj());
        assertEquals(dto.getCategoria(), cliente.getCategoria());
    }

    @Test
    void deveLancarExceptionAoAtualizarClienteInexistente() {

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setNome("Novo Nome");

        assertThrows(
            CNPJNaoEncontradoException.class,
            () -> service.patchCliente(
                "99999999000199",
                atualizacao
            )
        );
    }

    // TESTES DE EXCLUSAO

    @Test
    void deveExcluirClienteComSucesso() {

        cadastrarCliente();

        service.deleteClienteByCnpj(CNPJ);

        repository.flush();
        entityManager.clear();

        assertFalse(repository.existsByCnpj(CNPJ));
    }

    @Test
    void deveManterRegistroFisicoAposExclusao() {

        cadastrarCliente();

        Long id = repository.findByCnpj(CNPJ).getId();

        service.deleteClienteByCnpj(CNPJ);

        repository.flush();
        entityManager.clear();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM cliente " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", id)
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void naoDeveBuscarClienteExcluido() {

        cadastrarCliente();

        service.deleteClienteByCnpj(CNPJ);

        repository.flush();
        entityManager.clear();

        assertThrows(
            CNPJNaoEncontradoException.class,
            () -> service.getClienteByCnpj(CNPJ)
        );
    }

    @Test
    void naoDeveListarClienteExcluido() {

        cadastrarCliente();

        service.deleteClienteByCnpj(CNPJ);

        repository.flush();
        entityManager.clear();

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getClientes()
        );
    }

    @Test
    void deveLancarExceptionAoExcluirClienteInexistente() {

        assertThrows(
            CNPJNaoEncontradoException.class,
            () -> service.deleteClienteByCnpj("99999999000199")
        );
    }

    @Test
    void naoDeveExcluirMesmoClienteDuasVezes() {

        cadastrarCliente();

        service.deleteClienteByCnpj(CNPJ);

        repository.flush();
        entityManager.clear();

        assertThrows(
            CNPJNaoEncontradoException.class,
            () -> service.deleteClienteByCnpj(CNPJ)
        );
    }

    // TESTE DO FLUXO COMPLETO

    @Test
    void deveExecutarFluxoCompletoDoCliente() {

        // Cadastro
        ClienteGetDTO cadastrado = cadastrarCliente();

        assertEquals(CNPJ, cadastrado.getCnpj());

        // Busca
        ClienteGetDTO encontrado =
            service.getClienteByCnpj(CNPJ);

        assertEquals("Cliente Teste", encontrado.getNome());

        // Atualizacao
        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setNome("Cliente Atualizado");
        atualizacao.setLimite(20000.00);
        atualizacao.setCategoria(CategoriaCliente.VIP);

        service.patchCliente(CNPJ, atualizacao);

        repository.flush();
        entityManager.clear();

        // Verificacao da atualizacao
        ClienteGetDTO atualizado =
            service.getClienteByCnpj(CNPJ);

        assertEquals("Cliente Atualizado", atualizado.getNome());
        assertEquals(20000.00, atualizado.getLimite());
        assertEquals(CategoriaCliente.VIP, atualizado.getCategoria());

        // Listagem
        assertEquals(1, service.getClientes().size());

        // Exclusao
        service.deleteClienteByCnpj(CNPJ);

        repository.flush();
        entityManager.clear();

        assertFalse(repository.existsByCnpj(CNPJ));
        assertEquals(0L, repository.count());
    }
}
