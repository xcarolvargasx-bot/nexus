
package li.nexus.nexus.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import li.nexus.nexus.dto.ItemGetDTO;
import li.nexus.nexus.dto.ItemPostDTO;
import li.nexus.nexus.entity.Item;
import li.nexus.nexus.entity.Material;
import li.nexus.nexus.entity.Pedido;
import li.nexus.nexus.exception.ItemNaoEncontradoException;
import li.nexus.nexus.exception.MaterialNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;
import li.nexus.nexus.mapper.ItemMapper;
import li.nexus.nexus.repository.ItemRepository;
import li.nexus.nexus.repository.MaterialRepository;
import li.nexus.nexus.repository.PedidoRepository;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private MaterialRepository materialRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemService itemService;

    private Item item;
    private Pedido pedido;
    private Material material;
    private ItemPostDTO dto;
    private ItemGetDTO response;

    @BeforeEach
    void configurar() {
        pedido = new Pedido();
        pedido.setId(1L);

        material = new Material();
        material.setId(1L);
        material.setNome("Cimento");

        item = new Item();
        item.setId(1L);
        item.setPedido(pedido);
        item.setMaterial(material);
        item.setQuantidade(10);

        dto = new ItemPostDTO(1L, "Cimento", 10);

        response = new ItemGetDTO(1L, "Cimento", 10);
    }

    @Test
    void deveCadastrarItem() {
        when(pedidoRepository.existsById(1L)).thenReturn(true);
        when(materialRepository.existsByNome("Cimento")).thenReturn(true);
        when(itemMapper.toEntity(dto)).thenReturn(item);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(materialRepository.findByNome("Cimento")).thenReturn(material);
        when(itemRepository.save(item)).thenReturn(item);
        when(itemMapper.toGetDTO(item)).thenReturn(response);

        ItemGetDTO resultado = itemService.saveItem(dto);

        assertNotNull(resultado);
        assertEquals("Cimento", resultado.getNomeMaterial());
        verify(itemRepository).save(item);
    }

    @Test
    void naoDeveCadastrarItemComPedidoInexistente() {
        when(pedidoRepository.existsById(1L)).thenReturn(false);

        assertThrows(
            PedidoNaoEncontradoException.class,
            () -> itemService.saveItem(dto)
        );

        verify(itemRepository, never()).save(any());
    }

    @Test
    void naoDeveCadastrarItemComMaterialInexistente() {
        when(pedidoRepository.existsById(1L)).thenReturn(true);
        when(materialRepository.existsByNome("Cimento")).thenReturn(false);

        assertThrows(
            MaterialNaoEncontradoException.class,
            () -> itemService.saveItem(dto)
        );

        verify(itemRepository, never()).save(any());
    }

    @Test
    void deveListarItens() {
        List<Item> itens = List.of(item);
        List<ItemGetDTO> respostas = List.of(response);

        when(itemRepository.findAll()).thenReturn(itens);
        when(itemMapper.toGetDTOList(itens)).thenReturn(respostas);

        List<ItemGetDTO> resultado = itemService.getItens();

        assertEquals(1, resultado.size());
        verify(itemRepository, times(2)).findAll();
    }

    @Test
    void naoDeveListarItensQuandoNaoExistirem() {
        when(itemRepository.findAll()).thenReturn(List.of());

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> itemService.getItens()
        );
    }

    @Test
    void deveBuscarItemPorId() {
        when(itemRepository.existsById(1L)).thenReturn(true);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemMapper.toGetDTO(item)).thenReturn(response);

        ItemGetDTO resultado = itemService.getItemById(1L);

        assertNotNull(resultado);
        assertEquals(10, resultado.getQuantidade());
    }

    @Test
    void naoDeveBuscarItemInexistente() {
        when(itemRepository.existsById(99L)).thenReturn(false);

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> itemService.getItemById(99L)
        );
    }

    @Test
    void deveAtualizarItem() {
        when(itemRepository.existsById(1L)).thenReturn(true);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemRepository.save(item)).thenReturn(item);
        when(itemMapper.toGetDTO(item)).thenReturn(response);

        ItemGetDTO resultado = itemService.patchItem(1L, dto);

        assertNotNull(resultado);
        verify(itemMapper).updateEntity(item, dto);
        verify(itemRepository).save(item);
    }

    @Test
    void naoDeveAtualizarItemInexistente() {
        when(itemRepository.existsById(99L)).thenReturn(false);

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> itemService.patchItem(99L, dto)
        );

        verify(itemRepository, never()).save(any());
    }

    @Test
    void deveExcluirItem() {
        when(itemRepository.existsById(1L)).thenReturn(true);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertDoesNotThrow(() -> itemService.deleteItemById(1L));

        verify(itemRepository).delete(item);
    }

    @Test
    void naoDeveExcluirItemInexistente() {
        when(itemRepository.existsById(99L)).thenReturn(false);

        assertThrows(
            ItemNaoEncontradoException.class,
            () -> itemService.deleteItemById(99L)
        );

        verify(itemRepository, never()).delete(any());
    }
}
