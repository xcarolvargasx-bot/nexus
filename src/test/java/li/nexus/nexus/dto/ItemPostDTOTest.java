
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

class ItemPostDTOTest {

    private static ValidatorFactory factory;

    private static Validator validator;

    private ItemPostDTO dto;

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

        dto = new ItemPostDTO(
            1L,
            "Material Teste",
            10
        );
    }

    @Test
    void deveAceitarItemValido() {

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO ID DO PEDIDO

    @Test
    void deveRejeitarPedidoIdNulo() {

        dto.setPedidoId(null);

        verificarCampoInvalido("pedidoId");
    }

    @Test
    void deveRejeitarPedidoIdIgualAZero() {

        dto.setPedidoId(0L);

        verificarCampoInvalido("pedidoId");
    }

    @Test
    void deveRejeitarPedidoIdNegativo() {

        dto.setPedidoId(-1L);

        verificarCampoInvalido("pedidoId");
    }

    @Test
    void deveAceitarPedidoIdPositivo() {

        dto.setPedidoId(100L);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPedidoIdMinimo() {

        dto.setPedidoId(1L);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarPedidoIdMaximoDoTipoLong() {

        dto.setPedidoId(Long.MAX_VALUE);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DO NOME DO MATERIAL

    @Test
    void deveRejeitarNomeMaterialNulo() {

        dto.setNomeMaterial(null);

        verificarCampoInvalido("nomeMaterial");
    }

    @Test
    void deveRejeitarNomeMaterialVazio() {

        dto.setNomeMaterial("");

        verificarCampoInvalido("nomeMaterial");
    }

    @Test
    void deveRejeitarNomeMaterialComApenasEspacos() {

        dto.setNomeMaterial("   ");

        verificarCampoInvalido("nomeMaterial");
    }

    @Test
    void deveRejeitarNomeMaterialComTabulacao() {

        dto.setNomeMaterial("\t");

        verificarCampoInvalido("nomeMaterial");
    }

    @Test
    void deveAceitarNomeMaterialValido() {

        dto.setNomeMaterial("Cimento Portland");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarNomeMaterialComNumeros() {

        dto.setNomeMaterial("Parafuso 10mm");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarNomeMaterialComAcentos() {

        dto.setNomeMaterial("Aço galvanizado");

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DA QUANTIDADE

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

        dto.setQuantidade(100);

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

    @Test
    void deveAceitarQuantidadeNulaNaValidacaoAtual() {

        dto.setQuantidade(null);

        // A anotacao @Positive nao rejeita valores nulos.
        // O DTO atualmente nao possui @NotNull
        // no campo quantidade.

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DE MULTIPLOS CAMPOS

    @Test
    void deveRejeitarDtoComTodosOsCamposNulos() {

        ItemPostDTO dtoVazio = new ItemPostDTO();

        Set<ConstraintViolation<ItemPostDTO>> violacoes =
            validator.validate(dtoVazio);

        assertEquals(2, violacoes.size());

        assertTrue(
            violacoes.stream().anyMatch(
                violacao -> violacao.getPropertyPath()
                    .toString().equals("pedidoId")
            )
        );

        assertTrue(
            violacoes.stream().anyMatch(
                violacao -> violacao.getPropertyPath()
                    .toString().equals("nomeMaterial")
            )
        );

        assertFalse(
            violacoes.stream().anyMatch(
                violacao -> violacao.getPropertyPath()
                    .toString().equals("quantidade")
            )
        );
    }

    @Test
    void deveIdentificarTodosOsCamposInvalidos() {

        dto.setPedidoId(-1L);
        dto.setNomeMaterial("");
        dto.setQuantidade(-5);

        Set<ConstraintViolation<ItemPostDTO>> violacoes =
            validator.validate(dto);

        assertEquals(3, violacoes.size());

        verificarCampoInvalido("pedidoId");
        verificarCampoInvalido("nomeMaterial");
        verificarCampoInvalido("quantidade");
    }

    @Test
    void deveAceitarValoresMinimosValidos() {

        dto.setPedidoId(1L);
        dto.setNomeMaterial("A");
        dto.setQuantidade(1);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // TESTES DAS MENSAGENS DE VALIDACAO

    @Test
    void deveRetornarMensagemCorretaParaPedidoIdNulo() {

        dto.setPedidoId(null);

        verificarMensagem(
            "pedidoId",
            "O ID do pedido não pode ser vazio"
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaPedidoIdNegativo() {

        dto.setPedidoId(-1L);

        verificarMensagem(
            "pedidoId",
            "O ID do pedido deve ser maior que 0"
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaNomeMaterialVazio() {

        dto.setNomeMaterial("");

        verificarMensagem(
            "nomeMaterial",
            "O nome do material não pode ser vazio"
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaQuantidadeZero() {

        dto.setQuantidade(0);

        verificarMensagem(
            "quantidade",
            "A quantidade de itens deve ser maior que zero"
        );
    }

    @Test
    void deveRetornarMensagemCorretaParaQuantidadeNegativa() {

        dto.setQuantidade(-10);

        verificarMensagem(
            "quantidade",
            "A quantidade de itens deve ser maior que zero"
        );
    }

    // METODOS AUXILIARES

    private void verificarCampoInvalido(String campo) {

        Set<ConstraintViolation<ItemPostDTO>> violacoes =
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

        Set<ConstraintViolation<ItemPostDTO>> violacoes =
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