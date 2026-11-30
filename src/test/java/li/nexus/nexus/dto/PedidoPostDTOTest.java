
package li.nexus.nexus.dto;

import java.time.LocalDate;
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
import li.nexus.nexus.enums.EstadoPedido;

class PedidoPostDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private PedidoPostDTO dto;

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
        dto = new PedidoPostDTO(
            LocalDate.now().plusDays(30),
            EstadoPedido.PENDENTE,
            "Cliente Teste",
            1L
        );
    }

    @Test
    void deveAceitarPedidoValido() {
        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DA DATA DE VENCIMENTO

    @Test
    void deveRejeitarDataVencimentoNula() {
        dto.setDataVencimento(null);

        verificarCampoInvalido("dataVencimento");
    }

    @Test
    void deveRejeitarDataDeOntem() {
        dto.setDataVencimento(LocalDate.now().minusDays(1));

        verificarCampoInvalido("dataVencimento");
    }

    @Test
    void deveRejeitarDataDoAnoAnterior() {
        dto.setDataVencimento(LocalDate.now().minusYears(1));

        verificarCampoInvalido("dataVencimento");
    }

    @Test
    void deveAceitarDataAtual() {
        dto.setDataVencimento(LocalDate.now());

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarDataDeAmanha() {
        dto.setDataVencimento(LocalDate.now().plusDays(1));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarDataDaProximaSemana() {
        dto.setDataVencimento(LocalDate.now().plusWeeks(1));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarDataDoProximoMes() {
        dto.setDataVencimento(LocalDate.now().plusMonths(1));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarDataDoProximoAno() {
        dto.setDataVencimento(LocalDate.now().plusYears(1));

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO ESTADO DO PEDIDO

    @Test
    void deveRejeitarEstadoPedidoNulo() {
        dto.setEstadoPedido(null);

        verificarCampoInvalido("estadoPedido");
    }

    @Test
    void deveAceitarEstadoAprovado() {
        dto.setEstadoPedido(EstadoPedido.APROVADO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarEstadoPendente() {
        dto.setEstadoPedido(EstadoPedido.PENDENTE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarEstadoCancelado() {
        dto.setEstadoPedido(EstadoPedido.CANCELADO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO NOME DO CLIENTE

    @Test
    void deveRejeitarClienteNomeNulo() {
        dto.setClienteNome(null);

        verificarCampoInvalido("clienteNome");
    }

    @Test
    void deveRejeitarClienteNomeVazio() {
        dto.setClienteNome("");

        verificarCampoInvalido("clienteNome");
    }

    @Test
    void deveRejeitarClienteNomeComApenasEspacos() {
        dto.setClienteNome("   ");

        verificarCampoInvalido("clienteNome");
    }

    @Test
    void deveRejeitarClienteNomeComTabulacao() {
        dto.setClienteNome("\t");

        verificarCampoInvalido("clienteNome");
    }

    @Test
    void deveAceitarClienteNomeValido() {
        dto.setClienteNome("Empresa Teste");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarClienteNomeComAcentos() {
        dto.setClienteNome("Construção São José");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarClienteNomeComNumeros() {
        dto.setClienteNome("Empresa 123");

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO ID DO PAGAMENTO

    @Test
    void deveRejeitarPagamentoIdNulo() {
        dto.setPagamentoId(null);

        verificarCampoInvalido("pagamentoId");
    }

    @Test
    void deveAceitarPagamentoIdPositivo() {
        dto.setPagamentoId(100L);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoIdMinimoPositivo() {
        dto.setPagamentoId(1L);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoIdMaximoDoTipoLong() {
        dto.setPagamentoId(Long.MAX_VALUE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoIdZeroNaValidacaoAtual() {
        dto.setPagamentoId(0L);

        // O campo possui @NotNull, mas nao possui @Positive.
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPagamentoIdNegativoNaValidacaoAtual() {
        dto.setPagamentoId(-1L);

        // O campo possui @NotNull, mas nao possui @Positive.
        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DE MULTIPLOS CAMPOS

    @Test
    void deveRejeitarDtoComTodosOsCamposNulos() {
        PedidoPostDTO dtoVazio = new PedidoPostDTO();

        Set<ConstraintViolation<PedidoPostDTO>> violacoes =
            validator.validate(dtoVazio);

        assertEquals(4, violacoes.size());

        Set<String> camposEsperados = Set.of(
            "dataVencimento",
            "estadoPedido",
            "clienteNome",
            "pagamentoId"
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
        dto.setDataVencimento(LocalDate.now().minusDays(1));
        dto.setEstadoPedido(null);
        dto.setClienteNome("");
        dto.setPagamentoId(null);

        Set<ConstraintViolation<PedidoPostDTO>> violacoes =
            validator.validate(dto);

        assertEquals(4, violacoes.size());

        verificarCampoInvalido("dataVencimento");
        verificarCampoInvalido("estadoPedido");
        verificarCampoInvalido("clienteNome");
        verificarCampoInvalido("pagamentoId");
    }

    @Test
    void deveAceitarValoresMinimosValidos() {
        dto.setDataVencimento(LocalDate.now());
        dto.setEstadoPedido(EstadoPedido.PENDENTE);
        dto.setClienteNome("A");
        dto.setPagamentoId(1L);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DAS MENSAGENS DE VALIDACAO

    @Test
    void deveRetornarMensagemCorretaParaDataNula() {
        dto.setDataVencimento(null);

        verificarMensagem(
            "dataVencimento",
            "A data de vencimento não pode ser vazia."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaDataPassada() {
        dto.setDataVencimento(LocalDate.now().minusDays(1));

        verificarMensagem(
            "dataVencimento",
            "O vencimento precisa ser uma data posterior a atual ou a data atual."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaEstadoNulo() {
        dto.setEstadoPedido(null);

        verificarMensagem(
            "estadoPedido",
            "O estado do pedido não pode ser vazio."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaClienteNomeVazio() {
        dto.setClienteNome("");

        verificarMensagem(
            "clienteNome",
            "O nome do cliente não pode ser vazio."
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaPagamentoIdNulo() {
        dto.setPagamentoId(null);

        verificarMensagem(
            "pagamentoId",
            "O pagamento do pedido não pode ser vazio."
        );
    }

    // METODOS AUXILIARES

    private void verificarCampoInvalido(String campo) {
        Set<ConstraintViolation<PedidoPostDTO>> violacoes =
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
        Set<ConstraintViolation<PedidoPostDTO>> violacoes =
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
