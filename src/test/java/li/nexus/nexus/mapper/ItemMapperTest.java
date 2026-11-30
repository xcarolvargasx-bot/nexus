
package li.nexus.nexus.mapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import li.nexus.nexus.dto.ItemGetDTO;
import li.nexus.nexus.dto.ItemPostDTO;
import li.nexus.nexus.entity.Item;
import li.nexus.nexus.entity.Material;
import li.nexus.nexus.entity.Pedido;

class ItemMapperTest {

    private ItemMapper itemMapper;

    private Item item;

    private Pedido pedido;

    private Material material;

    private ItemPostDTO dto;

    @BeforeEach
    void configurar() {

        itemMapper = Mappers.getMapper(ItemMapper.class);

        pedido = new Pedido();
        pedido.setId(10L);

        material = new Material();
        material.setId(20L);
        material.setNome("Cimento");
        material.setQuantidade(100);
        material.setValor(new BigDecimal("35.00"));
        material.setDescricao("Saco de cimento");

        item = new Item();
        item.setId(1L);
        item.setPedido(pedido);
        item.setMaterial(material);
        item.setQuantidade(5);

        dto = new ItemPostDTO(
            10L,
            "Cimento",
            5
        );
    }

    @Test
    void deveConverterDtoParaEntidade() {

        Item resultado = itemMapper.toEntity(dto);

        assertNotNull(resultado);
        assertEquals(5, resultado.getQuantidade());
    }

    @Test
    void naoDeveGerarIdAoConverterDtoParaEntidade() {

        Item resultado = itemMapper.toEntity(dto);

        assertNull(resultado.getId());
    }

    @Test
    void deveIgnorarPedidoAoConverterDtoParaEntidade() {

        Item resultado = itemMapper.toEntity(dto);

        assertNull(resultado.getPedido());
    }

    @Test
    void deveIgnorarMaterialAoConverterDtoParaEntidade() {

        Item resultado = itemMapper.toEntity(dto);

        assertNull(resultado.getMaterial());
    }

    @Test
    void deveRetornarNuloAoConverterDtoNulo() {

        Item resultado = itemMapper.toEntity(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterEntidadeParaDto() {

        ItemGetDTO resultado = itemMapper.toGetDTO(item);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(10L, resultado.getPedidoId()),
            () -> assertEquals("Cimento", resultado.getNomeMaterial()),
            () -> assertEquals(5, resultado.getQuantidade())
        );
    }

    @Test
    void deveMapearIdDoPedido() {

        pedido.setId(50L);

        ItemGetDTO resultado = itemMapper.toGetDTO(item);

        assertEquals(50L, resultado.getPedidoId());
    }

    @Test
    void deveMapearNomeDoMaterial() {

        material.setNome("Areia");

        ItemGetDTO resultado = itemMapper.toGetDTO(item);

        assertEquals("Areia", resultado.getNomeMaterial());
    }

    @Test
    void deveConverterEntidadeComPedidoNulo() {

        item.setPedido(null);

        ItemGetDTO resultado = itemMapper.toGetDTO(item);

        assertNotNull(resultado);

        assertAll(
            () -> assertNull(resultado.getPedidoId()),
            () -> assertEquals("Cimento", resultado.getNomeMaterial()),
            () -> assertEquals(5, resultado.getQuantidade())
        );
    }

    @Test
    void deveConverterEntidadeComMaterialNulo() {

        item.setMaterial(null);

        ItemGetDTO resultado = itemMapper.toGetDTO(item);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(10L, resultado.getPedidoId()),
            () -> assertNull(resultado.getNomeMaterial()),
            () -> assertEquals(5, resultado.getQuantidade())
        );
    }

    @Test
    void deveConverterEntidadeComQuantidadeNula() {

        item.setQuantidade(null);

        ItemGetDTO resultado = itemMapper.toGetDTO(item);

        assertNotNull(resultado);
        assertNull(resultado.getQuantidade());
    }

