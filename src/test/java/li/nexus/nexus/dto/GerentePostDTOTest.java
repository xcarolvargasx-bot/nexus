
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

class GerentePostDTOTest {

    private static ValidatorFactory factory;

    private static Validator validator;

    private GerentePostDTO dto;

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

        dto = new GerentePostDTO(
            "Gerente Teste",
            "gerente@email.com",
            "5548999999999",
            "12345678909",
            "SenhaForte123!"
        );
    }

    @Test
    void deveAceitarGerenteValido() {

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

    @Test
    void deveAceitarNomeCompleto() {

        dto.setNome("Maria da Silva");

        assertTrue(validator.validate(dto).isEmpty());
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

        dto.setEmail("gerenteemail.com");

        verificarCampoInvalido("email");
    }

    @Test
    void deveRejeitarEmailSemDominio() {

        dto.setEmail("gerente@");

        verificarCampoInvalido("email");
    }

    @Test
    void deveRejeitarEmailSemUsuario() {

        dto.setEmail("@email.com");

        verificarCampoInvalido("email");
    }

    @Test
    void deveAceitarEmailValido() {

        dto.setEmail("gerente@empresa.com.br");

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
    void deveAceitarTelefoneValido() {

        dto.setTelefone("5548991234567");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarTelefoneSemCodigoDoPais() {

        dto.setTelefone("48991234567");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneComCodigoDoPaisInvalido() {

        dto.setTelefone("5448991234567");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneSemDDD() {

        dto.setTelefone("55991234567");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneComDDDInvalido() {

        dto.setTelefone("5508991234567");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneSemNonoDigito() {

        dto.setTelefone("554891234567");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneComPrefixoInvalido() {

        dto.setTelefone("5548891234567");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneComDigitosExcedentes() {

        dto.setTelefone("55489912345678");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneComPontuacao() {

        dto.setTelefone("+55 (48) 99123-4567");

        verificarCampoInvalido("telefone");
    }

    @Test
    void deveRejeitarTelefoneComLetras() {

        dto.setTelefone("554899123ABCD");

        verificarCampoInvalido("telefone");
    }

    // TESTES DO CPF

    @Test
    void deveRejeitarCpfNulo() {

        dto.setCpf(null);

        verificarCampoInvalido("cpf");
    }

    @Test
    void deveRejeitarCpfVazio() {

        dto.setCpf("");

        verificarCampoInvalido("cpf");
    }

    @Test
    void deveRejeitarCpfComApenasEspacos() {

        dto.setCpf("   ");

        verificarCampoInvalido("cpf");
    }

    @Test
    void deveRejeitarCpfComMenosDe11Digitos() {

        dto.setCpf("1234567890");

        verificarCampoInvalido("cpf");
    }

    @Test
    void deveRejeitarCpfComMaisDe11Digitos() {

        dto.setCpf("123456789090");

        verificarCampoInvalido("cpf");
    }

    @Test
    void deveRejeitarCpfComLetras() {

        dto.setCpf("123456789AB");

        verificarCampoInvalido("cpf");
    }

    @Test
    void deveRejeitarCpfComPontuacao() {

        dto.setCpf("123.456.789-09");

        verificarCampoInvalido("cpf");
    }

    @Test
    void deveRejeitarCpfComEspacos() {

        dto.setCpf("123456 78909");

        verificarCampoInvalido("cpf");
    }

    @Test
    void deveAceitarCpfCom11Digitos() {

        dto.setCpf("12345678909");

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DA SENHA

    @Test
    void deveRejeitarSenhaNula() {

        dto.setSenha(null);

        verificarCampoInvalido("senha");
    }

    @Test
    void deveRejeitarSenhaVazia() {

        dto.setSenha("");

        verificarCampoInvalido("senha");
    }

    @Test
    void deveRejeitarSenhaComApenasEspacos() {

        dto.setSenha(" ".repeat(12));

        verificarCampoInvalido("senha");
    }

    @Test
    void deveRejeitarSenhaComUmCaractere() {

        dto.setSenha("A");

        verificarCampoInvalido("senha");
    }

    @Test
    void deveRejeitarSenhaCom11Caracteres() {

        dto.setSenha("A".repeat(11));

        verificarCampoInvalido("senha");
    }

    @Test
    void deveAceitarSenhaCom12Caracteres() {

        dto.setSenha("Abcdef12345!");

        assertEquals(12, dto.getSenha().length());

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarSenhaComMaisDe12Caracteres() {

        dto.setSenha("SenhaMuitoForte123!");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarSenhaComCaracteresEspeciais() {

        dto.setSenha("Senha@123#$%!");

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DE MULTIPLOS CAMPOS

    @Test
    void deveRejeitarDtoComTodosOsCamposNulos() {

        GerentePostDTO dtoVazio =
            new GerentePostDTO();

        Set<ConstraintViolation<GerentePostDTO>> violacoes =
            validator.validate(dtoVazio);

        assertEquals(5, violacoes.size());

        Set<String> camposEsperados = Set.of(
            "nome",
            "email",
            "telefone",
            "cpf",
            "senha"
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
        dto.setTelefone("123");
        dto.setCpf("123");
        dto.setSenha("123");

        Set<ConstraintViolation<GerentePostDTO>> violacoes =
            validator.validate(dto);

        assertEquals(5, violacoes.size());

        verificarCampoInvalido("nome");
        verificarCampoInvalido("email");
        verificarCampoInvalido("telefone");
        verificarCampoInvalido("cpf");
        verificarCampoInvalido("senha");
    }

    // TESTES DAS MENSAGENS DE VALIDACAO

    @Test
    void deveRetornarMensagemCorretaParaNomeVazio() {

        dto.setNome("");

        verificarMensagem(
            "nome",
            "O nome do gerente não pode ser vazio."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaEmailInvalido() {

        dto.setEmail("email-invalido");

        verificarMensagem(
            "email",
            "O email do gerente deve ser um email válido."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaTelefoneInvalido() {

        dto.setTelefone("123");

        verificarMensagem(
            "telefone",
            "O telefone deve conter o código do país, DDD e celular com 9 dígitos, apenas números."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaCpfInvalido() {

        dto.setCpf("123");

        verificarMensagem(
            "cpf",
            "O CPF deve conter exatamente 11 números."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaSenhaCurta() {

        dto.setSenha("123");

        verificarMensagem(
            "senha",
            "A senha deve possuir pelo menos 12 caracteres."
        );
    }

    // METODOS AUXILIARES

    private void verificarCampoInvalido(String campo) {

        Set<ConstraintViolation<GerentePostDTO>> violacoes =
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

        Set<ConstraintViolation<GerentePostDTO>> violacoes =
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
