
package li.nexus.nexus.mapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import li.nexus.nexus.dto.MaterialGetDTO;
import li.nexus.nexus.dto.MaterialPostDTO;
import li.nexus.nexus.entity.Material;

class MaterialMapperTest {

    private MaterialMapper materialMapper;

    private Material material;

    private MaterialPostDTO dto;

    @BeforeEach
    void configurar() {

        materialMapper = Mappers.getMapper(MaterialMapper.class);

        material = new Material();

        material.setId(1L);
        material.setNome("Cimento");
        material.setQuantidade(100);
        material.setValor(new BigDecimal("35.50"));
        material.setDescricao("Saco de cimento de 50 kg");

        dto = new MaterialPostDTO(
            "Cimento",
            100,
            new BigDecimal("35.50"),
            "Saco de cimento de 50 kg"
        );
    }

    @Test
    void deveConverterDtoParaEntidade() {

        Material resultado = materialMapper.toEntity(dto);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(dto.getNome(), resultado.getNome()),
            () -> assertEquals(dto.getQuantidade(), resultado.getQuantidade()),
            () -> assertEquals(dto.getValor(), resultado.getValor()),
            () -> assertEquals(dto.getDescricao(), resultado.getDescricao())
        );
    }

    @Test
    void naoDeveGerarIdAoConverterDtoParaEntidade() {

        Material resultado = materialMapper.toEntity(dto);

        assertNotNull(resultado);
        assertNull(resultado.getId());
    }

    @Test
    void devePreservarPrecisaoDoValorNaConversao() {

        dto.setValor(new BigDecimal("1234.5678"));

        Material resultado = materialMapper.toEntity(dto);

        assertEquals(
            new BigDecimal("1234.5678"),
            resultado.getValor()
        );
    }

    @Test
    void deveRetornarNuloAoConverterDtoNulo() {

        Material resultado = materialMapper.toEntity(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterEntidadeParaDto() {

        MaterialGetDTO resultado =
            materialMapper.toGetDTO(material);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(material.getNome(), resultado.getNome()),
            () -> assertEquals(material.getQuantidade(), resultado.getQuantidade()),
            () -> assertEquals(material.getValor(), resultado.getValor()),
            () -> assertEquals(material.getDescricao(), resultado.getDescricao())
        );
    }

    @Test
    void devePreservarPrecisaoDoValorNoDto() {

        material.setValor(new BigDecimal("99.9999"));

        MaterialGetDTO resultado =
            materialMapper.toGetDTO(material);

        assertEquals(
            new BigDecimal("99.9999"),
            resultado.getValor()
        );
    }

    @Test
    void deveRetornarNuloAoConverterEntidadeNula() {

        MaterialGetDTO resultado =
            materialMapper.toGetDTO(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterListaDeMateriais() {

        Material segundoMaterial = new Material();

        segundoMaterial.setId(2L);
        segundoMaterial.setNome("Areia");
        segundoMaterial.setQuantidade(200);
        segundoMaterial.setValor(new BigDecimal("120.00"));
        segundoMaterial.setDescricao("Areia para construcao");

        List<MaterialGetDTO> resultado =
            materialMapper.toGetDTOList(
                List.of(material, segundoMaterial)
            );

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        assertAll(
            () -> assertEquals(
                "Cimento",
                resultado.get(0).getNome()
            ),
            () -> assertEquals(
                100,
                resultado.get(0).getQuantidade()
            ),
            () -> assertEquals(
                new BigDecimal("35.50"),
                resultado.get(0).getValor()
            ),
            () -> assertEquals(
                "Areia",
                resultado.get(1).getNome()
            ),
            () -> assertEquals(
                200,
                resultado.get(1).getQuantidade()
            ),
            () -> assertEquals(
                new BigDecimal("120.00"),
                resultado.get(1).getValor()
            ),
            () -> assertEquals(
                "Areia para construcao",
                resultado.get(1).getDescricao()
            )
        );
    }

    @Test
    void deveConverterListaVazia() {

        List<MaterialGetDTO> resultado =
            materialMapper.toGetDTOList(List.of());

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarNuloAoConverterListaNula() {

        List<MaterialGetDTO> resultado =
            materialMapper.toGetDTOList(null);

        assertNull(resultado);
    }

    @Test
    void deveAtualizarTodosOsCamposDoMaterial() {

        MaterialPostDTO atualizacao = new MaterialPostDTO(
            "Argamassa",
            250,
            new BigDecimal("45.90"),
            "Argamassa para revestimento"
        );

        materialMapper.updateEntity(material, atualizacao);

        assertAll(
            () -> assertEquals("Argamassa", material.getNome()),
            () -> assertEquals(250, material.getQuantidade()),
            () -> assertEquals(
                new BigDecimal("45.90"),
                material.getValor()
            ),
            () -> assertEquals(
                "Argamassa para revestimento",
                material.getDescricao()
            )
        );
    }

    @Test
    void devePreservarIdAoAtualizarMaterial() {

        dto.setNome("Material Atualizado");

        materialMapper.updateEntity(material, dto);

        assertEquals(1L, material.getId());
        assertEquals("Material Atualizado", material.getNome());
    }

    @Test
    void deveAtualizarSomenteNome() {

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setNome("Cimento Especial");

        materialMapper.updateEntity(material, atualizacao);

        assertAll(
            () -> assertEquals("Cimento Especial", material.getNome()),
            () -> assertEquals(100, material.getQuantidade()),
            () -> assertEquals(
                new BigDecimal("35.50"),
                material.getValor()
            ),
            () -> assertEquals(
                "Saco de cimento de 50 kg",
                material.getDescricao()
            ),
            () -> assertEquals(1L, material.getId())
        );
    }

    @Test
    void deveAtualizarSomenteQuantidade() {

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setQuantidade(500);

        materialMapper.updateEntity(material, atualizacao);

        assertAll(
            () -> assertEquals(500, material.getQuantidade()),
            () -> assertEquals("Cimento", material.getNome()),
            () -> assertEquals(
                new BigDecimal("35.50"),
                material.getValor()
            ),
            () -> assertEquals(
                "Saco de cimento de 50 kg",
                material.getDescricao()
            )
        );
    }

    @Test
    void deveAtualizarSomenteValor() {

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setValor(new BigDecimal("49.90"));

        materialMapper.updateEntity(material, atualizacao);

        assertAll(
            () -> assertEquals(
                new BigDecimal("49.90"),
                material.getValor()
            ),
            () -> assertEquals("Cimento", material.getNome()),
            () -> assertEquals(100, material.getQuantidade()),
            () -> assertEquals(
                "Saco de cimento de 50 kg",
                material.getDescricao()
            )
        );
    }

    @Test
    void deveAtualizarSomenteDescricao() {

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setDescricao("Nova descricao do material");

        materialMapper.updateEntity(material, atualizacao);

        assertAll(
            () -> assertEquals(
                "Nova descricao do material",
                material.getDescricao()
            ),
            () -> assertEquals("Cimento", material.getNome()),
            () -> assertEquals(100, material.getQuantidade()),
            () -> assertEquals(
                new BigDecimal("35.50"),
                material.getValor()
            )
        );
    }

    @Test
    void devePreservarPrecisaoDoValorNaAtualizacao() {

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        atualizacao.setValor(new BigDecimal("150.1234"));

        materialMapper.updateEntity(material, atualizacao);

        assertEquals(
            new BigDecimal("150.1234"),
            material.getValor()
        );
    }

    @Test
    void deveIgnorarCamposNulosNaAtualizacao() {

        MaterialPostDTO atualizacao = new MaterialPostDTO();

        materialMapper.updateEntity(material, atualizacao);

        assertAll(
            () -> assertEquals(1L, material.getId()),
            () -> assertEquals("Cimento", material.getNome()),
            () -> assertEquals(100, material.getQuantidade()),
            () -> assertEquals(
                new BigDecimal("35.50"),
                material.getValor()
            ),
            () -> assertEquals(
                "Saco de cimento de 50 kg",
                material.getDescricao()
            )
        );
    }

    @Test
    void devePreservarEntidadeQuandoDtoForNulo() {

        materialMapper.updateEntity(material, null);

        assertAll(
            () -> assertEquals(1L, material.getId()),
            () -> assertEquals("Cimento", material.getNome()),
            () -> assertEquals(100, material.getQuantidade()),
            () -> assertEquals(
                new BigDecimal("35.50"),
                material.getValor()
            ),
            () -> assertEquals(
                "Saco de cimento de 50 kg",
                material.getDescricao()
            )
        );
    }

    @Test
    void deveConverterEntidadeComCamposNulos() {

        Material materialVazio = new Material();

        MaterialGetDTO resultado =
            materialMapper.toGetDTO(materialVazio);

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getNome()),
            () -> assertNull(resultado.getQuantidade()),
            () -> assertNull(resultado.getValor()),
            () -> assertNull(resultado.getDescricao())
        );
    }
}
