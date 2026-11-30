
package li.nexus.nexus.controller;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import li.nexus.nexus.dto.LoginRequest;
import li.nexus.nexus.dto.LoginResponse;
import li.nexus.nexus.exception.GlobalExceptionHandler;
import li.nexus.nexus.service.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    private static final String EMAIL = "gerente@email.com";

    private static final String JSON_LOGIN = """
        {
            "email": "gerente@email.com",
            "senha": "SenhaTeste123"
        }
        """;

    @BeforeEach
    void configurar() {

        SecurityContextHolder.clearContext();

        mockMvc = MockMvcBuilders
            .standaloneSetup(authController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveRealizarLoginComoGerente() throws Exception {

        LoginResponse response = new LoginResponse(
            EMAIL,
            "GERENTE"
        );

        when(authService.login(
                any(LoginRequest.class),
                any(HttpServletRequest.class),
                any(HttpServletResponse.class)))
            .thenReturn(response);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_LOGIN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(EMAIL))
            .andExpect(jsonPath("$.role").value("GERENTE"));

        verify(authService).login(
            argThat(dto ->
                EMAIL.equals(dto.email())
                && "SenhaTeste123".equals(dto.senha())
            ),
            any(HttpServletRequest.class),
            any(HttpServletResponse.class)
        );
    }

    @Test
    void deveRealizarLoginComoVendedor() throws Exception {

        LoginResponse response = new LoginResponse(
            "vendedor@email.com",
            "VENDEDOR"
        );

        when(authService.login(
                any(LoginRequest.class),
                any(HttpServletRequest.class),
                any(HttpServletResponse.class)))
            .thenReturn(response);

        String json = """
            {
                "email": "vendedor@email.com",
                "senha": "SenhaTeste123"
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email")
                .value("vendedor@email.com"))
            .andExpect(jsonPath("$.role")
                .value("VENDEDOR"));

        verify(authService).login(
            argThat(dto ->
                "vendedor@email.com".equals(dto.email())
            ),
            any(HttpServletRequest.class),
            any(HttpServletResponse.class)
        );
    }

    @Test
    void naoDeveRealizarLoginComCredenciaisInvalidas()
            throws Exception {

        when(authService.login(
                any(LoginRequest.class),
                any(HttpServletRequest.class),
                any(HttpServletResponse.class)))
            .thenThrow(new BadCredentialsException(
                "Credenciais invalidas"
            ));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_LOGIN))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void naoDeveRealizarLoginComUsuarioDesabilitado()
            throws Exception {

        when(authService.login(
                any(LoginRequest.class),
                any(HttpServletRequest.class),
                any(HttpServletResponse.class)))
            .thenThrow(new DisabledException(
                "Usuario desabilitado"
            ));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_LOGIN))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void naoDeveRealizarLoginComEmailVazio()
            throws Exception {

        String json = JSON_LOGIN.replace(
            EMAIL, ""
        );

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginComEmailNulo()
            throws Exception {

        String json = """
            {
                "email": null,
                "senha": "SenhaTeste123"
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginComEmailInvalido()
            throws Exception {

        String json = JSON_LOGIN.replace(
            EMAIL, "email-invalido"
        );

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginComEmailEmBranco()
            throws Exception {

        String json = JSON_LOGIN.replace(
            EMAIL, "   "
        );

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginComSenhaVazia()
            throws Exception {

        String json = JSON_LOGIN.replace(
            "SenhaTeste123", ""
        );

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginComSenhaNula()
            throws Exception {

        String json = """
            {
                "email": "gerente@email.com",
                "senha": null
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginComSenhaEmBranco()
            throws Exception {

        String json = JSON_LOGIN.replace(
            "SenhaTeste123", "   "
        );

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginComJsonVazio()
            throws Exception {

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveAceitarJsonInvalido()
            throws Exception {

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{json invalido}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginSemCorpoDaRequisicao()
            throws Exception {

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveExporSenhaNaResposta()
            throws Exception {

        when(authService.login(
                any(LoginRequest.class),
                any(HttpServletRequest.class),
                any(HttpServletResponse.class)))
            .thenReturn(new LoginResponse(
                EMAIL,
                "GERENTE"
            ));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_LOGIN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.senha").doesNotExist())
            .andExpect(jsonPath("$.senhaHash").doesNotExist())
            .andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.id").doesNotExist());
    }

    @Test
    void deveRetornarErroInternoQuandoOcorrerFalhaInesperada()
            throws Exception {

        when(authService.login(
                any(LoginRequest.class),
                any(HttpServletRequest.class),
                any(HttpServletResponse.class)))
            .thenThrow(new RuntimeException(
                "Falha inesperada"
            ));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_LOGIN))
            .andExpect(status().isInternalServerError());
    }

    @Test
    void deveRetornarTokenCsrf() {

        CsrfToken csrfToken = new DefaultCsrfToken(
            "X-CSRF-TOKEN",
            "_csrf",
            "token-teste-123"
        );

        Map<String, String> resultado =
            authController.csrf(csrfToken);

        assertEquals(
            "X-CSRF-TOKEN",
            resultado.get("headerName")
        );

        assertEquals(
            "token-teste-123",
            resultado.get("token")
        );

        assertEquals(2, resultado.size());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRealizarLogout() throws Exception {

        mockMvc.perform(post("/auth/logout"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        verifyNoInteractions(authService);
    }

    @Test
    void deveInvalidarSessaoAoRealizarLogout()
            throws Exception {

        MockHttpSession session = new MockHttpSession();

        session.setAttribute("usuario", EMAIL);

        mockMvc.perform(post("/auth/logout")
                .session(session))
            .andExpect(status().isNoContent());

        assertTrue(session.isInvalid());

        verifyNoInteractions(authService);
    }
}
