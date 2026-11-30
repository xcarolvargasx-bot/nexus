
package li.nexus.nexus.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;

import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.enums.UserRole;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
class GerenteRepositoryTest {

    @Autowired
    private GerenteRepository repository;

    @Autowired
    private EntityManager entityManager;

    private Gerente gerente;

    @BeforeEach
    void configurar() {

        gerente = new Gerente();

        gerente.setNome("Gerente Teste");
        gerente.setEmail("gerente@email.com");
        gerente.setTelefone("48999999999");
        gerente.setCpf("12345678909");
        gerente.setRole(UserRole.GERENTE);
        gerente.setSenhaHash("hashSenhaTeste");
    }

    private Gerente salvarGerente() {

        Gerente salvo = repository.saveAndFlush(gerente);

        entityManager.clear();

        return salvo;
    }

    // TESTES DE CADASTRO

    @Test
    void deveSalvarGerente() {

        Gerente salvo = salvarGerente();

        assertNotNull(salvo);
        assertNotNull(salvo.getId());
        assertEquals("Gerente Teste", salvo.getNome());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        assertNull(gerente.getId());

        Gerente salvo = salvarGerente();

        assertNotNull(salvo.getId());
    }

    @Test
    void devePersistirTodosOsCampos() {

        Gerente salvo = salvarGerente();

        Gerente encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(gerente.getNome(), encontrado.getNome());
        assertEquals(gerente.getEmail(), encontrado.getEmail());
        assertEquals(gerente.getTelefone(), encontrado.getTelefone());
        assertEquals(gerente.getCpf(), encontrado.getCpf());
        assertEquals(gerente.getRole(), encontrado.getRole());
        assertEquals(gerente.getSenhaHash(), encontrado.getSenhaHash());
    }

    @Test
    void devePersistirRoleGerente() {

        Gerente salvo = salvarGerente();

        Gerente encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(UserRole.GERENTE, encontrado.getRole());
    }

