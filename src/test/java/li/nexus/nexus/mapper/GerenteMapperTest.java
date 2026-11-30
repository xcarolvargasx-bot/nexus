
package li.nexus.nexus.mapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import li.nexus.nexus.dto.GerenteGetDTO;
import li.nexus.nexus.dto.GerentePostDTO;
import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.enums.UserRole;

class GerenteMapperTest {

    private GerenteMapper gerenteMapper;

    private Gerente gerente;

    private GerentePostDTO dto;

    @BeforeEach
    void configurar() {

        gerenteMapper = Mappers.getMapper(GerenteMapper.class);

        gerente = new Gerente();

        gerente.setId(1L);
        gerente.setNome("Gerente Teste");
        gerente.setEmail("gerente@email.com");
        gerente.setTelefone("5548999999999");
        gerente.setCpf("12345678901");
        gerente.setRole(UserRole.GERENTE);
        gerente.setSenhaHash("hash-senha-original");

        dto = new GerentePostDTO(
            "Gerente Teste",
            "gerente@email.com",
            "5548999999999",
            "12345678901",
            "SenhaTeste123"
        );
    }

    @Test
    void deveConverterDtoParaEntidade() {

        Gerente resultado = gerenteMapper.toEntity(dto);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(dto.getNome(), resultado.getNome()),
            () -> assertEquals(dto.getEmail(), resultado.getEmail()),
            () -> assertEquals(dto.getTelefone(), resultado.getTelefone()),
            () -> assertEquals(dto.getCpf(), resultado.getCpf())
        );
    }

    @Test
    void naoDeveGerarIdAoConverterDtoParaEntidade() {

        Gerente resultado = gerenteMapper.toEntity(dto);

        assertNotNull(resultado);
        assertNull(resultado.getId());
    }

    @Test
    void naoDeveDefinirRoleAoConverterDtoParaEntidade() {

        Gerente resultado = gerenteMapper.toEntity(dto);

        assertNull(resultado.getRole());
    }

    @Test
    void naoDeveMapearSenhaParaSenhaHash() {

        Gerente resultado = gerenteMapper.toEntity(dto);

        assertNull(resultado.getSenhaHash());
    }

    @Test
    void deveRetornarNuloAoConverterDtoNulo() {

        Gerente resultado = gerenteMapper.toEntity(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterEntidadeParaDto() {

        GerenteGetDTO resultado =
            gerenteMapper.toGetDto(gerente);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(gerente.getNome(), resultado.getNome()),
            () -> assertEquals(gerente.getEmail(), resultado.getEmail()),
            () -> assertEquals(gerente.getTelefone(), resultado.getTelefone()),
            () -> assertEquals(gerente.getCpf(), resultado.getCpf())
        );
    }

    @Test
    void deveRetornarNuloAoConverterEntidadeNula() {

        GerenteGetDTO resultado =
            gerenteMapper.toGetDto(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterListaDeGerentes() {

        Gerente segundoGerente = new Gerente();

        segundoGerente.setId(2L);
        segundoGerente.setNome("Segundo Gerente");
        segundoGerente.setEmail("segundo@email.com");
        segundoGerente.setTelefone("5548998888888");
        segundoGerente.setCpf("98765432100");
        segundoGerente.setRole(UserRole.GERENTE);
        segundoGerente.setSenhaHash("segundo-hash");

        List<GerenteGetDTO> resultado =
            gerenteMapper.toGetDTOList(
                List.of(gerente, segundoGerente)
            );

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        assertAll(
            () -> assertEquals(
                "Gerente Teste",
                resultado.get(0).getNome()
            ),
            () -> assertEquals(
                "Segundo Gerente",
                resultado.get(1).getNome()
            ),
            () -> assertEquals(
                "98765432100",
                resultado.get(1).getCpf()
            )
        );
    }

    @Test
    void deveConverterListaVazia() {

        List<GerenteGetDTO> resultado =
            gerenteMapper.toGetDTOList(List.of());

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarNuloAoConverterListaNula() {

        List<GerenteGetDTO> resultado =
            gerenteMapper.toGetDTOList(null);

        assertNull(resultado);
    }

    @Test
    void deveAtualizarTodosOsCamposPermitidos() {

        GerentePostDTO atualizacao = new GerentePostDTO(
            "Novo Gerente",
            "novo@email.com",
            "5548997777777",
            "98765432100",
            "NovaSenha123456"
        );

        gerenteMapper.updateEntity(gerente, atualizacao);

        assertAll(
            () -> assertEquals("Novo Gerente", gerente.getNome()),
            () -> assertEquals("novo@email.com", gerente.getEmail()),
            () -> assertEquals("5548997777777", gerente.getTelefone()),
            () -> assertEquals("98765432100", gerente.getCpf())
        );
    }

    @Test
    void devePreservarIdAoAtualizarGerente() {

        dto.setNome("Nome Atualizado");

        gerenteMapper.updateEntity(gerente, dto);

        assertEquals(1L, gerente.getId());
        assertEquals("Nome Atualizado", gerente.getNome());
    }

    @Test
    void devePreservarRoleAoAtualizarGerente() {

        dto.setNome("Nome Atualizado");

        gerenteMapper.updateEntity(gerente, dto);

        assertEquals(UserRole.GERENTE, gerente.getRole());
    }

    @Test
    void devePreservarSenhaHashAoAtualizarGerente() {

        dto.setSenha("NovaSenha123456");

        gerenteMapper.updateEntity(gerente, dto);

        assertEquals(
            "hash-senha-original",
            gerente.getSenhaHash()
        );
    }

    @Test
    void deveAtualizarSomenteNome() {

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setNome("Novo Nome");

        gerenteMapper.updateEntity(gerente, atualizacao);

        assertAll(
            () -> assertEquals("Novo Nome", gerente.getNome()),
            () -> assertEquals("gerente@email.com", gerente.getEmail()),
            () -> assertEquals("5548999999999", gerente.getTelefone()),
            () -> assertEquals("12345678901", gerente.getCpf()),
            () -> assertEquals(1L, gerente.getId()),
            () -> assertEquals(UserRole.GERENTE, gerente.getRole()),
            () -> assertEquals("hash-senha-original", gerente.getSenhaHash())
        );
    }

    @Test
    void deveAtualizarSomenteEmail() {

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setEmail("novo@email.com");

        gerenteMapper.updateEntity(gerente, atualizacao);

        assertAll(
            () -> assertEquals("novo@email.com", gerente.getEmail()),
            () -> assertEquals("Gerente Teste", gerente.getNome()),
            () -> assertEquals("12345678901", gerente.getCpf())
        );
    }

    @Test
    void deveAtualizarSomenteTelefone() {

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setTelefone("5548997777777");

        gerenteMapper.updateEntity(gerente, atualizacao);

        assertAll(
            () -> assertEquals("5548997777777", gerente.getTelefone()),
            () -> assertEquals("Gerente Teste", gerente.getNome()),
            () -> assertEquals("gerente@email.com", gerente.getEmail())
        );
    }

    @Test
    void deveAtualizarSomenteCpf() {

        GerentePostDTO atualizacao = new GerentePostDTO();

        atualizacao.setCpf("98765432100");

        gerenteMapper.updateEntity(gerente, atualizacao);

        assertAll(
            () -> assertEquals("98765432100", gerente.getCpf()),
            () -> assertEquals("Gerente Teste", gerente.getNome()),
            () -> assertEquals(1L, gerente.getId())
        );
    }

    @Test
    void deveIgnorarCamposNulosNaAtualizacao() {

        GerentePostDTO atualizacao = new GerentePostDTO();

        gerenteMapper.updateEntity(gerente, atualizacao);

        assertAll(
            () -> assertEquals(1L, gerente.getId()),
            () -> assertEquals("Gerente Teste", gerente.getNome()),
            () -> assertEquals("gerente@email.com", gerente.getEmail()),
            () -> assertEquals("5548999999999", gerente.getTelefone()),
            () -> assertEquals("12345678901", gerente.getCpf()),
            () -> assertEquals(UserRole.GERENTE, gerente.getRole()),
            () -> assertEquals("hash-senha-original", gerente.getSenhaHash())
        );
    }

    @Test
    void devePreservarEntidadeQuandoDtoForNulo() {

        gerenteMapper.updateEntity(gerente, null);

        assertAll(
            () -> assertEquals(1L, gerente.getId()),
            () -> assertEquals("Gerente Teste", gerente.getNome()),
            () -> assertEquals("gerente@email.com", gerente.getEmail()),
            () -> assertEquals("5548999999999", gerente.getTelefone()),
            () -> assertEquals("12345678901", gerente.getCpf()),
            () -> assertEquals(UserRole.GERENTE, gerente.getRole()),
            () -> assertEquals("hash-senha-original", gerente.getSenhaHash())
        );
    }
}
