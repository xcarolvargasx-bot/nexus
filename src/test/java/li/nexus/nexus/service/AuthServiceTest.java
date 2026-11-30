
package li.nexus.nexus.service;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.same;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import li.nexus.nexus.dto.LoginRequest;
import li.nexus.nexus.dto.LoginResponse;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private SecurityContextRepository securityContextRepository;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private AuthService authService;

    private LoginRequest loginRequest;

    @BeforeEach
    void configurar() {
        SecurityContextHolder.clearContext();

        loginRequest = new LoginRequest(
            "gerente@email.com",
            "senha123"
        );
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    private Authentication criarAutenticacao(
            String email, String role) {

        return new UsernamePasswordAuthenticationToken(
            email,
            null,
            List.of(new SimpleGrantedAuthority(role))
        );
    }

    @Test
    void deveAutenticarGerente() {

        Authentication authentication =
            criarAutenticacao(
                "gerente@email.com",
                "ROLE_GERENTE"
            );

        when(authenticationManager.authenticate(any()))
            .thenReturn(authentication);

        LoginResponse resultado =
            authService.login(loginRequest, request, response);

        assertNotNull(resultado);
        assertEquals("gerente@email.com", resultado.email());
        assertEquals("GERENTE", resultado.role());

        verify(authenticationManager).authenticate(any());
    }

    @Test
    void deveAutenticarVendedor() {

        LoginRequest vendedor = new LoginRequest(
            "vendedor@email.com",
            "senha123"
        );

        Authentication authentication =
            criarAutenticacao(
                "vendedor@email.com",
                "ROLE_VENDEDOR"
            );

        when(authenticationManager.authenticate(any()))
            .thenReturn(authentication);

        LoginResponse resultado =
            authService.login(vendedor, request, response);

        assertNotNull(resultado);
        assertEquals("vendedor@email.com", resultado.email());
        assertEquals("VENDEDOR", resultado.role());
    }

    @Test
    void naoDeveAutenticarComSenhaIncorreta() {

        LoginRequest loginInvalido = new LoginRequest(
            "gerente@email.com",
            "senhaErrada"
        );

        when(authenticationManager.authenticate(any()))
            .thenThrow(
                new BadCredentialsException(
                    "Credenciais inválidas"
                )
            );

        assertThrows(
            BadCredentialsException.class,
            () -> authService.login(
                loginInvalido, request, response
            )
        );

        verifyNoInteractions(securityContextRepository);
        verifyNoInteractions(request);
    }

    @Test
    void naoDeveAutenticarEmailInexistente() {

        LoginRequest loginInvalido = new LoginRequest(
            "inexistente@email.com",
            "senha123"
        );

        when(authenticationManager.authenticate(any()))
            .thenThrow(
                new BadCredentialsException(
                    "Credenciais inválidas"
                )
            );

        assertThrows(
            BadCredentialsException.class,
            () -> authService.login(
                loginInvalido, request, response
            )
        );

        verifyNoInteractions(securityContextRepository);
    }

    @Test
    void deveCriarSessaoAoAutenticar() {

        Authentication authentication =
            criarAutenticacao(
                "gerente@email.com",
                "ROLE_GERENTE"
            );

        when(authenticationManager.authenticate(any()))
            .thenReturn(authentication);

        authService.login(loginRequest, request, response);

        verify(request).getSession(true);
    }

    @Test
    void deveAlterarIdDaSessaoAoAutenticar() {

        Authentication authentication =
            criarAutenticacao(
                "gerente@email.com",
                "ROLE_GERENTE"
            );

        when(authenticationManager.authenticate(any()))
            .thenReturn(authentication);

        authService.login(loginRequest, request, response);

        verify(request).changeSessionId();
    }

    @Test
    void deveSalvarContextoDeSeguranca() {

        Authentication authentication =
            criarAutenticacao(
                "gerente@email.com",
                "ROLE_GERENTE"
            );

        when(authenticationManager.authenticate(any()))
            .thenReturn(authentication);

        authService.login(loginRequest, request, response);

        SecurityContext contexto =
            SecurityContextHolder.getContext();

        assertSame(
            authentication,
            contexto.getAuthentication()
        );

        verify(securityContextRepository).saveContext(
            same(contexto),
            same(request),
            same(response)
        );
    }

    @Test
    void deveEnviarCredenciaisCorretasParaAutenticacao() {

        Authentication authentication =
            criarAutenticacao(
                "gerente@email.com",
                "ROLE_GERENTE"
            );

        when(authenticationManager.authenticate(any()))
            .thenReturn(authentication);

        authService.login(loginRequest, request, response);

        verify(authenticationManager).authenticate(
            argThat(credenciais ->
                "gerente@email.com".equals(
                    credenciais.getPrincipal()
                )
                &&
                "senha123".equals(
                    credenciais.getCredentials()
                )
                &&
                !credenciais.isAuthenticated()
            )
        );
    }

    @Test
    void deveRemoverPrefixoRoleDaResposta() {

        Authentication authentication =
            criarAutenticacao(
                "gerente@email.com",
                "ROLE_GERENTE"
            );

        when(authenticationManager.authenticate(any()))
            .thenReturn(authentication);

        LoginResponse resultado =
            authService.login(loginRequest, request, response);

        assertEquals("GERENTE", resultado.role());
        assertFalse(resultado.role().startsWith("ROLE_"));
    }

    @Test
    void naoDeveAutenticarQuandoCredenciaisForemRejeitadas() {

        when(authenticationManager.authenticate(any()))
            .thenThrow(
                new BadCredentialsException(
                    "Credenciais inválidas"
                )
            );

        assertThrows(
            BadCredentialsException.class,
            () -> authService.login(
                loginRequest, request, response
            )
        );

        assertNull(
            SecurityContextHolder
                .getContext()
                .getAuthentication()
        );

        verify(request, never()).changeSessionId();
    }
}