    @Test
    void devePersistirSenhaHash() {

        Gerente salvo = salvarGerente();

        Gerente encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            "hashSenhaTeste",
            encontrado.getSenhaHash()
        );
    }

    @Test
    void deveRejeitarNomeDuplicado() {

        salvarGerente();

        Gerente duplicado = new Gerente();

        duplicado.setNome("Gerente Teste");
        duplicado.setEmail("outro@email.com");
        duplicado.setTelefone("48988888888");
        duplicado.setCpf("98765432100");
        duplicado.setRole(UserRole.GERENTE);
        duplicado.setSenhaHash("outroHash");

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(duplicado)
        );
    }

    // TESTES DE EXISTS BY CPF

    @Test
    void deveRetornarTrueQuandoCpfExiste() {

        salvarGerente();

        assertTrue(
            repository.existsByCpf("12345678909")
        );
    }

    @Test
    void deveRetornarFalseQuandoCpfNaoExiste() {

        assertFalse(
            repository.existsByCpf("99999999999")
        );
    }

    // TESTES DE EXISTS BY NOME

    @Test
    void deveRetornarTrueQuandoNomeExiste() {

        salvarGerente();

        assertTrue(
            repository.existsByNome("Gerente Teste")
        );
    }

    @Test
    void deveRetornarFalseQuandoNomeNaoExiste() {

        assertFalse(
            repository.existsByNome("Gerente Inexistente")
        );
    }

    // TESTES DE BUSCA POR CPF

    @Test
    void deveBuscarGerentePorCpf() {

        salvarGerente();

        Gerente encontrado =
            repository.findByCpf("12345678909");

        assertNotNull(encontrado);
        assertEquals("Gerente Teste", encontrado.getNome());
        assertEquals("gerente@email.com", encontrado.getEmail());
    }

    @Test
    void deveRetornarNullQuandoCpfNaoExiste() {

        assertNull(
            repository.findByCpf("99999999999")
        );
    }

    // TESTES DE BUSCA POR NOME

    @Test
    void deveBuscarGerentePorNome() {

        salvarGerente();

        Gerente encontrado =
            repository.findByNome("Gerente Teste");

        assertNotNull(encontrado);
        assertEquals("12345678909", encontrado.getCpf());
    }

    @Test
    void deveRetornarNullQuandoNomeNaoExiste() {

        assertNull(
            repository.findByNome("Gerente Inexistente")
        );
    }

    // TESTES DE BUSCA POR EMAIL

    @Test
    void deveBuscarGerentePorEmail() {

        salvarGerente();

        Optional<Gerente> encontrado =
            repository.findByEmailIgnoreCase(
                "gerente@email.com"
            );

        assertTrue(encontrado.isPresent());

        assertEquals(
            "Gerente Teste",
            encontrado.get().getNome()
        );
    }

    @Test
    void deveBuscarGerentePorEmailMaiusculo() {

        salvarGerente();

        Optional<Gerente> encontrado =
            repository.findByEmailIgnoreCase(
                "GERENTE@EMAIL.COM"
            );

        assertTrue(encontrado.isPresent());
    }

    @Test
    void deveBuscarGerentePorEmailComLetrasMistas() {

        salvarGerente();

        Optional<Gerente> encontrado =
            repository.findByEmailIgnoreCase(
                "Gerente@Email.Com"
            );

        assertTrue(encontrado.isPresent());
    }

    @Test
    void deveBuscarEmailSalvoComLetrasMaiusculas() {

        gerente.setEmail("GERENTE@EMAIL.COM");

        salvarGerente();

        Optional<Gerente> encontrado =
            repository.findByEmailIgnoreCase(
                "gerente@email.com"
            );

        assertTrue(encontrado.isPresent());

        assertEquals(
            "GERENTE@EMAIL.COM",
            encontrado.get().getEmail()
        );
    }

    @Test
    void deveRetornarOptionalVazioQuandoEmailNaoExiste() {

        assertTrue(
            repository.findByEmailIgnoreCase(
                "inexistente@email.com"
            ).isEmpty()
        );
    }

    // TESTES DE BUSCA POR ID

    @Test
    void deveBuscarGerentePorId() {

        Gerente salvo = salvarGerente();

        Gerente encontrado = repository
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
    void deveListarGerenteCadastrado() {

        salvarGerente();

        List<Gerente> gerentes = repository.findAll();

        assertEquals(1, gerentes.size());

        assertEquals(
            "Gerente Teste",
            gerentes.get(0).getNome()
        );
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistemGerentes() {

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveListarMultiplosGerentes() {

        salvarGerente();

        Gerente segundoGerente = new Gerente();

        segundoGerente.setNome("Segundo Gerente");
        segundoGerente.setEmail("segundo@email.com");
        segundoGerente.setTelefone("48988888888");
        segundoGerente.setCpf("98765432100");
        segundoGerente.setRole(UserRole.GERENTE);
        segundoGerente.setSenhaHash("segundoHash");

        repository.saveAndFlush(segundoGerente);

        entityManager.clear();

        List<Gerente> gerentes = repository.findAll();

        assertEquals(2, gerentes.size());

        assertTrue(
            gerentes.stream().anyMatch(
                g -> g.getNome().equals("Gerente Teste")
            )
        );

        assertTrue(
            gerentes.stream().anyMatch(
                g -> g.getNome().equals("Segundo Gerente")
            )
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarNomeDoGerente() {

        Gerente salvo = salvarGerente();

        salvo.setNome("Gerente Atualizado");

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Gerente atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            "Gerente Atualizado",
            atualizado.getNome()
        );
    }

    @Test
    void deveAtualizarEmailDoGerente() {

        Gerente salvo = salvarGerente();

        salvo.setEmail("novo@email.com");

        repository.saveAndFlush(salvo);

        entityManager.clear();

        assertTrue(
            repository.findByEmailIgnoreCase(
                "novo@email.com"
            ).isPresent()
        );

        assertTrue(
            repository.findByEmailIgnoreCase(
                "gerente@email.com"
            ).isEmpty()
        );
    }

    @Test
    void deveAtualizarTelefoneDoGerente() {

        Gerente salvo = salvarGerente();

        salvo.setTelefone("48977777777");

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Gerente atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            "48977777777",
            atualizado.getTelefone()
        );
    }

    @Test
    void deveAtualizarSenhaHashDoGerente() {

        Gerente salvo = salvarGerente();

        salvo.setSenhaHash("novoHashSenha");

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Gerente atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            "novoHashSenha",
            atualizado.getSenhaHash()
        );
    }

    @Test
    void devePreservarIdAoAtualizarGerente() {

        Gerente salvo = salvarGerente();

        Long idOriginal = salvo.getId();

        salvo.setNome("Novo Nome");

        Gerente atualizado =
            repository.saveAndFlush(salvo);

        assertEquals(idOriginal, atualizado.getId());
    }

    // TESTES DE SOFT DELETE

    @Test
    void deveExcluirGerenteLogicamente() {

        Gerente salvo = salvarGerente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(
            repository.findById(salvo.getId()).isEmpty()
        );
    }

    @Test
    void naoDeveEncontrarCpfDeGerenteExcluido() {

        Gerente salvo = salvarGerente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertFalse(
            repository.existsByCpf(salvo.getCpf())
        );

        assertNull(
            repository.findByCpf(salvo.getCpf())
        );
    }

    @Test
    void naoDeveEncontrarNomeDeGerenteExcluido() {

        Gerente salvo = salvarGerente();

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
    void naoDeveEncontrarEmailDeGerenteExcluido() {

        Gerente salvo = salvarGerente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(
            repository.findByEmailIgnoreCase(
                salvo.getEmail()
            ).isEmpty()
        );
    }

    @Test
    void naoDeveListarGerenteExcluido() {

        Gerente salvo = salvarGerente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveManterRegistroFisicoAposSoftDelete() {

        Gerente salvo = salvarGerente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM gerente " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    // TESTES DE CONTAGEM

    @Test
    void deveContarGerentesCadastrados() {

        salvarGerente();

        assertEquals(1L, repository.count());
    }

    @Test
    void naoDeveContarGerenteExcluido() {

        Gerente salvo = salvarGerente();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertEquals(0L, repository.count());
    }
}
