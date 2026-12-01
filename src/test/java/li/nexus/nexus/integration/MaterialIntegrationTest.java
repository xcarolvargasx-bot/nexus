
package li.nexus.nexus.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import li.nexus.nexus.dto.MaterialGetDTO;
import li.nexus.nexus.dto.MaterialPostDTO;
import li.nexus.nexus.entity.Material;

import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;

import li.nexus.nexus.mapper.MaterialMapperImpl;
import li.nexus.nexus.repository.MaterialRepository;
import li.nexus.nexus.service.MaterialService;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
@Import({
    MaterialService.class,
    MaterialMapperImpl.class
})
class MaterialIntegrationTest {

    @Autowired
    private MaterialService service;

    @Autowired
    private MaterialRepository repository;

    @Autowired
    private EntityManager entityManager;

    private MaterialPostDTO dto;

    private static final String NOME = "Cimento Portland";

    @BeforeEach
    void configurar() {

        dto = new MaterialPostDTO();

        dto.setNome(NOME);
        dto.setQuantidade(100);
        dto.setValor(new BigDecimal("35.90"));
        dto.setDescricao("Saco de cimento de 50 kg");
    }

    private void sincronizarBanco() {

        repository.flush();
        entityManager.clear();
    }

    private MaterialGetDTO cadastrarMaterial() {

        MaterialGetDTO resultado = service.saveMaterial(dto);

        sincronizarBanco();

        return resultado;
    }

    // TESTES DE CADASTRO

    @Test
    void deveCadastrarMaterialComSucesso() {

        MaterialGetDTO resultado = cadastrarMaterial();

        assertNotNull(resultado);
        assertEquals(NOME, resultado.getNome());

        assertTrue(repository.existsByNome(NOME));
    }

    @Test
    void devePersistirTodosOsDadosDoMaterial() {

        cadastrarMaterial();

        Material material = repository.findByNome(NOME);

        assertNotNull(material);
        assertNotNull(material.getId());

        assertEquals(dto.getNome(), material.getNome());
        assertEquals(dto.getQuantidade(), material.getQuantidade());

        assertEquals(
            0,
            dto.getValor().compareTo(material.getValor())
        );

        assertEquals(
            dto.getDescricao(),
            material.getDescricao()
        );
    }

    @Test
    void deveRetornarTodosOsDadosNoDTO() {

        MaterialGetDTO resultado = cadastrarMaterial();

        assertEquals(dto.getNome(), resultado.getNome());
        assertEquals(dto.getQuantidade(), resultado.getQuantidade());

        assertEquals(
            0,
            dto.getValor().compareTo(resultado.getValor())
        );

        assertEquals(
            dto.getDescricao(),
            resultado.getDescricao()
        );
    }

    @Test
    void deveGerarIdAutomaticamente() {

        cadastrarMaterial();

        assertNotNull(
            repository.findByNome(NOME).getId()
        );
    }

    @Test
    void deveRejeitarNomeDuplicado() {

        cadastrarMaterial();

        assertThrows(
            DataIntegrityViolationException.class,
            () -> {
                service.saveMaterial(dto);
                repository.flush();
            }
        );
    }

    // TESTES DE VALIDACAO DO NOME

