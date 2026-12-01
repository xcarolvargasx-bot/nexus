
package li.nexus.nexus.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import li.nexus.nexus.configuration.VendedorCredentialsProperties;
import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.enums.UserRole;
import li.nexus.nexus.repository.GerenteRepository;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never"
})
class ApplicationUserDetailsServiceTest {

    @Autowired
    private GerenteRepository repository;

    private ApplicationUserDetailsService service;
    private PasswordEncoder encoder;
    private DaoAuthenticationProvider provider;

    private Gerente gerente;

    private static final String EMAIL_GERENTE =
        "gerente@email.com";

    private static final String EMAIL_VENDEDOR =
        "vendedor@email.com";

    private static final String SENHA_GERENTE =
        "Gerente@123456";

    private static final String SENHA_VENDEDOR =
        "Vendedor@123456";

    @BeforeEach
    void configurar() {

        encoder = new BCryptPasswordEncoder();

        VendedorCredentialsProperties credenciais =
            new VendedorCredentialsProperties(
                EMAIL_VENDEDOR,
                encoder.encode(SENHA_VENDEDOR)
            );

        service = new ApplicationUserDetailsService(
            repository,
            credenciais
        );

        provider = new DaoAuthenticationProvider(service);

        provider.setPasswordEncoder(encoder);

        gerente = new Gerente();

        gerente.setNome("Gerente Teste");
        gerente.setEmail(EMAIL_GERENTE);
        gerente.setCpf("12345678909");
        gerente.setTelefone("48999999999");
        gerente.setRole(UserRole.GERENTE);
        gerente.setSenhaHash(
            encoder.encode(SENHA_GERENTE)
        );

        gerente = repository.saveAndFlush(gerente);
    }

    private Authentication autenticar(
        String email,
        String senha
    ) {

        return provider.authenticate(
            UsernamePasswordAuthenticationToken
                .unauthenticated(email, senha)
        );
    }

    private boolean possuiPermissao(
        UserDetails usuario,
        String permissao
    ) {

        return usuario.getAuthorities()
            .stream()
            .anyMatch(
                a -> a.getAuthority().equals(permissao)
            );
    }

    // TESTES DE IDENTIFICACAO DO GERENTE

    @Test
    void deveCarregarGerenteCadastrado() {

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_GERENTE);

