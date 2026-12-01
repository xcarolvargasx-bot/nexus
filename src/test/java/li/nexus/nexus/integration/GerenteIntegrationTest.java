
package li.nexus.nexus.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import li.nexus.nexus.dto.GerenteGetDTO;
import li.nexus.nexus.dto.GerentePostDTO;
import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.enums.UserRole;

import li.nexus.nexus.exception.CPFJaCadastradoException;
import li.nexus.nexus.exception.CPFNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;

import li.nexus.nexus.mapper.GerenteMapperImpl;
import li.nexus.nexus.repository.GerenteRepository;
import li.nexus.nexus.service.GerenteService;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
@Import({
    GerenteService.class,
    GerenteMapperImpl.class,
    GerenteIntegrationTest.ConfiguracaoTeste.class
})
class GerenteIntegrationTest {

    @TestConfiguration
    static class ConfiguracaoTeste {

        @Bean
        PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }
    }

    @Autowired
    private GerenteService service;

    @Autowired
    private GerenteRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private GerentePostDTO dto;

    private static final String CPF = "12345678909";
    private static final String SENHA = "SenhaTeste123!";

    @BeforeEach
    void configurar() {

        dto = new GerentePostDTO();

        dto.setNome("Gerente Teste");
        dto.setEmail("gerente@email.com");
        dto.setTelefone("48999999999");
        dto.setCpf(CPF);
        dto.setSenha(SENHA);
    }

    private void sincronizarBanco() {

        repository.flush();
        entityManager.clear();
    }

    private GerenteGetDTO cadastrarGerente() {

        GerenteGetDTO resultado = service.saveGerente(dto);

        sincronizarBanco();

        return resultado;
    }

    // TESTES DE CADASTRO

    @Test
    void deveCadastrarGerenteComSucesso() {

        GerenteGetDTO resultado = cadastrarGerente();

        assertNotNull(resultado);
        assertEquals("Gerente Teste", resultado.getNome());
        assertEquals(CPF, resultado.getCpf());

        assertTrue(repository.existsByCpf(CPF));
    }

    @Test
    void devePersistirTodosOsDadosDoGerente() {

        cadastrarGerente();

        Gerente gerente = repository.findByCpf(CPF);

        assertNotNull(gerente);
        assertNotNull(gerente.getId());

        assertEquals(dto.getNome(), gerente.getNome());
        assertEquals(dto.getEmail(), gerente.getEmail());
        assertEquals(dto.getTelefone(), gerente.getTelefone());
        assertEquals(dto.getCpf(), gerente.getCpf());
        assertEquals(UserRole.GERENTE, gerente.getRole());

        assertTrue(
            passwordEncoder.matches(
                SENHA,
                gerente.getSenhaHash()
            )
        );
    }

    @Test
    void deveRetornarTodosOsDadosPublicosNoDTO() {

        GerenteGetDTO resultado = cadastrarGerente();

        assertEquals(dto.getNome(), resultado.getNome());
        assertEquals(dto.getEmail(), resultado.getEmail());
        assertEquals(dto.getTelefone(), resultado.getTelefone());
        assertEquals(dto.getCpf(), resultado.getCpf());
    }

    @Test
    void deveGerarIdAutomaticamente() {

        cadastrarGerente();

        assertNotNull(
            repository.findByCpf(CPF).getId()
        );
    }

    @Test
    void deveRejeitarCpfDuplicado() {

        cadastrarGerente();

        dto.setNome("Outro Gerente");
        dto.setEmail("outro@email.com");

        assertThrows(
            CPFJaCadastradoException.class,
            () -> service.saveGerente(dto)
        );
    }

    @Test
    void deveRejeitarNomeDuplicadoNoBanco() {

        cadastrarGerente();

        dto.setCpf("98765432100");
        dto.setEmail("outro@email.com");

        assertThrows(
            DataIntegrityViolationException.class,
            () -> {
                service.saveGerente(dto);
                repository.flush();
            }
        );
    }

    @Test
    void deveAceitarEmailDuplicadoNaValidacaoAtual() {

        cadastrarGerente();

        dto.setCpf("98765432100");
        dto.setNome("Segundo Gerente");

        service.saveGerente(dto);

        sincronizarBanco();

        assertEquals(2L, repository.count());
    }

    // TESTES DE SENHA E PERFIL

    @Test
    void deveCriptografarSenhaAoCadastrar() {

        cadastrarGerente();

        Gerente gerente = repository.findByCpf(CPF);

        assertNotNull(gerente.getSenhaHash());

        assertNotEquals(
            SENHA,
            gerente.getSenhaHash()
        );
    }

    @Test
    void deveValidarSenhaCorretaComBCrypt() {

        cadastrarGerente();

        Gerente gerente = repository.findByCpf(CPF);

        assertTrue(
            passwordEncoder.matches(
                SENHA,
                gerente.getSenhaHash()
            )
        );
    }

    @Test
    void deveRejeitarSenhaIncorretaComBCrypt() {

        cadastrarGerente();

        Gerente gerente = repository.findByCpf(CPF);

        assertFalse(
            passwordEncoder.matches(
                "SenhaIncorreta123",
                gerente.getSenhaHash()
            )
        );
    }

    @Test
    void deveGerarHashesDiferentesParaMesmaSenha() {

        cadastrarGerente();

        String primeiroHash =
            repository.findByCpf(CPF).getSenhaHash();

        dto.setNome("Segundo Gerente");
        dto.setCpf("98765432100");
        dto.setEmail("segundo@email.com");

        service.saveGerente(dto);

        sincronizarBanco();

        String segundoHash = repository
            .findByCpf("98765432100")
            .getSenhaHash();

        assertNotEquals(primeiroHash, segundoHash);

        assertTrue(
            passwordEncoder.matches(SENHA, primeiroHash)
        );

        assertTrue(
            passwordEncoder.matches(SENHA, segundoHash)
        );
    }

    @Test
    void deveDefinirPerfilGerenteAutomaticamente() {

        cadastrarGerente();

        assertEquals(
            UserRole.GERENTE,
            repository.findByCpf(CPF).getRole()
        );
    }

    // TESTES DE VALIDACAO DA ENTIDADE

    @Test
    void deveRejeitarNomeMuitoCurto() {

        dto.setNome("AB");

        assertThrows(
            ConstraintViolationException.class,
            () -> service.saveGerente(dto)
        );
    }

    @Test
    void deveRejeitarEmailInvalido() {

        dto.setEmail("email-invalido");

        assertThrows(
            ConstraintViolationException.class,
            () -> service.saveGerente(dto)
        );
    }

    @Test
    void deveRejeitarCpfComMenosDe11Digitos() {

        dto.setCpf("1234567890");

        assertThrows(
            ConstraintViolationException.class,
            () -> service.saveGerente(dto)
        );
    }

    @Test
    void deveRejeitarTelefoneComCodigoDoPaisNaEntidadeAtual() {

        dto.setTelefone("5548999999999");

        assertThrows(
            ConstraintViolationException.class,
            () -> service.saveGerente(dto)
        );
    }

    // TESTES DE BUSCA

    @Test
    void deveBuscarGerentePorCpf() {

        cadastrarGerente();

        GerenteGetDTO resultado =
            service.getGerenteByCpf(CPF);

        assertNotNull(resultado);
        assertEquals(CPF, resultado.getCpf());
        assertEquals("Gerente Teste", resultado.getNome());
    }

    @Test
    void deveLancarExceptionQuandoCpfNaoExiste() {

        assertThrows(
            CPFNaoEncontradoException.class,
            () -> service.getGerenteByCpf("99999999999")
        );
    }

    @Test
    void deveBuscarGerentePorEmailIgnorandoMaiusculas() {

        cadastrarGerente();

        Gerente gerente = repository
            .findByEmailIgnoreCase("GERENTE@EMAIL.COM")
            .orElseThrow();

        assertEquals(CPF, gerente.getCpf());
    }

    // TESTES DE LISTAGEM

    @Test
    void deveListarGerenteCadastrado() {

        cadastrarGerente();

        List<GerenteGetDTO> gerentes =
            service.getGerentes();

        assertEquals(1, gerentes.size());
        assertEquals(CPF, gerentes.get(0).getCpf());
    }

    @Test
    void deveListarMultiplosGerentes() {

        cadastrarGerente();

        dto.setNome("Segundo Gerente");
        dto.setCpf("98765432100");
        dto.setEmail("segundo@email.com");

        service.saveGerente(dto);

        sincronizarBanco();

        List<GerenteGetDTO> gerentes =
            service.getGerentes();

        assertEquals(2, gerentes.size());

        assertTrue(
            gerentes.stream().anyMatch(
                g -> g.getCpf().equals(CPF)
            )
        );

        assertTrue(
            gerentes.stream().anyMatch(
                g -> g.getCpf().equals("98765432100")
            )
        );
    }

    @Test
    void deveLancarExceptionQuandoListaEstiverVazia() {

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getGerentes()
        );
    }

    // TESTES DE ATUALIZACAO

    @Test
    void deveAtualizarNomeDoGerente() {

        cadastrarGerente();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setNome("Gerente Atualizado");

        GerenteGetDTO resultado =
            service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        assertEquals(
            "Gerente Atualizado",
            resultado.getNome()
        );

        assertEquals(
            "Gerente Atualizado",
            repository.findByCpf(CPF).getNome()
        );
    }

    @Test
    void deveAtualizarEmailDoGerente() {

        cadastrarGerente();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setEmail("novo@email.com");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        assertEquals(
            "novo@email.com",
            repository.findByCpf(CPF).getEmail()
        );
    }

    @Test
    void deveAtualizarTelefoneDoGerente() {

        cadastrarGerente();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setTelefone("48977777777");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        assertEquals(
            "48977777777",
            repository.findByCpf(CPF).getTelefone()
        );
    }

    @Test
    void deveAtualizarCpfNaImplementacaoAtual() {

        cadastrarGerente();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setCpf("98765432100");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        assertFalse(repository.existsByCpf(CPF));

        assertTrue(
            repository.existsByCpf("98765432100")
        );
    }

    @Test
    void devePreservarIdAoAtualizarGerente() {

        cadastrarGerente();

        Long idOriginal =
            repository.findByCpf(CPF).getId();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setNome("Novo Nome");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        assertEquals(
            idOriginal,
            repository.findByCpf(CPF).getId()
        );
    }

    @Test
    void devePreservarPerfilAoAtualizarGerente() {

        cadastrarGerente();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setNome("Novo Nome");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        assertEquals(
            UserRole.GERENTE,
            repository.findByCpf(CPF).getRole()
        );
    }

    @Test
    void devePreservarHashAoAtualizarGerente() {

        cadastrarGerente();

        String hashOriginal =
            repository.findByCpf(CPF).getSenhaHash();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setNome("Novo Nome");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        assertEquals(
            hashOriginal,
            repository.findByCpf(CPF).getSenhaHash()
        );
    }

    @Test
    void deveIgnorarNovaSenhaNaImplementacaoAtual() {

        cadastrarGerente();

        String hashOriginal =
            repository.findByCpf(CPF).getSenhaHash();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setSenha("NovaSenhaTeste123!");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        String hashAtual =
            repository.findByCpf(CPF).getSenhaHash();

        assertEquals(hashOriginal, hashAtual);

        assertTrue(
            passwordEncoder.matches(SENHA, hashAtual)
        );

        assertFalse(
            passwordEncoder.matches(
                "NovaSenhaTeste123!",
                hashAtual
            )
        );
    }

    @Test
    void devePreservarCamposNaoInformadosNaAtualizacao() {

        cadastrarGerente();

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setNome("Novo Nome");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        Gerente gerente = repository.findByCpf(CPF);

        assertEquals("Novo Nome", gerente.getNome());
        assertEquals(dto.getEmail(), gerente.getEmail());
        assertEquals(dto.getTelefone(), gerente.getTelefone());
        assertEquals(dto.getCpf(), gerente.getCpf());
    }

    @Test
    void deveIgnorarTodosOsCamposNulosNaAtualizacao() {

        cadastrarGerente();

        service.patchGerente(CPF, new GerentePostDTO());

        sincronizarBanco();

        Gerente gerente = repository.findByCpf(CPF);

        assertEquals(dto.getNome(), gerente.getNome());
        assertEquals(dto.getEmail(), gerente.getEmail());
        assertEquals(dto.getTelefone(), gerente.getTelefone());
        assertEquals(dto.getCpf(), gerente.getCpf());
        assertEquals(UserRole.GERENTE, gerente.getRole());

        assertTrue(
            passwordEncoder.matches(
                SENHA,
                gerente.getSenhaHash()
            )
        );
    }

    @Test
    void deveLancarExceptionAoAtualizarGerenteInexistente() {

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setNome("Novo Nome");

        assertThrows(
            CPFNaoEncontradoException.class,
            () -> service.patchGerente(
                "99999999999",
                atualizacao
            )
        );
    }

    // TESTES DE EXCLUSAO

    @Test
    void deveExcluirGerenteComSucesso() {

        cadastrarGerente();

        service.deleteGerenteByCpf(CPF);

        sincronizarBanco();

        assertFalse(repository.existsByCpf(CPF));
    }

    @Test
    void deveManterRegistroFisicoAposExclusao() {

        cadastrarGerente();

        Long id = repository.findByCpf(CPF).getId();

        service.deleteGerenteByCpf(CPF);

        sincronizarBanco();

        Number quantidade = (Number) entityManager
            .createNativeQuery(
                "SELECT COUNT(*) FROM gerente " +
                "WHERE id = :id AND inativo = true"
            )
            .setParameter("id", id)
            .getSingleResult();

        assertEquals(1L, quantidade.longValue());
    }

    @Test
    void naoDeveBuscarGerenteExcluido() {

        cadastrarGerente();

        service.deleteGerenteByCpf(CPF);

        sincronizarBanco();

        assertThrows(
            CPFNaoEncontradoException.class,
            () -> service.getGerenteByCpf(CPF)
        );
    }

    @Test
    void naoDeveBuscarGerenteExcluidoPorEmail() {

        cadastrarGerente();

        service.deleteGerenteByCpf(CPF);

        sincronizarBanco();

        assertTrue(
            repository.findByEmailIgnoreCase(
                "gerente@email.com"
            ).isEmpty()
        );
    }

    @Test
    void naoDeveListarGerenteExcluido() {

        cadastrarGerente();

        service.deleteGerenteByCpf(CPF);

        sincronizarBanco();

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> service.getGerentes()
        );
    }

    @Test
    void deveLancarExceptionAoExcluirGerenteInexistente() {

        assertThrows(
            CPFNaoEncontradoException.class,
            () -> service.deleteGerenteByCpf("99999999999")
        );
    }

    @Test
    void naoDeveExcluirMesmoGerenteDuasVezes() {

        cadastrarGerente();

        service.deleteGerenteByCpf(CPF);

        sincronizarBanco();

        assertThrows(
            CPFNaoEncontradoException.class,
            () -> service.deleteGerenteByCpf(CPF)
        );
    }

    // TESTE DO FLUXO COMPLETO

    @Test
    void deveExecutarFluxoCompletoDoGerente() {

        // Cadastro
        GerenteGetDTO cadastrado = cadastrarGerente();

        assertEquals(CPF, cadastrado.getCpf());

        // Busca
        GerenteGetDTO encontrado =
            service.getGerenteByCpf(CPF);

        assertEquals("Gerente Teste", encontrado.getNome());

        // Verificacao da senha
        Gerente gerente = repository.findByCpf(CPF);

        assertTrue(
            passwordEncoder.matches(
                SENHA,
                gerente.getSenhaHash()
            )
        );

        // Atualizacao
        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setNome("Gerente Atualizado");
        atualizacao.setEmail("atualizado@email.com");

        service.patchGerente(CPF, atualizacao);

        sincronizarBanco();

        // Verificacao da atualizacao
        GerenteGetDTO atualizado =
            service.getGerenteByCpf(CPF);

        assertEquals(
            "Gerente Atualizado",
            atualizado.getNome()
        );

        assertEquals(
            "atualizado@email.com",
            atualizado.getEmail()
        );

        // Listagem
        assertEquals(1, service.getGerentes().size());

        // Exclusao
        service.deleteGerenteByCpf(CPF);

        sincronizarBanco();

        assertFalse(repository.existsByCpf(CPF));
        assertEquals(0L, repository.count());
    }
}
