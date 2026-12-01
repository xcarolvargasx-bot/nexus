
package li.nexus.nexus.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.springframework.transaction.annotation.Transactional;

import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Gerente;

import li.nexus.nexus.enums.CategoriaCliente;
import li.nexus.nexus.enums.UserRole;

import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.repository.GerenteRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:securitytest;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.sql.init.mode=never",
    "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GerenteRepository gerenteRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String EMAIL_GERENTE =
        "gerente@email.com";

    private static final String SENHA_GERENTE =
        "Gerente@123456";

    private static final String EMAIL_VENDEDOR =
        "vendedor@email.com";

    private static final String SENHA_VENDEDOR =
        "Vendedor@123456";

    private static final String CNPJ =
        "12345678000195";

    @DynamicPropertySource
    static void configurarVendedor(
        DynamicPropertyRegistry registry
    ) {

        String hash = new BCryptPasswordEncoder()
            .encode(SENHA_VENDEDOR);

        registry.add(
            "app.security.vendedor.email",
            () -> EMAIL_VENDEDOR
        );

        registry.add(
            "app.security.vendedor.senha-hash",
            () -> hash
        );
    }

    @BeforeEach
    void configurar() {

        Gerente gerente = new Gerente();

        gerente.setNome("Gerente Teste");
        gerente.setEmail(EMAIL_GERENTE);
        gerente.setCpf("12345678909");
        gerente.setTelefone("48999999999");
        gerente.setRole(UserRole.GERENTE);

        gerente.setSenhaHash(
            passwordEncoder.encode(SENHA_GERENTE)
        );

        gerenteRepository.saveAndFlush(gerente);

        Cliente cliente = new Cliente();

        cliente.setNome("Cliente Teste");
        cliente.setCnpj(CNPJ);
        cliente.setEmail("cliente@email.com");
        cliente.setTelefone("48988888888");
        cliente.setLimite(5000.00);
        cliente.setCategoria(CategoriaCliente.BASICO);

        clienteRepository.saveAndFlush(cliente);
    }

    private String jsonLogin(
        String email,
        String senha
    ) {

        return """
            {
                "email": "%s",
                "senha": "%s"
            }
            """.formatted(email, senha);
    }

    private String jsonCliente() {

        return """
            {
                "nome": "Novo Cliente",
                "email": "novo@email.com",
                "telefone": "48977777777",
                "limite": 3000.00,
                "cnpj": "98765432000199",
                "categoria": "BASICO"
            }
            """;
    }

    private record DadosCsrf(
        MockHttpSession sessao,
        String header,
        String token
    ) {}

    private DadosCsrf obterCsrf(
        MockHttpSession sessao
    ) throws Exception {

        var requisicao = get("/auth/csrf");

        if (sessao != null) {
            requisicao.session(sessao);
        }

        MvcResult resultado = mockMvc.perform(requisicao)
            .andExpect(status().isOk())
            .andReturn();

        CsrfToken csrf = (CsrfToken) resultado
            .getRequest()
            .getAttribute(CsrfToken.class.getName());

        assertNotNull(csrf);

        MockHttpSession sessaoAtual =
            (MockHttpSession) resultado
                .getRequest()
                .getSession(false);

        assertNotNull(sessaoAtual);

        return new DadosCsrf(
            sessaoAtual,
            csrf.getHeaderName(),
            csrf.getToken()
        );
    }

    private MockHttpSession autenticar(
        String email,
        String senha,
        String role
    ) throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        MvcResult resultado = mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonLogin(email, senha))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.role").value(role))
        .andReturn();

        MockHttpSession sessao =
            (MockHttpSession) resultado
                .getRequest()
                .getSession(false);

        assertNotNull(sessao);

        return sessao;
    }

    private MockHttpSession autenticarGerente()
        throws Exception {

        return autenticar(
            EMAIL_GERENTE,
            SENHA_GERENTE,
            "GERENTE"
        );
    }

    private MockHttpSession autenticarVendedor()
        throws Exception {

        return autenticar(
            EMAIL_VENDEDOR,
            SENHA_VENDEDOR,
            "VENDEDOR"
        );
    }

    // TESTES DE ACESSO PUBLICO E CSRF

    @Test
    void devePermitirAcessoPublicoAoCsrf()
        throws Exception {

        mockMvc.perform(get("/auth/csrf"))
            .andExpect(status().isOk());
    }

    @Test
    void deveRetornarTokenCsrf()
        throws Exception {

        mockMvc.perform(get("/auth/csrf"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void deveRetornarNomeDoHeaderCsrf()
        throws Exception {

        mockMvc.perform(get("/auth/csrf"))
            .andExpect(status().isOk())
            .andExpect(
                jsonPath("$.headerName")
                    .value("X-CSRF-TOKEN")
            );
    }

    @Test
    void deveBloquearLoginSemCsrf()
        throws Exception {

        mockMvc.perform(
            post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(EMAIL_GERENTE, SENHA_GERENTE)
                )
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearLoginComCsrfInvalido()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), "token-invalido")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(EMAIL_GERENTE, SENHA_GERENTE)
                )
        )
        .andExpect(status().isForbidden());
    }

    // TESTES DE LOGIN

    @Test
    void deveRealizarLoginDoGerente()
        throws Exception {

        assertNotNull(autenticarGerente());
    }

    @Test
    void deveRealizarLoginDoVendedor()
        throws Exception {

        assertNotNull(autenticarVendedor());
    }

    @Test
    void deveRetornarEmailERoleDoGerente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(EMAIL_GERENTE, SENHA_GERENTE)
                )
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(EMAIL_GERENTE))
        .andExpect(jsonPath("$.role").value("GERENTE"))
        .andExpect(jsonPath("$.senha").doesNotExist())
        .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void deveRetornarEmailERoleDoVendedor()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(EMAIL_VENDEDOR, SENHA_VENDEDOR)
                )
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(EMAIL_VENDEDOR))
        .andExpect(jsonPath("$.role").value("VENDEDOR"))
        .andExpect(jsonPath("$.senha").doesNotExist())
        .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void deveRejeitarSenhaIncorretaDoGerente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(EMAIL_GERENTE, "SenhaIncorreta")
                )
        )
        .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRejeitarSenhaIncorretaDoVendedor()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(EMAIL_VENDEDOR, "SenhaIncorreta")
                )
        )
        .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRejeitarUsuarioInexistente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(
                        "inexistente@email.com",
                        SENHA_GERENTE
                    )
                )
        )
        .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRejeitarEmailInvalido()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin("email-invalido", SENHA_GERENTE)
                )
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarSenhaVazia()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonLogin(EMAIL_GERENTE, ""))
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarLoginSemCamposObrigatorios()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarJsonInvalido()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{")
        )
        .andExpect(status().isBadRequest());
    }

    // TESTES SEM AUTENTICACAO

    @Test
    void deveBloquearClientesSemLogin()
        throws Exception {

        mockMvc.perform(get("/clientes"))
            .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearGerentesSemLogin()
        throws Exception {

        mockMvc.perform(get("/gerentes"))
            .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearMateriaisSemLogin()
        throws Exception {

        mockMvc.perform(get("/materiais"))
            .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearPedidosSemLogin()
        throws Exception {

        mockMvc.perform(get("/pedidos"))
            .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearPagamentosSemLogin()
        throws Exception {

        mockMvc.perform(get("/pagamentos"))
            .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearItensSemLogin()
        throws Exception {

        mockMvc.perform(get("/itens"))
            .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearSolicitacoesSemLogin()
        throws Exception {

        mockMvc.perform(get("/solicitacoes"))
            .andExpect(status().isForbidden());
    }

    // TESTES DE PERMISSOES DO GERENTE

    @Test
    void devePermitirGerenteListarClientes()
        throws Exception {

        mockMvc.perform(
            get("/clientes")
                .session(autenticarGerente())
        )
        .andExpect(status().isOk());
    }

    @Test
    void devePermitirGerenteListarGerentes()
        throws Exception {

        mockMvc.perform(
            get("/gerentes")
                .session(autenticarGerente())
        )
        .andExpect(status().isOk());
    }

    @Test
    void devePermitirGerenteAcessarMateriais()
        throws Exception {

        mockMvc.perform(
            get("/materiais")
                .session(autenticarGerente())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirGerenteAcessarPedidos()
        throws Exception {

        mockMvc.perform(
            get("/pedidos")
                .session(autenticarGerente())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirGerenteAcessarPagamentos()
        throws Exception {

        mockMvc.perform(
            get("/pagamentos")
                .session(autenticarGerente())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirGerenteAcessarItens()
        throws Exception {

        mockMvc.perform(
            get("/itens")
                .session(autenticarGerente())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirGerenteAcessarSolicitacoes()
        throws Exception {

        mockMvc.perform(
            get("/solicitacoes")
                .session(autenticarGerente())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirGerenteCadastrarCliente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarGerente());

        mockMvc.perform(
            post("/clientes")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonCliente())
        )
        .andExpect(status().isOk());

        assertTrue(
            clienteRepository.existsByCnpj(
                "98765432000199"
            )
        );
    }

    @Test
    void devePermitirGerenteExcluirCliente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarGerente());

        mockMvc.perform(
            delete("/clientes/" + CNPJ)
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isOk());

        clienteRepository.flush();

        assertFalse(
            clienteRepository.existsByCnpj(CNPJ)
        );
    }

    @Test
    void devePermitirGerenteCadastrarMaterial()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarGerente());

        mockMvc.perform(
            post("/materiais")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nome": "Cimento Portland",
                        "quantidade": 100,
                        "valor": 35.90,
                        "descricao": "Saco de cimento"
                    }
                    """)
        )
        .andExpect(status().isOk());
    }

    // TESTES DE PERMISSOES DO VENDEDOR

    @Test
    void devePermitirVendedorListarClientes()
        throws Exception {

        mockMvc.perform(
            get("/clientes")
                .session(autenticarVendedor())
        )
        .andExpect(status().isOk());
    }

    @Test
    void devePermitirVendedorBuscarCliente()
        throws Exception {

        mockMvc.perform(
            get("/clientes/" + CNPJ)
                .session(autenticarVendedor())
        )
        .andExpect(status().isOk());
    }

    @Test
    void devePermitirVendedorConsultarMateriais()
        throws Exception {

        mockMvc.perform(
            get("/materiais")
                .session(autenticarVendedor())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirVendedorConsultarPedidos()
        throws Exception {

        mockMvc.perform(
            get("/pedidos")
                .session(autenticarVendedor())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirVendedorConsultarPagamentos()
        throws Exception {

        mockMvc.perform(
            get("/pagamentos")
                .session(autenticarVendedor())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirVendedorConsultarItens()
        throws Exception {

        mockMvc.perform(
            get("/itens")
                .session(autenticarVendedor())
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirVendedorCadastrarCliente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            post("/clientes")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonCliente())
        )
        .andExpect(status().isOk());

        assertTrue(
            clienteRepository.existsByCnpj(
                "98765432000199"
            )
        );
    }

    @Test
    void devePermitirVendedorAtualizarCliente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            patch("/clientes/" + CNPJ)
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nome": "Cliente Atualizado"
                    }
                    """)
        )
        .andExpect(status().isOk());
    }

    @Test
    void deveBloquearVendedorAoListarGerentes()
        throws Exception {

        mockMvc.perform(
            get("/gerentes")
                .session(autenticarVendedor())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoListarSolicitacoes()
        throws Exception {

        mockMvc.perform(
            get("/solicitacoes")
                .session(autenticarVendedor())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoCadastrarGerente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            post("/gerentes")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoCadastrarSolicitacao()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            post("/solicitacoes")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoCadastrarMaterial()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            post("/materiais")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoAtualizarMaterial()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            patch("/materiais/Cimento")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "quantidade": 50
                    }
                    """)
        )
        .andExpect(status().isForbidden());
    }

    // TESTES DE EXCLUSAO PELO VENDEDOR

    @Test
    void deveBloquearVendedorAoExcluirCliente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            delete("/clientes/" + CNPJ)
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isForbidden());

        assertTrue(
            clienteRepository.existsByCnpj(CNPJ)
        );
    }

    @Test
    void deveBloquearVendedorAoExcluirMaterial()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            delete("/materiais/Cimento")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoExcluirPedido()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            delete("/pedidos/1")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoExcluirPagamento()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            delete("/pagamentos/1")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoExcluirItem()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            delete("/itens/1")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoExcluirGerente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            delete("/gerentes/12345678909")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearVendedorAoExcluirSolicitacao()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            delete("/solicitacoes/1")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isForbidden());
    }

    // TESTES DE CSRF COM USUARIO AUTENTICADO

    @Test
    void deveBloquearCadastroSemCsrfMesmoAutenticado()
        throws Exception {

        mockMvc.perform(
            post("/clientes")
                .session(autenticarGerente())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonCliente())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearAtualizacaoSemCsrfMesmoAutenticado()
        throws Exception {

        mockMvc.perform(
            patch("/clientes/" + CNPJ)
                .session(autenticarGerente())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nome": "Cliente Alterado"
                    }
                    """)
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearExclusaoSemCsrfMesmoAutenticado()
        throws Exception {

        mockMvc.perform(
            delete("/clientes/" + CNPJ)
                .session(autenticarGerente())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirGetSemHeaderCsrf()
        throws Exception {

        mockMvc.perform(
            get("/clientes")
                .session(autenticarGerente())
        )
        .andExpect(status().isOk());
    }

    // TESTES DE SESSAO

    @Test
    void deveManterAutenticacaoNaSessao()
        throws Exception {

        MockHttpSession sessao = autenticarGerente();

        mockMvc.perform(
            get("/clientes").session(sessao)
        )
        .andExpect(status().isOk());

        mockMvc.perform(
            get("/gerentes").session(sessao)
        )
        .andExpect(status().isOk());
    }

    @Test
    void deveAlterarIdDaSessaoAposLogin()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        String idAnterior = csrf.sessao().getId();

        MvcResult resultado = mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(EMAIL_GERENTE, SENHA_GERENTE)
                )
        )
        .andExpect(status().isOk())
        .andReturn();

        String novoId = resultado
            .getRequest()
            .getSession(false)
            .getId();

        assertNotEquals(idAnterior, novoId);
    }

    @Test
    void naoDeveCompartilharAutenticacaoEntreSessoes()
        throws Exception {

        MockHttpSession sessao = autenticarGerente();

        mockMvc.perform(
            get("/clientes").session(sessao)
        )
        .andExpect(status().isOk());

        mockMvc.perform(
            get("/clientes")
                .session(new MockHttpSession())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveManterPermissoesSeparadasEntreUsuarios()
        throws Exception {

        MockHttpSession gerente = autenticarGerente();

        MockHttpSession vendedor = autenticarVendedor();

        mockMvc.perform(
            get("/gerentes").session(gerente)
        )
        .andExpect(status().isOk());

        mockMvc.perform(
            get("/gerentes").session(vendedor)
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void naoDeveAutenticarSessaoComLoginInvalido()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/login")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    jsonLogin(EMAIL_GERENTE, "SenhaIncorreta")
                )
        )
        .andExpect(status().isUnauthorized());

        mockMvc.perform(
            get("/clientes").session(csrf.sessao())
        )
        .andExpect(status().isForbidden());
    }

    // TESTES DE LOGOUT

    @Test
    void deveRealizarLogoutDoGerente()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarGerente());

        mockMvc.perform(
            post("/auth/logout")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isNoContent());
    }

    @Test
    void deveRealizarLogoutDoVendedor()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarVendedor());

        mockMvc.perform(
            post("/auth/logout")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isNoContent());
    }

    @Test
    void deveInvalidarSessaoAposLogout()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarGerente());

        mockMvc.perform(
            post("/auth/logout")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isNoContent());

        assertTrue(csrf.sessao().isInvalid());
    }

    @Test
    void deveBloquearAcessoAposLogout()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarGerente());

        mockMvc.perform(
            post("/auth/logout")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isNoContent());

        assertTrue(csrf.sessao().isInvalid());

        mockMvc.perform(get("/clientes"))
            .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearLogoutSemCsrf()
        throws Exception {

        mockMvc.perform(
            post("/auth/logout")
                .session(autenticarGerente())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearLogoutSemAutenticacao()
        throws Exception {

        DadosCsrf csrf = obterCsrf(null);

        mockMvc.perform(
            post("/auth/logout")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirNovoLoginAposLogout()
        throws Exception {

        DadosCsrf csrf = obterCsrf(autenticarGerente());

        mockMvc.perform(
            post("/auth/logout")
                .session(csrf.sessao())
                .header(csrf.header(), csrf.token())
        )
        .andExpect(status().isNoContent());

        MockHttpSession novaSessao = autenticarGerente();

        mockMvc.perform(
            get("/clientes").session(novaSessao)
        )
        .andExpect(status().isOk());
    }
}
