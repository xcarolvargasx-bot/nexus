
package li.nexus.nexus.dto;

import java.math.BigDecimal;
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

class MaterialPostDTOTest {

    private static ValidatorFactory factory;

    private static Validator validator;

    private MaterialPostDTO dto;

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

        dto = new MaterialPostDTO(
            "Cimento Portland",
            100,
            new BigDecimal("35.90"),
            "Saco de cimento de 50 kg"
        );
    }

    @Test
    void deveAceitarMaterialValido() {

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
    void deveRejeitarNomeComTabulacao() {

        dto.setNome("\t");

        verificarCampoInvalido("nome");
    }

    @Test
    void deveAceitarNomeComNumeros() {

        dto.setNome("Parafuso 10mm");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarNomeComAcentos() {

        dto.setNome("Aço galvanizado");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarNomeComUmCaractereNaValidacaoAtual() {

        dto.setNome("A");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarNomeAcimaDe100CaracteresNaValidacaoAtual() {

        dto.setNome("A".repeat(101));

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DA QUANTIDADE

    @Test
    void deveRejeitarQuantidadeNula() {

        dto.setQuantidade(null);

        verificarCampoInvalido("quantidade");
    }

    @Test
    void deveRejeitarQuantidadeIgualAZero() {

        dto.setQuantidade(0);

        verificarCampoInvalido("quantidade");
    }

    @Test
    void deveRejeitarQuantidadeNegativa() {

        dto.setQuantidade(-10);

        verificarCampoInvalido("quantidade");
    }

    @Test
    void deveAceitarQuantidadePositiva() {

        dto.setQuantidade(500);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarQuantidadeMinima() {

        dto.setQuantidade(1);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarQuantidadeMaximaDoTipoInteger() {

        dto.setQuantidade(Integer.MAX_VALUE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO VALOR

    @Test
    void deveRejeitarValorNulo() {

        dto.setValor(null);

        verificarCampoInvalido("valor");
    }

    @Test
    void deveRejeitarValorIgualAZero() {

        dto.setValor(BigDecimal.ZERO);

        verificarCampoInvalido("valor");
    }

    @Test
    void deveRejeitarValorZeroComCasasDecimais() {

        dto.setValor(new BigDecimal("0.00"));

        verificarCampoInvalido("valor");
    }

    @Test
    void deveRejeitarValorNegativo() {

        dto.setValor(new BigDecimal("-35.90"));

        verificarCampoInvalido("valor");
    }

    @Test
    void deveRejeitarValorNegativoDeUmCentavo() {

        dto.setValor(new BigDecimal("-0.01"));

        verificarCampoInvalido("valor");
    }

    @Test
    void deveAceitarValorPositivo() {

        dto.setValor(new BigDecimal("150.50"));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarValorDeUmCentavo() {

        dto.setValor(new BigDecimal("0.01"));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarValorInteiroPositivo() {

        dto.setValor(new BigDecimal("100"));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarValorComMaisDeDuasCasasDecimais() {

        dto.setValor(new BigDecimal("35.9999"));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarValorInferiorAUmCentavo() {

        dto.setValor(new BigDecimal("0.001"));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarValorElevado() {

        dto.setValor(
            new BigDecimal("999999999.99")
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DA DESCRICAO

    @Test
    void deveRejeitarDescricaoNula() {

        dto.setDescricao(null);

        verificarCampoInvalido("descricao");
    }

    @Test
    void deveRejeitarDescricaoVazia() {

        dto.setDescricao("");

        verificarCampoInvalido("descricao");
    }

    @Test
    void deveRejeitarDescricaoComApenasEspacos() {

        dto.setDescricao("   ");

        verificarCampoInvalido("descricao");
    }

    @Test
    void deveRejeitarDescricaoComTabulacao() {

        dto.setDescricao("\t");

        verificarCampoInvalido("descricao");
    }

    @Test
    void deveAceitarDescricaoValida() {

        dto.setDescricao(
            "Material utilizado na construcao civil."
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarDescricaoCom500Caracteres() {

        dto.setDescricao("A".repeat(500));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarDescricaoAcimaDe500CaracteresNaValidacaoAtual() {

        dto.setDescricao("A".repeat(501));

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DE MULTIPLOS CAMPOS

    @Test
    void deveRejeitarDtoComTodosOsCamposNulos() {

        MaterialPostDTO dtoVazio =
            new MaterialPostDTO();

        Set<ConstraintViolation<MaterialPostDTO>> violacoes =
            validator.validate(dtoVazio);

        assertEquals(4, violacoes.size());

        Set<String> camposEsperados = Set.of(
            "nome",
            "quantidade",
            "valor",
            "descricao"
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
    void deveIdentificarTodosOsCamposInvalidos() {

        dto.setNome("");
        dto.setQuantidade(-1);
        dto.setValor(new BigDecimal("-10.00"));
        dto.setDescricao("");

        Set<ConstraintViolation<MaterialPostDTO>> violacoes =
            validator.validate(dto);

        assertEquals(4, violacoes.size());

        verificarCampoInvalido("nome");
        verificarCampoInvalido("quantidade");
        verificarCampoInvalido("valor");
        verificarCampoInvalido("descricao");
    }

    @Test
    void deveAceitarValoresMinimosValidos() {

        dto.setNome("A");
        dto.setQuantidade(1);
        dto.setValor(new BigDecimal("0.01"));
        dto.setDescricao("A");

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DAS MENSAGENS DE VALIDACAO

    @Test
    void deveRetornarMensagemCorretaParaNomeVazio() {

        dto.setNome("");

        verificarMensagem(
            "nome",
            "O nome do material não pode ser vazio."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaQuantidadeNula() {

        dto.setQuantidade(null);

        verificarMensagem(
            "quantidade",
            "A quantidade do material não pode ser nula."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaQuantidadeNegativa() {

        dto.setQuantidade(-1);

        verificarMensagem(
            "quantidade",
            "A quantidade do material deve ser maior que zero."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaValorNulo() {

        dto.setValor(null);

        verificarMensagem(
            "valor",
            "O valor do material não pode ser vazio."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaValorNegativo() {

        dto.setValor(new BigDecimal("-10.00"));

        verificarMensagem(
            "valor",
            "O valor do material deve ser maior que zero."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaDescricaoVazia() {

        dto.setDescricao("");

        verificarMensagem(
            "descricao",
            "A descrição do material não pode ser vazio"
        );
    }

    // METODOS AUXILIARES

    private void verificarCampoInvalido(String campo) {

        Set<ConstraintViolation<MaterialPostDTO>> violacoes =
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

        Set<ConstraintViolation<MaterialPostDTO>> violacoes =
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
