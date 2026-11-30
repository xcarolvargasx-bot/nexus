
package li.nexus.nexus.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import li.nexus.nexus.entity.Material;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
class MaterialRepositoryTest {

    @Autowired
    private MaterialRepository repository;

    @Autowired
    private EntityManager entityManager;

    private Material material;

    @BeforeEach
    void configurar() {

        material = new Material();

        material.setNome("Cimento Portland");
        material.setQuantidade(100);
        material.setValor(new BigDecimal("35.90"));
        material.setDescricao("Saco de cimento de 50 kg");
    }

    private Material salvarMaterial() {

        Material salvo = repository.saveAndFlush(material);

        entityManager.clear();

        return salvo;
    }

    // TESTES DE CADASTRO

    @Test
    void deveSalvarMaterial() {

        Material salvo = salvarMaterial();

        assertNotNull(salvo);
        assertNotNull(salvo.getId());
        assertEquals("Cimento Portland", salvo.getNome());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        assertNull(material.getId());

        Material salvo = salvarMaterial();

        assertNotNull(salvo.getId());
    }

    @Test
    void devePersistirTodosOsCampos() {

        Material salvo = salvarMaterial();

        Material encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(material.getNome(), encontrado.getNome());
        assertEquals(material.getQuantidade(), encontrado.getQuantidade());

        assertEquals(
            0,
            material.getValor().compareTo(encontrado.getValor())
        );

        assertEquals(
            material.getDescricao(),
            encontrado.getDescricao()
        );
    }