    @Test
    void deveRejeitarNomeMuitoCurto() {

        dto.setNome("AB");

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarMaterial()
        );
    }

    @Test
    void deveRejeitarNomeComMaisDe100Caracteres() {

        dto.setNome("A".repeat(101));

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarMaterial()
        );
    }

    @Test
    void deveAceitarNomeCom100Caracteres() {

        dto.setNome("A".repeat(100));

        MaterialGetDTO resultado = cadastrarMaterial();

        assertEquals(100, resultado.getNome().length());

        assertTrue(
            repository.existsByNome(dto.getNome())
        );
    }

    // TESTES DE VALIDACAO DA QUANTIDADE

    @Test
    void deveRejeitarQuantidadeZero() {

        dto.setQuantidade(0);

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarMaterial()
        );
    }

    @Test
    void deveRejeitarQuantidadeNegativa() {

        dto.setQuantidade(-10);

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarMaterial()
        );
    }

    @Test
    void deveAceitarQuantidadeMinimaPositiva() {

        dto.setQuantidade(1);

        cadastrarMaterial();

        assertEquals(
            1,
            repository.findByNome(NOME).getQuantidade()
        );
    }

    @Test
    void deveAceitarQuantidadeNulaNaImplementacaoAtual() {

        dto.setQuantidade(null);

        cadastrarMaterial();

        assertNull(
            repository.findByNome(NOME).getQuantidade()
        );
    }

    // TESTES DE VALIDACAO DO VALOR

    @Test
    void deveRejeitarValorZero() {

        dto.setValor(BigDecimal.ZERO);

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarMaterial()
        );
    }

    @Test
    void deveRejeitarValorNegativo() {

        dto.setValor(new BigDecimal("-10.00"));

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarMaterial()
        );
    }

    @Test
    void deveAceitarValorDeUmCentavo() {

        dto.setValor(new BigDecimal("0.01"));

        cadastrarMaterial();

        assertEquals(
            0,
            new BigDecimal("0.01").compareTo(
                repository.findByNome(NOME).getValor()
            )
        );
    }

    @Test
    void deveAceitarValorNuloNaImplementacaoAtual() {

        dto.setValor(null);

        cadastrarMaterial();

        assertNull(
            repository.findByNome(NOME).getValor()
        );
    }

    // TESTES DE VALIDACAO DA DESCRICAO

    @Test
    void deveRejeitarDescricaoComMaisDe500Caracteres() {

        dto.setDescricao("A".repeat(501));

        assertThrows(
            ConstraintViolationException.class,
            () -> cadastrarMaterial()
        );
    }

    @Test
    void deveAceitarDescricaoCom500Caracteres() {

        dto.setDescricao("A".repeat(500));

        cadastrarMaterial();

        assertEquals(
            500,
            repository.findByNome(NOME)
                .getDescricao().length()
        );
    }

    @Test
    void deveAceitarDescricaoNulaNaImplementacaoAtual() {

        dto.setDescricao(null);

        cadastrarMaterial();

        assertNull(
            repository.findByNome(NOME).getDescricao()
        );
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarMaterialPorNome() {

        cadastrarMaterial();

        MaterialGetDTO resultado =
            service.getMaterialByNome(NOME);

        assertNotNull(resultado);
        assertEquals(NOME, resultado.getNome());
        assertEquals(100, resultado.getQuantidade());
    }

    @Test
    void deveLancarExceptionQuandoNomeNaoExiste() {

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.getMaterialByNome(
                "Material Inexistente"
            )
        );
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarMaterialCadastrado() {

        cadastrarMaterial();

        List<MaterialGetDTO> materiais =
            service.getMaterials();

        assertEquals(1, materiais.size());
        assertEquals(NOME, materiais.get(0).getNome());
    }

    @Test
    void deveListarMultiplosMateriais() {

        cadastrarMaterial();

        MaterialPostDTO segundo = new MaterialPostDTO();

        segundo.setNome("Areia");
        segundo.setQuantidade(200);
        segundo.setValor(new BigDecimal("25.00"));
        segundo.setDescricao("Areia para construcao");

        service.saveMaterial(segundo);

        sincronizarBanco();

        List<MaterialGetDTO> materiais =
            service.getMaterials();

        assertEquals(2, materiais.size());

        assertTrue(
            materiais.stream().anyMatch(
                m -> m.getNome().equals(NOME)
            )
        );

        assertTrue(
            materiais.stream().anyMatch(
                m -> m.getNome().equals("Areia")
            )
        );
    }

    @Test
    void deveLancarExceptionQuandoListaEstiverVazia() {

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getMaterials()
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarNomeDoMaterial() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setNome("Cimento Atualizado");

        MaterialGetDTO resultado =
            service.patchMaterial(NOME, atualizacao);

        sincronizarBanco();

        assertEquals(
            "Cimento Atualizado",
            resultado.getNome()
        );

        assertTrue(
            repository.existsByNome("Cimento Atualizado")
        );

        assertFalse(repository.existsByNome(NOME));
    }

    @Test
    void deveAtualizarQuantidadeDoMaterial() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setQuantidade(250);

        service.patchMaterial(NOME, atualizacao);

        sincronizarBanco();

        assertEquals(
            250,
            repository.findByNome(NOME).getQuantidade()
        );
    }

    @Test
    void deveAtualizarValorDoMaterial() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setValor(new BigDecimal("45.50"));

        service.patchMaterial(NOME, atualizacao);

        sincronizarBanco();

        assertEquals(
            0,
            new BigDecimal("45.50").compareTo(
                repository.findByNome(NOME).getValor()
            )
        );
    }

    @Test
    void deveAtualizarDescricaoDoMaterial() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setDescricao("Descricao atualizada");

        service.patchMaterial(NOME, atualizacao);

        sincronizarBanco();

        assertEquals(
            "Descricao atualizada",
            repository.findByNome(NOME).getDescricao()
        );
    }

    @Test
    void deveAtualizarTodosOsCampos() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setNome("Novo Cimento");
        atualizacao.setQuantidade(300);
        atualizacao.setValor(new BigDecimal("50.00"));
        atualizacao.setDescricao("Nova descricao");

        service.patchMaterial(NOME, atualizacao);

        sincronizarBanco();

        Material material =
            repository.findByNome("Novo Cimento");

        assertNotNull(material);
        assertEquals(300, material.getQuantidade());

        assertEquals(
            0,
            new BigDecimal("50.00")
                .compareTo(material.getValor())
        );

        assertEquals(
            "Nova descricao",
            material.getDescricao()
        );
    }

    @Test
    void devePreservarIdAoAtualizarMaterial() {

        cadastrarMaterial();

        Long idOriginal =
            repository.findByNome(NOME).getId();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setQuantidade(150);

        service.patchMaterial(NOME, atualizacao);

        sincronizarBanco();

        assertEquals(
            idOriginal,
            repository.findByNome(NOME).getId()
        );
    }

    @Test
    void devePreservarCamposNaoInformadosNaAtualizacao() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setQuantidade(500);

        service.patchMaterial(NOME, atualizacao);

        sincronizarBanco();

        Material material = repository.findByNome(NOME);

        assertEquals(NOME, material.getNome());
        assertEquals(500, material.getQuantidade());

        assertEquals(
            0,
            dto.getValor().compareTo(material.getValor())
        );

        assertEquals(
            dto.getDescricao(),
            material.getDescricao()
        );
    }

    @Test
    void deveIgnorarTodosOsCamposNulosNaAtualizacao() {

        cadastrarMaterial();

        service.patchMaterial(
            NOME,
            new MaterialPostDTO()
        );

        sincronizarBanco();

        Material material = repository.findByNome(NOME);

        assertEquals(dto.getNome(), material.getNome());
        assertEquals(dto.getQuantidade(), material.getQuantidade());

        assertEquals(
            0,
            dto.getValor().compareTo(material.getValor())
        );

        assertEquals(
            dto.getDescricao(),
            material.getDescricao()
        );
    }

    @Test
    void deveRejeitarAtualizacaoParaQuantidadeZero() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setQuantidade(0);

        assertThrows(
            ConstraintViolationException.class,
            () -> {
                service.patchMaterial(NOME, atualizacao);
                repository.flush();
            }
        );
    }

    @Test
    void deveRejeitarAtualizacaoParaQuantidadeNegativa() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setQuantidade(-10);

        assertThrows(
            ConstraintViolationException.class,
            () -> {
                service.patchMaterial(NOME, atualizacao);
                repository.flush();
            }
        );
    }

    @Test
    void deveRejeitarAtualizacaoParaValorNegativo() {

        cadastrarMaterial();

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setValor(new BigDecimal("-5.00"));

        assertThrows(
            ConstraintViolationException.class,
            () -> {
                service.patchMaterial(NOME, atualizacao);
                repository.flush();
            }
        );
    }

    @Test
    void deveLancarExceptionAoAtualizarMaterialInexistente() {

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setQuantidade(100);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.patchMaterial(
                "Material Inexistente",
                atualizacao
            )
        );
    }

    // TESTES DE EXCLUSAO

    @Test
    void deveExcluirMaterialComSucesso() {

        cadastrarMaterial();

        service.deleteMaterialByNome(NOME);

        sincronizarBanco();

        assertFalse(repository.existsByNome(NOME));
    }

    @Test
    void deveManterRegistroFisicoAposExclusao() {

        cadastrarMaterial();

        Long id = repository.findByNome(NOME).getId();

        service.deleteMaterialByNome(NOME);

        sincronizarBanco();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM material " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", id)
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void naoDeveBuscarMaterialExcluido() {

        cadastrarMaterial();

        service.deleteMaterialByNome(NOME);

        sincronizarBanco();

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.getMaterialByNome(NOME)
        );
    }

    @Test
    void naoDeveListarMaterialExcluido() {

        cadastrarMaterial();

        service.deleteMaterialByNome(NOME);

        sincronizarBanco();

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getMaterials()
        );
    }

    @Test
    void deveLancarExceptionAoExcluirMaterialInexistente() {

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.deleteMaterialByNome(
                "Material Inexistente"
            )
        );
    }

    @Test
    void naoDeveExcluirMesmoMaterialDuasVezes() {

        cadastrarMaterial();

        service.deleteMaterialByNome(NOME);

        sincronizarBanco();

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> service.deleteMaterialByNome(NOME)
        );
    }

    // TESTE DO FLUXO COMPLETO

    @Test
    void deveExecutarFluxoCompletoDoMaterial() {

        // Cadastro
        MaterialGetDTO cadastrado = cadastrarMaterial();

        assertEquals(NOME, cadastrado.getNome());

        // Busca
        MaterialGetDTO encontrado =
            service.getMaterialByNome(NOME);

        assertEquals(100, encontrado.getQuantidade());

        // Atualizacao
        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setQuantidade(250);
        atualizacao.setValor(new BigDecimal("40.00"));

        service.patchMaterial(NOME, atualizacao);

        sincronizarBanco();

        // Verificacao da atualizacao
        MaterialGetDTO atualizado =
            service.getMaterialByNome(NOME);

        assertEquals(250, atualizado.getQuantidade());

        assertEquals(
            0,
            new BigDecimal("40.00")
                .compareTo(atualizado.getValor())
        );

        // Listagem
        assertEquals(1, service.getMaterials().size());

        // Exclusao
        service.deleteMaterialByNome(NOME);

        sincronizarBanco();

        assertFalse(repository.existsByNome(NOME));
        assertEquals(0L, repository.count());
    }
}