    @Test
    void deveRetornarNuloAoConverterEntidadeNula() {

        ItemGetDTO resultado = itemMapper.toGetDTO(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterListaDeItens() {

        Pedido segundoPedido = new Pedido();
        segundoPedido.setId(11L);

        Material segundoMaterial = new Material();
        segundoMaterial.setId(21L);
        segundoMaterial.setNome("Areia");

        Item segundoItem = new Item();
        segundoItem.setId(2L);
        segundoItem.setPedido(segundoPedido);
        segundoItem.setMaterial(segundoMaterial);
        segundoItem.setQuantidade(10);

        List<ItemGetDTO> resultado =
            itemMapper.toGetDTOList(
                List.of(item, segundoItem)
            );

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        assertAll(
            () -> assertEquals(10L, resultado.get(0).getPedidoId()),
            () -> assertEquals("Cimento", resultado.get(0).getNomeMaterial()),
            () -> assertEquals(5, resultado.get(0).getQuantidade()),
            () -> assertEquals(11L, resultado.get(1).getPedidoId()),
            () -> assertEquals("Areia", resultado.get(1).getNomeMaterial()),
            () -> assertEquals(10, resultado.get(1).getQuantidade())
        );
    }

    @Test
    void deveConverterListaVazia() {

        List<ItemGetDTO> resultado =
            itemMapper.toGetDTOList(List.of());

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarNuloAoConverterListaNula() {

        List<ItemGetDTO> resultado =
            itemMapper.toGetDTOList(null);

        assertNull(resultado);
    }

    @Test
    void deveAtualizarQuantidade() {

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(15);

        itemMapper.updateEntity(item, atualizacao);

        assertEquals(15, item.getQuantidade());
    }

    @Test
    void devePreservarIdAoAtualizarItem() {

        dto.setQuantidade(20);

        itemMapper.updateEntity(item, dto);

        assertEquals(1L, item.getId());
        assertEquals(20, item.getQuantidade());
    }

    @Test
    void devePreservarPedidoAoAtualizarItem() {

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setPedidoId(99L);
        atualizacao.setQuantidade(10);

        itemMapper.updateEntity(item, atualizacao);

        assertSame(pedido, item.getPedido());
        assertEquals(10L, item.getPedido().getId());
        assertEquals(10, item.getQuantidade());
    }

    @Test
    void devePreservarMaterialAoAtualizarItem() {

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setNomeMaterial("Areia");
        atualizacao.setQuantidade(10);

        itemMapper.updateEntity(item, atualizacao);

        assertSame(material, item.getMaterial());
        assertEquals("Cimento", item.getMaterial().getNome());
        assertEquals(10, item.getQuantidade());
    }

    @Test
    void deveIgnorarQuantidadeNulaNaAtualizacao() {

        ItemPostDTO atualizacao = new ItemPostDTO();

        atualizacao.setQuantidade(null);

        itemMapper.updateEntity(item, atualizacao);

        assertEquals(5, item.getQuantidade());
    }

    @Test
    void deveIgnorarCamposNulosNaAtualizacao() {

        ItemPostDTO atualizacao = new ItemPostDTO();

        itemMapper.updateEntity(item, atualizacao);

        assertAll(
            () -> assertEquals(1L, item.getId()),
            () -> assertSame(pedido, item.getPedido()),
            () -> assertSame(material, item.getMaterial()),
            () -> assertEquals(5, item.getQuantidade())
        );
    }

    @Test
    void devePreservarEntidadeQuandoDtoForNulo() {

        itemMapper.updateEntity(item, null);

        assertAll(
            () -> assertEquals(1L, item.getId()),
            () -> assertSame(pedido, item.getPedido()),
            () -> assertSame(material, item.getMaterial()),
            () -> assertEquals(5, item.getQuantidade())
        );
    }
}
