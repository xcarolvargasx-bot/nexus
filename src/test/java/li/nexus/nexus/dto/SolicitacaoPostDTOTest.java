
package li.nexus.nexus.dto;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class SolicitacaoPostDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private SolicitacaoPostDTO dto;

    @BeforeAll
    static void iniciarValidacao() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void finalizarValidacao() {
        factory.close();
    }

    @BeforeEach
    void configurar() {
        dto = new SolicitacaoPostDTO();

        dto.setClienteNome("Cliente Teste");
        dto.setGerenteNome("Gerente Teste");
        dto.setPedidoId(1L);
        dto.setDesconto(5);
        dto.setJustificativa("Desconto comercial");
    }

    @Test
    void deveAceitarSolicitacaoValida() {
        Set<ConstraintViolation<SolicitacaoPostDTO>> erros =
            validator.validate(dto);

        assertTrue(erros.isEmpty());
    }

    @Test
    void deveAceitarDescontoDeCincoPorCento() {
        dto.setDesconto(5);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarDescontoDeDezPorCento() {
        dto.setDesconto(10);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void naoDeveAceitarDescontoAcimaDeDezPorCento() {
        dto.setDesconto(11);

        Set<ConstraintViolation<SolicitacaoPostDTO>> erros =
            validator.validate(dto);

        assertEquals(1, erros.size());

        assertTrue(erros.stream().anyMatch(erro ->
            erro.getMessage().equals(
                "O desconto máximo permitido é 10%."
            )
        ));
    }

    @Test
    void naoDeveAceitarDescontoDeVintePorCento() {
        dto.setDesconto(20);

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void naoDeveAceitarDescontoNulo() {
        dto.setDesconto(null);

        Set<ConstraintViolation<SolicitacaoPostDTO>> erros =
            validator.validate(dto);

        assertEquals(1, erros.size());

        assertTrue(erros.stream().anyMatch(erro ->
            erro.getMessage().equals(
                "O desconto solicitado é obrigatório."
            )
        ));
    }

    @Test
    void naoDeveAceitarJustificativaVazia() {
        dto.setJustificativa("");

        Set<ConstraintViolation<SolicitacaoPostDTO>> erros =
            validator.validate(dto);

        assertEquals(1, erros.size());

        assertTrue(erros.stream().anyMatch(erro ->
            erro.getMessage().equals(
                "A justificativa é obrigatória."
            )
        ));
    }

    @Test
    void naoDeveAceitarJustificativaNula() {
        dto.setJustificativa(null);

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void naoDeveAceitarJustificativaApenasComEspacos() {
        dto.setJustificativa("   ");

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void deveIdentificarMultiplosErros() {
        dto.setDesconto(15);
        dto.setJustificativa("");

        Set<ConstraintViolation<SolicitacaoPostDTO>> erros =
            validator.validate(dto);

        assertEquals(2, erros.size());
    }
}