        assertNotNull(usuario);
        assertEquals(EMAIL_GERENTE, usuario.getUsername());
    }

    @Test
    void deveCarregarGerenteComEmailMaiusculo() {

        UserDetails usuario =
            service.loadUserByUsername(
                EMAIL_GERENTE.toUpperCase()
            );

        assertEquals(
            EMAIL_GERENTE,
            usuario.getUsername()
        );
    }

    @Test
    void deveCarregarGerenteComEspacosNoEmail() {

        UserDetails usuario =
            service.loadUserByUsername(
                "  " + EMAIL_GERENTE + "  "
            );

        assertEquals(
            EMAIL_GERENTE,
            usuario.getUsername()
        );
    }

    @Test
    void deveCarregarGerenteComEmailMisto() {

        UserDetails usuario =
            service.loadUserByUsername(
                "GeReNtE@EmAiL.CoM"
            );

        assertEquals(
            EMAIL_GERENTE,
            usuario.getUsername()
        );
    }

    @Test
    void deveAtribuirRoleGerente() {

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_GERENTE);

        assertTrue(
            possuiPermissao(usuario, "ROLE_GERENTE")
        );
    }

    @Test
    void naoDeveAtribuirRoleVendedorAoGerente() {

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_GERENTE);

        assertFalse(
            possuiPermissao(usuario, "ROLE_VENDEDOR")
        );
    }

    @Test
    void deveRetornarSenhaCriptografadaDoGerente() {

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_GERENTE);

        assertEquals(
            gerente.getSenhaHash(),
            usuario.getPassword()
        );

        assertNotEquals(
            SENHA_GERENTE,
            usuario.getPassword()
        );
    }

    // TESTES DE IDENTIFICACAO DO VENDEDOR

    @Test
    void deveCarregarVendedorConfigurado() {

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_VENDEDOR);

        assertNotNull(usuario);

        assertEquals(
            EMAIL_VENDEDOR,
            usuario.getUsername()
        );
    }

    @Test
    void deveCarregarVendedorComEmailMaiusculo() {

        UserDetails usuario =
            service.loadUserByUsername(
                EMAIL_VENDEDOR.toUpperCase()
            );

        assertEquals(
            EMAIL_VENDEDOR,
            usuario.getUsername()
        );
    }

    @Test
    void deveCarregarVendedorComEspacosNoEmail() {

        UserDetails usuario =
            service.loadUserByUsername(
                "  " + EMAIL_VENDEDOR + "  "
            );

        assertEquals(
            EMAIL_VENDEDOR,
            usuario.getUsername()
        );
    }

    @Test
    void deveAtribuirRoleVendedor() {

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_VENDEDOR);

        assertTrue(
            possuiPermissao(usuario, "ROLE_VENDEDOR")
        );
    }

    @Test
    void naoDeveAtribuirRoleGerenteAoVendedor() {

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_VENDEDOR);

        assertFalse(
            possuiPermissao(usuario, "ROLE_GERENTE")
        );
    }

    @Test
    void deveCarregarVendedorSemCadastroNoBanco() {

        assertTrue(
            repository.findByEmailIgnoreCase(
                EMAIL_VENDEDOR
            ).isEmpty()
        );

        assertNotNull(
            service.loadUserByUsername(EMAIL_VENDEDOR)
        );
    }

    @Test
    void deveRetornarSenhaCriptografadaDoVendedor() {

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_VENDEDOR);

        assertNotEquals(
            SENHA_VENDEDOR,
            usuario.getPassword()
        );

        assertTrue(
            encoder.matches(
                SENHA_VENDEDOR,
                usuario.getPassword()
            )
        );
    }

    // TESTES DE USUARIOS INVALIDOS

    @Test
    void deveRejeitarEmailInexistente() {

        assertThrows(
            UsernameNotFoundException.class,
            () -> service.loadUserByUsername(
                "inexistente@email.com"
            )
        );
    }

    @Test
    void deveRejeitarEmailVazio() {

        assertThrows(
            UsernameNotFoundException.class,
            () -> service.loadUserByUsername("")
        );
    }

    @Test
    void deveRejeitarEmailSomenteComEspacos() {

        assertThrows(
            UsernameNotFoundException.class,
            () -> service.loadUserByUsername("   ")
        );
    }

    @Test
    void deveRetornarMensagemDeCredenciaisInvalidas() {

        UsernameNotFoundException exception =
            assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername(
                    "inexistente@email.com"
                )
            );

        assertEquals(
            "Credenciais inválidas.",
            exception.getMessage()
        );
    }

    @Test
    void deveRejeitarGerenteSemRole() {

        gerente.setRole(null);

        repository.saveAndFlush(gerente);

        assertThrows(
            UsernameNotFoundException.class,
            () -> service.loadUserByUsername(
                EMAIL_GERENTE
            )
        );
    }

    @Test
    void deveRejeitarGerenteSemSenhaHash() {

        gerente.setSenhaHash(null);

        repository.saveAndFlush(gerente);

        assertThrows(
            UsernameNotFoundException.class,
            () -> service.loadUserByUsername(
                EMAIL_GERENTE
            )
        );
    }

    @Test
    void deveRejeitarGerenteExcluido() {

        repository.deleteById(gerente.getId());
        repository.flush();

        assertThrows(
            UsernameNotFoundException.class,
            () -> service.loadUserByUsername(
                EMAIL_GERENTE
            )
        );
    }

    // TESTES DAS CREDENCIAIS DO VENDEDOR

    @Test
    void deveRejeitarVendedorComEmailNaoConfigurado() {

        ApplicationUserDetailsService novoService =
            new ApplicationUserDetailsService(
                repository,
                new VendedorCredentialsProperties(
                    null,
                    encoder.encode(SENHA_VENDEDOR)
                )
            );

        assertThrows(
            UsernameNotFoundException.class,
            () -> novoService.loadUserByUsername(
                EMAIL_VENDEDOR
            )
        );
    }

    @Test
    void deveRejeitarVendedorComEmailVazio() {

        ApplicationUserDetailsService novoService =
            new ApplicationUserDetailsService(
                repository,
                new VendedorCredentialsProperties(
                    "",
                    encoder.encode(SENHA_VENDEDOR)
                )
            );

        assertThrows(
            UsernameNotFoundException.class,
            () -> novoService.loadUserByUsername(
                EMAIL_VENDEDOR
            )
        );
    }

    @Test
    void deveRejeitarVendedorComSenhaHashNula() {

        ApplicationUserDetailsService novoService =
            new ApplicationUserDetailsService(
                repository,
                new VendedorCredentialsProperties(
                    EMAIL_VENDEDOR,
                    null
                )
            );

        assertThrows(
            UsernameNotFoundException.class,
            () -> novoService.loadUserByUsername(
                EMAIL_VENDEDOR
            )
        );
    }

    @Test
    void deveRejeitarVendedorComSenhaHashVazia() {

        ApplicationUserDetailsService novoService =
            new ApplicationUserDetailsService(
                repository,
                new VendedorCredentialsProperties(
                    EMAIL_VENDEDOR,
                    ""
                )
            );

        assertThrows(
            UsernameNotFoundException.class,
            () -> novoService.loadUserByUsername(
                EMAIL_VENDEDOR
            )
        );
    }

    @Test
    void deveCarregarGerenteMesmoSemVendedorConfigurado() {

        ApplicationUserDetailsService novoService =
            new ApplicationUserDetailsService(
                repository,
                new VendedorCredentialsProperties(
                    null,
                    null
                )
            );

        UserDetails usuario =
            novoService.loadUserByUsername(
                EMAIL_GERENTE
            );

        assertTrue(
            possuiPermissao(usuario, "ROLE_GERENTE")
        );
    }

    @Test
    void devePriorizarVendedorQuandoEmailsForemIguais() {

        gerente.setEmail(EMAIL_VENDEDOR);

        repository.saveAndFlush(gerente);

        UserDetails usuario =
            service.loadUserByUsername(EMAIL_VENDEDOR);

        assertTrue(
            possuiPermissao(usuario, "ROLE_VENDEDOR")
        );

        assertFalse(
            possuiPermissao(usuario, "ROLE_GERENTE")
        );
    }

    // TESTES DE AUTENTICACAO REAL

    @Test
    void deveAutenticarGerenteComSenhaCorreta() {

        Authentication resultado =
            autenticar(
                EMAIL_GERENTE,
                SENHA_GERENTE
            );

        assertTrue(resultado.isAuthenticated());

        assertEquals(
            EMAIL_GERENTE,
            resultado.getName()
        );
    }

    @Test
    void deveAutenticarVendedorComSenhaCorreta() {

        Authentication resultado =
            autenticar(
                EMAIL_VENDEDOR,
                SENHA_VENDEDOR
            );

        assertTrue(resultado.isAuthenticated());

        assertEquals(
            EMAIL_VENDEDOR,
            resultado.getName()
        );
    }

    @Test
    void deveRejeitarSenhaIncorretaDoGerente() {

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                EMAIL_GERENTE,
                "SenhaIncorreta"
            )
        );
    }

    @Test
    void deveRejeitarSenhaIncorretaDoVendedor() {

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                EMAIL_VENDEDOR,
                "SenhaIncorreta"
            )
        );
    }

    @Test
    void deveRejeitarAutenticacaoDeUsuarioInexistente() {

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                "inexistente@email.com",
                SENHA_GERENTE
            )
        );
    }

    @Test
    void deveRejeitarAutenticacaoComSenhaVazia() {

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                EMAIL_GERENTE,
                ""
            )
        );
    }

    @Test
    void deveRejeitarSenhaDoVendedorNoGerente() {

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                EMAIL_GERENTE,
                SENHA_VENDEDOR
            )
        );
    }

    @Test
    void deveRejeitarSenhaDoGerenteNoVendedor() {

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                EMAIL_VENDEDOR,
                SENHA_GERENTE
            )
        );
    }

    @Test
    void deveAutenticarComEmailMaiusculo() {

        Authentication resultado =
            autenticar(
                EMAIL_GERENTE.toUpperCase(),
                SENHA_GERENTE
            );

        assertTrue(resultado.isAuthenticated());
    }

    @Test
    void deveAutenticarComEspacosNoEmail() {

        Authentication resultado =
            autenticar(
                "  " + EMAIL_GERENTE + "  ",
                SENHA_GERENTE
            );

        assertTrue(resultado.isAuthenticated());
    }

    @Test
    void deveRejeitarSenhaComEspacosAdicionais() {

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                EMAIL_GERENTE,
                SENHA_GERENTE + " "
            )
        );
    }

    @Test
    void deveRejeitarSenhaComMaiusculasDiferentes() {

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                EMAIL_GERENTE,
                SENHA_GERENTE.toUpperCase()
            )
        );
    }

    @Test
    void deveRejeitarAutenticacaoDeGerenteExcluido() {

        repository.deleteById(gerente.getId());
        repository.flush();

        assertThrows(
            BadCredentialsException.class,
            () -> autenticar(
                EMAIL_GERENTE,
                SENHA_GERENTE
            )
        );
    }

    @Test
    void deveAutenticarGerenteComRoleCorreta() {

        Authentication resultado =
            autenticar(
                EMAIL_GERENTE,
                SENHA_GERENTE
            );

        assertTrue(
            resultado.getAuthorities()
                .stream()
                .anyMatch(
                    a -> a.getAuthority()
                        .equals("ROLE_GERENTE")
                )
        );
    }

    @Test
    void deveAutenticarVendedorComRoleCorreta() {

        Authentication resultado =
            autenticar(
                EMAIL_VENDEDOR,
                SENHA_VENDEDOR
            );

        assertTrue(
            resultado.getAuthorities()
                .stream()
                .anyMatch(
                    a -> a.getAuthority()
                        .equals("ROLE_VENDEDOR")
                )
        );
    }

    // TESTES DE CRIPTOGRAFIA

    @Test
    void deveCriptografarSenhaComBCrypt() {

        String hash = encoder.encode(SENHA_GERENTE);

        assertNotNull(hash);
        assertNotEquals(SENHA_GERENTE, hash);
        assertTrue(hash.startsWith("$2"));
    }

    @Test
    void deveValidarSenhaCorretaComBCrypt() {

        assertTrue(
            encoder.matches(
                SENHA_GERENTE,
                gerente.getSenhaHash()
            )
        );
    }

    @Test
    void deveRejeitarSenhaIncorretaComBCrypt() {

        assertFalse(
            encoder.matches(
                "SenhaIncorreta",
                gerente.getSenhaHash()
            )
        );
    }

    @Test
    void deveGerarHashesDiferentesParaMesmaSenha() {

        String primeiro =
            encoder.encode(SENHA_GERENTE);

        String segundo =
            encoder.encode(SENHA_GERENTE);

        assertNotEquals(primeiro, segundo);

        assertTrue(
            encoder.matches(SENHA_GERENTE, primeiro)
        );

        assertTrue(
            encoder.matches(SENHA_GERENTE, segundo)
        );
    }
}