    @Test
    void deveRejeitarNomeDuplicado() {

        salvarMaterial();

        Material duplicado = new Material();

        duplicado.setNome("Cimento Portland");
        duplicado.setQuantidade(50);
        duplicado.setValor(new BigDecimal("40.00"));
        duplicado.setDescricao("Outro saco de cimento");

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repository.saveAndFlush(duplicado)
        );
    }

    // TESTES DE VALIDACAO DO NOME

    @Test
    void deveRejeitarNomeComMenosDeTresCaracteres() {

        material.setNome("AB");

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(material)
        );
    }

    @Test
    void deveRejeitarNomeComMaisDe100Caracteres() {

        material.setNome("A".repeat(101));

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(material)
        );
    }

    @Test
    void deveAceitarNomeComTresCaracteres() {

        material.setNome("Aço");

        Material salvo = salvarMaterial();

        assertEquals("Aço", salvo.getNome());
    }

    @Test
    void deveAceitarNomeCom100Caracteres() {

        material.setNome("A".repeat(100));

        Material salvo = salvarMaterial();

        assertEquals(100, salvo.getNome().length());
    }

    // TESTES DE VALIDACAO DA QUANTIDADE

    @Test
    void deveRejeitarQuantidadeZero() {

        material.setQuantidade(0);

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(material)
        );
    }

    @Test
    void deveRejeitarQuantidadeNegativa() {

        material.setQuantidade(-10);

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(material)
        );
    }

    @Test
    void deveAceitarQuantidadeMinimaPositiva() {

        material.setQuantidade(1);

        Material salvo = salvarMaterial();

        assertEquals(1, salvo.getQuantidade());
    }

    @Test
    void deveAceitarQuantidadeNulaNaValidacaoAtual() {

        material.setQuantidade(null);

        Material salvo = salvarMaterial();

        Material encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNull(encontrado.getQuantidade());
    }

    // TESTES DE VALIDACAO DO VALOR

    @Test
    void deveRejeitarValorZero() {

        material.setValor(BigDecimal.ZERO);

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(material)
        );
    }

    @Test
    void deveRejeitarValorNegativo() {

        material.setValor(new BigDecimal("-10.00"));

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(material)
        );
    }

    @Test
    void deveAceitarValorDeUmCentavo() {

        material.setValor(new BigDecimal("0.01"));

        Material salvo = salvarMaterial();

        Material encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            0,
            new BigDecimal("0.01")
                .compareTo(encontrado.getValor())
        );
    }

    @Test
    void deveAceitarValorNuloNaValidacaoAtual() {

        material.setValor(null);

        Material salvo = salvarMaterial();

        Material encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNull(encontrado.getValor());
    }

    // TESTES DE VALIDACAO DA DESCRICAO

    @Test
    void deveRejeitarDescricaoComMaisDe500Caracteres() {

        material.setDescricao("A".repeat(501));

        assertThrows(
            ConstraintViolationException.class,
            () -> repository.saveAndFlush(material)
        );
    }

    @Test
    void deveAceitarDescricaoCom500Caracteres() {

        material.setDescricao("A".repeat(500));

        Material salvo = salvarMaterial();

        Material encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(500, encontrado.getDescricao().length());
    }

    @Test
    void deveAceitarDescricaoNulaNaValidacaoAtual() {

        material.setDescricao(null);

        Material salvo = salvarMaterial();

        Material encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertNull(encontrado.getDescricao());
    }

    @Test
    void deveAceitarDescricaoVaziaNaValidacaoAtual() {

        material.setDescricao("");

        Material salvo = salvarMaterial();

        Material encontrado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals("", encontrado.getDescricao());
    }

    // TESTES DE EXISTS BY NOME

    @Test
    void deveRetornarTrueQuandoNomeExiste() {

        salvarMaterial();

        assertTrue(
            repository.existsByNome("Cimento Portland")
        );
    }

    @Test
    void deveRetornarFalseQuandoNomeNaoExiste() {

        assertFalse(
            repository.existsByNome("Material Inexistente")
        );
    }

    // TESTES DE BUSCA POR NOME

    @Test
    void deveBuscarMaterialPorNome() {

        salvarMaterial();

        Material encontrado =
            repository.findByNome("Cimento Portland");

        assertNotNull(encontrado);
        assertEquals(100, encontrado.getQuantidade());

        assertEquals(
            0,
            new BigDecimal("35.90")
                .compareTo(encontrado.getValor())
        );
    }

    @Test
    void deveRetornarNullQuandoNomeNaoExiste() {

        assertNull(
            repository.findByNome("Material Inexistente")
        );
    }

    // TESTES DE BUSCA POR ID

    @Test
    void deveBuscarMaterialPorId() {

        Material salvo = salvarMaterial();

        Material encontrado = repository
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

    @Test
    void deveRetornarTrueQuandoIdExiste() {

        Material salvo = salvarMaterial();

        assertTrue(
            repository.existsById(salvo.getId())
        );
    }

    @Test
    void deveRetornarFalseQuandoIdNaoExiste() {

        assertFalse(
            repository.existsById(Long.MAX_VALUE)
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarMaterialCadastrado() {

        salvarMaterial();

        List<Material> materiais = repository.findAll();

        assertEquals(1, materiais.size());

        assertEquals(
            "Cimento Portland",
            materiais.get(0).getNome()
        );
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistemMateriais() {

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveListarMultiplosMateriais() {

        salvarMaterial();

        Material segundoMaterial = new Material();

        segundoMaterial.setNome("Areia");
        segundoMaterial.setQuantidade(200);
        segundoMaterial.setValor(new BigDecimal("25.00"));
        segundoMaterial.setDescricao("Areia para construcao");

        repository.saveAndFlush(segundoMaterial);

        entityManager.clear();

        List<Material> materiais = repository.findAll();

        assertEquals(2, materiais.size());

        assertTrue(
            materiais.stream().anyMatch(
                m -> m.getNome().equals("Cimento Portland")
            )
        );

        assertTrue(
            materiais.stream().anyMatch(
                m -> m.getNome().equals("Areia")
            )
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarNomeDoMaterial() {

        Material salvo = salvarMaterial();

        salvo.setNome("Cimento Atualizado");

        repository.saveAndFlush(salvo);

        entityManager.clear();

        assertTrue(
            repository.existsByNome("Cimento Atualizado")
        );

        assertFalse(
            repository.existsByNome("Cimento Portland")
        );
    }

    @Test
    void deveAtualizarQuantidadeDoMaterial() {

        Material salvo = salvarMaterial();

        salvo.setQuantidade(250);

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Material atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(250, atualizado.getQuantidade());
    }

    @Test
    void deveAtualizarValorDoMaterial() {

        Material salvo = salvarMaterial();

        salvo.setValor(new BigDecimal("45.50"));

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Material atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            0,
            new BigDecimal("45.50")
                .compareTo(atualizado.getValor())
        );
    }

    @Test
    void deveAtualizarDescricaoDoMaterial() {

        Material salvo = salvarMaterial();

        salvo.setDescricao("Descricao atualizada");

        repository.saveAndFlush(salvo);

        entityManager.clear();

        Material atualizado = repository
            .findById(salvo.getId())
            .orElseThrow();

        assertEquals(
            "Descricao atualizada",
            atualizado.getDescricao()
        );
    }

    @Test
    void devePreservarIdAoAtualizarMaterial() {

        Material salvo = salvarMaterial();

        Long idOriginal = salvo.getId();

        salvo.setNome("Novo Material");

        Material atualizado =
            repository.saveAndFlush(salvo);

        assertEquals(idOriginal, atualizado.getId());
    }

    // TESTES DE SOFT DELETE

    @Test
    void deveExcluirMaterialLogicamente() {

        Material salvo = salvarMaterial();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(
            repository.findById(salvo.getId()).isEmpty()
        );
    }

    @Test
    void naoDeveEncontrarIdDeMaterialExcluido() {

        Material salvo = salvarMaterial();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertFalse(
            repository.existsById(salvo.getId())
        );
    }

    @Test
    void naoDeveEncontrarNomeDeMaterialExcluido() {

        Material salvo = salvarMaterial();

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
    void naoDeveListarMaterialExcluido() {

        Material salvo = salvarMaterial();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deveManterRegistroFisicoAposSoftDelete() {

        Material salvo = salvarMaterial();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM material " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", salvo.getId())
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    // TESTES DE CONTAGEM

    @Test
    void deveContarMateriaisCadastrados() {

        salvarMaterial();

        assertEquals(1L, repository.count());
    }

    @Test
    void naoDeveContarMaterialExcluido() {

        Material salvo = salvarMaterial();

        repository.deleteById(salvo.getId());
        repository.flush();

        entityManager.clear();

        assertEquals(0L, repository.count());
    }
}
