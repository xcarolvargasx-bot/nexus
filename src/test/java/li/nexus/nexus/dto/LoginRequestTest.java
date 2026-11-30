
package li.nexus.nexus.dto;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class LoginRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void iniciarValidador() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void fecharValidador() {
        factory.close();
    }

    // TESTES DE LOGIN VALIDO

    @Test
    void deveAceitarLoginValido() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            "SenhaForte123!"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarLoginDeVendedor() {
        LoginRequest dto = new LoginRequest(
            "vendedor@email.com",
            "SenhaVendedor123"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO EMAIL

    @Test
    void deveRejeitarEmailNulo() {
        LoginRequest dto = new LoginRequest(
            null,
            "SenhaForte123!"
        );

        verificarCampoInvalido(dto, "email");
    }

    @Test
    void deveRejeitarEmailVazio() {
        LoginRequest dto = new LoginRequest(
            "",
            "SenhaForte123!"
        );

        verificarCampoInvalido(dto, "email");
    }

    @Test
    void deveRejeitarEmailComApenasEspacos() {
        LoginRequest dto = new LoginRequest(
            "   ",
            "SenhaForte123!"
        );

        verificarCampoInvalido(dto, "email");
    }

    @Test
    void deveRejeitarEmailSemArroba() {
        LoginRequest dto = new LoginRequest(
            "gerenteemail.com",
            "SenhaForte123!"
        );

        verificarCampoInvalido(dto, "email");
    }

    @Test
    void deveRejeitarEmailSemDominio() {
        LoginRequest dto = new LoginRequest(
            "gerente@",
            "SenhaForte123!"
        );

        verificarCampoInvalido(dto, "email");
    }

    @Test
    void deveRejeitarEmailSemUsuario() {
        LoginRequest dto = new LoginRequest(
            "@email.com",
            "SenhaForte123!"
        );

        verificarCampoInvalido(dto, "email");
    }

    @Test
    void deveRejeitarEmailComEspacos() {
        LoginRequest dto = new LoginRequest(
            "gerente teste@email.com",
            "SenhaForte123!"
        );

        verificarCampoInvalido(dto, "email");
    }

    @Test
    void deveAceitarEmailComDominioBrasileiro() {
        LoginRequest dto = new LoginRequest(
            "gerente@empresa.com.br",
            "SenhaForte123!"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarEmailComNumeros() {
        LoginRequest dto = new LoginRequest(
            "gerente123@email.com",
            "SenhaForte123!"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarEmailComLetrasMaiusculas() {
        LoginRequest dto = new LoginRequest(
            "GERENTE@EMAIL.COM",
            "SenhaForte123!"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarEmailComPonto() {
        LoginRequest dto = new LoginRequest(
            "gerente.teste@email.com",
            "SenhaForte123!"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DA SENHA

    @Test
    void deveRejeitarSenhaNula() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            null
        );

        verificarCampoInvalido(dto, "senha");
    }

    @Test
    void deveRejeitarSenhaVazia() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            ""
        );

        verificarCampoInvalido(dto, "senha");
    }

    @Test
    void deveRejeitarSenhaComApenasEspacos() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            "   "
        );

        verificarCampoInvalido(dto, "senha");
    }

    @Test
    void deveRejeitarSenhaComApenasTabulacao() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            "\t"
        );

        verificarCampoInvalido(dto, "senha");
    }

    @Test
    void deveAceitarSenhaComUmCaractereNaValidacaoAtual() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            "A"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarSenhaCom12Caracteres() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            "Abcdef12345!"
        );

        assertEquals(12, dto.senha().length());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarSenhaComCaracteresEspeciais() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            "Senha@123#$%!"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarSenhaComNumeros() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            "123456789012"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarSenhaComEspacosEntreCaracteres() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            "Minha senha segura"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DE MULTIPLOS CAMPOS

    @Test
    void deveRejeitarTodosOsCamposNulos() {
        LoginRequest dto = new LoginRequest(null, null);

        Set<ConstraintViolation<LoginRequest>> violacoes =
            validator.validate(dto);

        assertEquals(2, violacoes.size());

        verificarCampoInvalido(dto, "email");
        verificarCampoInvalido(dto, "senha");
    }

    @Test
    void deveRejeitarTodosOsCamposVazios() {
        LoginRequest dto = new LoginRequest("", "");

        verificarCampoInvalido(dto, "email");
        verificarCampoInvalido(dto, "senha");
    }

    @Test
    void deveIdentificarEmailESenhaInvalidos() {
        LoginRequest dto = new LoginRequest(
            "email-invalido",
            ""
        );

        Set<ConstraintViolation<LoginRequest>> violacoes =
            validator.validate(dto);

        assertEquals(2, violacoes.size());

        verificarCampoInvalido(dto, "email");
        verificarCampoInvalido(dto, "senha");
    }

    // TESTES DAS MENSAGENS DE VALIDACAO

    @Test
    void deveRetornarMensagemCorretaParaEmailNulo() {
        LoginRequest dto = new LoginRequest(
            null,
            "SenhaForte123!"
        );

        verificarMensagem(
            dto,
            "email",
            "O e-mail é obrigatório."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaEmailInvalido() {
        LoginRequest dto = new LoginRequest(
            "email-invalido",
            "SenhaForte123!"
        );

        verificarMensagem(
            dto,
            "email",
            "Informe um e-mail válido."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaSenhaNula() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            null
        );

        verificarMensagem(
            dto,
            "senha",
            "A senha é obrigatória."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaSenhaVazia() {
        LoginRequest dto = new LoginRequest(
            "gerente@email.com",
            ""
        );

        verificarMensagem(
            dto,
            "senha",
            "A senha é obrigatória."
        );
    }

    // METODOS AUXILIARES

    private void verificarCampoInvalido(
        LoginRequest dto,
        String campo
    ) {
        Set<ConstraintViolation<LoginRequest>> violacoes =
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
        LoginRequest dto,
        String campo,
        String mensagem
    ) {
        Set<ConstraintViolation<LoginRequest>> violacoes =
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
