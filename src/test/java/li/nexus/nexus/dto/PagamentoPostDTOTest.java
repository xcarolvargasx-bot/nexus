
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
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.enums.FormaPagamento;

class PagamentoPostDTOTest {

    private static ValidatorFactory factory;

    private static Validator validator;

    private PagamentoPostDTO dto;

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

        dto = new PagamentoPostDTO(
            EstadoPagamento.PENDENTE,
            FormaPagamento.PIX
        );
    }

    @Test
    void deveAceitarPagamentoValido() {

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO ESTADO DO PAGAMENTO

    @Test
    void deveRejeitarEstadoPagamentoNulo() {

        dto.setEstadoPagamento(null);

        verificarCampoInvalido("estadoPagamento");
    }

    @Test
    void deveAceitarEstadoPago() {

        dto.setEstadoPagamento(EstadoPagamento.PAGO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarEstadoPendente() {

        dto.setEstadoPagamento(EstadoPagamento.PENDENTE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarEstadoCancelado() {

        dto.setEstadoPagamento(EstadoPagamento.CANCELADO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DA FORMA DE PAGAMENTO

    @Test
    void deveRejeitarFormaPagamentoNula() {

        dto.setFormaPagamento(null);

        verificarCampoInvalido("formaPagamento");
    }

    @Test
    void deveAceitarPagamentoPorLimite() {

        dto.setFormaPagamento(FormaPagamento.LIMITE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoPorDinheiro() {

        dto.setFormaPagamento(FormaPagamento.DINHEIRO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoPorPix() {

        dto.setFormaPagamento(FormaPagamento.PIX);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DAS COMBINACOES DE PAGAMENTO

    @Test
    void deveAceitarPagamentoPagoPorLimite() {

        dto.setEstadoPagamento(EstadoPagamento.PAGO);
        dto.setFormaPagamento(FormaPagamento.LIMITE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoPagoPorDinheiro() {

        dto.setEstadoPagamento(EstadoPagamento.PAGO);
        dto.setFormaPagamento(FormaPagamento.DINHEIRO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoPagoPorPix() {

        dto.setEstadoPagamento(EstadoPagamento.PAGO);
        dto.setFormaPagamento(FormaPagamento.PIX);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoPendentePorLimite() {

        dto.setEstadoPagamento(EstadoPagamento.PENDENTE);
        dto.setFormaPagamento(FormaPagamento.LIMITE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoPendentePorDinheiro() {

        dto.setEstadoPagamento(EstadoPagamento.PENDENTE);
        dto.setFormaPagamento(FormaPagamento.DINHEIRO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoPendentePorPix() {

        dto.setEstadoPagamento(EstadoPagamento.PENDENTE);
        dto.setFormaPagamento(FormaPagamento.PIX);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoCanceladoPorLimite() {

        dto.setEstadoPagamento(EstadoPagamento.CANCELADO);
        dto.setFormaPagamento(FormaPagamento.LIMITE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoCanceladoPorDinheiro() {

        dto.setEstadoPagamento(EstadoPagamento.CANCELADO);
        dto.setFormaPagamento(FormaPagamento.DINHEIRO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoCanceladoPorPix() {

        dto.setEstadoPagamento(EstadoPagamento.CANCELADO);
        dto.setFormaPagamento(FormaPagamento.PIX);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DE MULTIPLOS CAMPOS

    @Test
    void deveRejeitarDtoComTodosOsCamposNulos() {

        PagamentoPostDTO dtoVazio =
            new PagamentoPostDTO();

        Set<ConstraintViolation<PagamentoPostDTO>> violacoes =
            validator.validate(dtoVazio);

        assertEquals(2, violacoes.size());

        assertTrue(
            violacoes.stream().anyMatch(
                violacao -> violacao.getPropertyPath()
                    .toString().equals("estadoPagamento")
            )
        );

        assertTrue(
            violacoes.stream().anyMatch(
                violacao -> violacao.getPropertyPath()
                    .toString().equals("formaPagamento")
            )
        );
    }

    @Test
    void deveIdentificarSomenteEstadoPagamentoInvalido() {

        dto.setEstadoPagamento(null);

        Set<ConstraintViolation<PagamentoPostDTO>> violacoes =
            validator.validate(dto);

        assertEquals(1, violacoes.size());

        verificarCampoInvalido("estadoPagamento");
    }

    @Test
    void deveIdentificarSomenteFormaPagamentoInvalida() {

        dto.setFormaPagamento(null);

        Set<ConstraintViolation<PagamentoPostDTO>> violacoes =
            validator.validate(dto);

        assertEquals(1, violacoes.size());

        verificarCampoInvalido("formaPagamento");
    }

    // TESTES DAS MENSAGENS DE VALIDACAO

    @Test
    void deveRetornarMensagemCorretaParaEstadoNulo() {

        dto.setEstadoPagamento(null);

        verificarMensagem(
            "estadoPagamento",
            "O estado do pagamento não pode ser vazio."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaFormaNula() {

        dto.setFormaPagamento(null);

        verificarMensagem(
            "formaPagamento",
            "A forma de pagamento não pode ser vazia."
        );
    }

    // METODOS AUXILIARES

    private void verificarCampoInvalido(String campo) {

        Set<ConstraintViolation<PagamentoPostDTO>> violacoes =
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

        Set<ConstraintViolation<PagamentoPostDTO>> violacoes =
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
