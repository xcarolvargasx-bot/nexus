
package li.nexus.nexus.dto;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import li.nexus.nexus.enums.CategoriaCliente;

class ClientePostDTOTest {

    private static ValidatorFactory factory;

    private static Validator validator;

    private ClientePostDTO dto;

    @BeforeAll
    static void iniciarValidador() {

        factory = Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    @AfterAll
    static void fecharValidador() {

        factory.close();
    }

    @BeforeEach
    void configurar() {

        dto = new ClientePostDTO(
            "Cliente Teste",
            "cliente@email.com",
            "5548999999999",
            5000.00,
            "12345678000195",
            CategoriaCliente.BASICO
        );
    }

    @Test
    void deveAceitarClienteValido() {

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarClienteVip() {

        dto.setCategoria(CategoriaCliente.VIP);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarClienteBasico() {

        dto.setCategoria(CategoriaCliente.BASICO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO NOME

    @Test
    void deveRejeitarNomeNulo() {

        dto.setNome(null);

        verificarCampoInvalido("nome");
    }

    @Test
    void deveRejeitarNomeVazio() {

        dto.setNome("");

        verificarCampoInvalido("nome");
    }

    @Test
    void deveRejeitarNomeComApenasEspacos() {

        dto.setNome("   ");

        verificarCampoInvalido("nome");
    }

    // TESTES DO EMAIL

    @Test
    void deveRejeitarEmailNulo() {

        dto.setEmail(null);

        verificarCampoInvalido("email");
    }

    @Test
    void deveRejeitarEmailVazio() {

        dto.setEmail("");

        verificarCampoInvalido("email");
    }

    @Test
    void deveRejeitarEmailComApenasEspacos() {

        dto.setEmail("   ");

        verificarCampoInvalido("email");
    }

    @Test
    void deveRejeitarEmailSemArroba() {

        dto.setEmail("clienteemail.com");

        verificarCampoInvalido("email");
    }

    @Test
    void deveRejeitarEmailSemDominio() {

        dto.setEmail("cliente@");

        verificarCampoInvalido("email");
    }

    @Test
    void deveRejeitarEmailSemUsuario() {

        dto.setEmail("@email.com");

        verificarCampoInvalido("email");
    }

    @Test
    void deveAceitarEmailValido() {

        dto.setEmail("contato@empresa.com.br");

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO TELEFONE

    @Test
    void deveRejeitarTelefoneNulo() {

        dto.setTelefone(null);

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneVazio() {

        dto.setTelefone("");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneComApenasEspacos() {

        dto.setTelefone("   ");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveAceitarTelefoneNumerico() {

        dto.setTelefone("48999999999");

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO LIMITE DE CREDITO

    @Test
    void deveRejeitarLimiteNulo() {

        dto.setLimite(null);

        verificarCampoInvalido("limite");
    }

    @Test
    void deveRejeitarLimiteIgualAZero() {

        dto.setLimite(0.0);

        verificarCampoInvalido("limite");
    }

    @Test
    void deveRejeitarLimiteNegativo() {

        dto.setLimite(-100.0);

        verificarCampoInvalido("limite");
    }

    @Test
    void deveAceitarLimitePositivo() {

        dto.setLimite(10000.00);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarLimiteDeUmCentavo() {

        dto.setLimite(0.01);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO CNPJ

    @Test
    void deveRejeitarCnpjNulo() {

        dto.setCnpj(null);

        verificarCampoInvalido("cnpj");
    }

    @Test
    void deveRejeitarCnpjVazio() {

        dto.setCnpj("");

        verificarCampoInvalido("cnpj");
    }

    @Test
    void deveRejeitarCnpjComApenasEspacos() {

        dto.setCnpj("   ");

        verificarCampoInvalido("cnpj");
    }

    @Test
    void deveRejeitarCnpjComMenosDe14Digitos() {

        dto.setCnpj("1234567800019");

        verificarCampoInvalido("cnpj");
    }

    @Test
    void deveRejeitarCnpjComMaisDe14Digitos() {

        dto.setCnpj("123456780001950");

        verificarCampoInvalido("cnpj");
    }

    @Test
    void deveRejeitarCnpjComLetras() {

        dto.setCnpj("123456780001AB");

        verificarCampoInvalido("cnpj");
    }

    @Test
    void deveRejeitarCnpjComPontuacao() {

        dto.setCnpj("12.345.678/0001-95");

        verificarCampoInvalido("cnpj");
    }

    @Test
    void deveRejeitarCnpjComEspacos() {

        dto.setCnpj("12345678 000195");

        verificarCampoInvalido("cnpj");
    }

    @Test
    void deveAceitarCnpjCom14Digitos() {

        dto.setCnpj("12345678000195");

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DA CATEGORIA

    @Test
    void deveRejeitarCategoriaNula() {

        dto.setCategoria(null);

        verificarCampoInvalido("categoria");
    }

    // TESTES DE MULTIPLOS CAMPOS

    @Test
    void deveRejeitarDtoComTodosOsCamposNulos() {

        ClientePostDTO dtoVazio = new ClientePostDTO();

        Set<ConstraintViolation<ClientePostDTO>> violacoes =
            validator.validate(dtoVazio);

        assertEquals(6, violacoes.size());

        Set<String> camposEsperados = Set.of(
            "nome",
            "email",
            "telefone",
            "limite",
            "cnpj",
            "categoria"
        );

        for (String campo : camposEsperados) {

            assertTrue(
                violacoes.stream().anyMatch(
                    violacao -> violacao.getPropertyPath()
                        .toString().equals(campo)
                )
            );
        }
    }

    @Test
    void deveIdentificarMultiplosCamposInvalidos() {

        dto.setNome("");
        dto.setEmail("email-invalido");
        dto.setLimite(-500.0);

        Set<ConstraintViolation<ClientePostDTO>> violacoes =
            validator.validate(dto);

        assertEquals(3, violacoes.size());

        verificarCampoInvalido("nome");
        verificarCampoInvalido("email");
        verificarCampoInvalido("limite");
    }

    // TESTES DAS MENSAGENS DE VALIDACAO

    @Test
    void deveRetornarMensagemCorretaParaNomeVazio() {

        dto.setNome("");

        verificarMensagem(
            "nome",
            "O nome do cliente não pode ser vazio."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaEmailInvalido() {

        dto.setEmail("email-invalido");

        verificarMensagem(
            "email",
            "O email do cliente deve ser um email válido."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaLimiteNegativo() {

        dto.setLimite(-100.0);

        verificarMensagem(
            "limite",
            "O limite de crédito do cliente deve ser maior que zero"
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaCnpjInvalido() {

        dto.setCnpj("123");

        verificarMensagem(
            "cnpj",
            "O CNPJ deve conter exatamente 14 números."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaCategoriaNula() {

        dto.setCategoria(null);

        verificarMensagem(
            "categoria",
            "A categoria do cliente não pode ser nula."
        );
    }

    // METODOS AUXILIARES

    private void verificarCampoInvalido(String campo) {

        Set<ConstraintViolation<ClientePostDTO>> violacoes =
            validator.validate(dto);

        assertTrue(
            violacoes.stream().anyMatch(
                violacao -> violacao.getPropertyPath()
                    .toString().equals(campo)
            ),
            "Era esperada uma violacao no campo: " + campo
        );
    }

    private void verificarMensagem(
        String campo,
        String mensagem
    ) {

        Set<ConstraintViolation<ClientePostDTO>> violacoes =
            validator.validate(dto);

        assertTrue(
            violacoes.stream().anyMatch(
                violacao ->
                    violacao.getPropertyPath()
                        .toString().equals(campo)
                    && violacao.getMessage().equals(mensagem)
            ),
            "Mensagem de validacao nao encontrada: " + mensagem
        );
    }
}