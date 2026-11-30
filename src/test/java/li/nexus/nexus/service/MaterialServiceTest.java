
package li.nexus.nexus.service;

import java.math.BigDecimal;
import java.util.List;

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

import li.nexus.nexus.dto.MaterialGetDTO;
import li.nexus.nexus.dto.MaterialPostDTO;
import li.nexus.nexus.entity.Material;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.mapper.MaterialMapper;
import li.nexus.nexus.repository.MaterialRepository;

@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

    @Mock
    private MaterialRepository materialRepository;

    @Mock
    private MaterialMapper materialMapper;

    @InjectMocks
    private MaterialService materialService;

    private Material material;
    private MaterialPostDTO dto;
    private MaterialGetDTO response;

    @BeforeEach
    void configurar() {
        material = new Material(
            1L,
            "Cimento",
            100,
            new BigDecimal("35.50"),
            "Cimento para construção"
        );

        dto = new MaterialPostDTO(
            "Cimento",
            100,
            new BigDecimal("35.50"),
            "Cimento para construção"
        );

        response = new MaterialGetDTO(
            "Cimento",
            100,
            new BigDecimal("35.50"),
            "Cimento para construção"
        );
    }

    @Test
    void deveCadastrarMaterial() {
        when(materialMapper.toEntity(dto)).thenReturn(material);
        when(materialRepository.save(material)).thenReturn(material);
        when(materialMapper.toGetDTO(material)).thenReturn(response);

        MaterialGetDTO resultado = materialService.saveMaterial(dto);

        assertNotNull(resultado);
        assertEquals("Cimento", resultado.getNome());
        assertEquals(100, resultado.getQuantidade());

        verify(materialRepository).save(material);
    }

    @Test
    void deveListarMateriais() {
        List<Material> materiais = List.of(material);
        List<MaterialGetDTO> respostas = List.of(response);

        when(materialRepository.findAll())
            .thenReturn(materiais);

        when(materialMapper.toGetDTOList(materiais))
            .thenReturn(respostas);

        List<MaterialGetDTO> resultado =
            materialService.getMaterials();

        assertEquals(1, resultado.size());
        assertEquals("Cimento", resultado.get(0).getNome());

        verify(materialRepository, times(2)).findAll();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremMateriais() {
        when(materialRepository.findAll())
            .thenReturn(List.of());

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> materialService.getMaterials()
        );

        verify(materialMapper, never()).toGetDTOList(any());
    }

    @Test
    void deveBuscarMaterialPorNome() {
        when(materialRepository.existsByNome("Cimento"))
            .thenReturn(true);

        when(materialRepository.findByNome("Cimento"))
            .thenReturn(material);

        when(materialMapper.toGetDTO(material))
            .thenReturn(response);

        MaterialGetDTO resultado =
            materialService.getMaterialByNome("Cimento");

        assertNotNull(resultado);
        assertEquals("Cimento", resultado.getNome());

        verify(materialRepository).findByNome("Cimento");
    }

    @Test
    void naoDeveBuscarMaterialInexistente() {
        when(materialRepository.existsByNome("Madeira"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> materialService.getMaterialByNome("Madeira")
        );

        verify(materialRepository, never()).findByNome("Madeira");
    }

    @Test
    void deveAtualizarMaterial() {
        when(materialRepository.existsByNome("Cimento"))
            .thenReturn(true);

        when(materialRepository.findByNome("Cimento"))
            .thenReturn(material);

        when(materialRepository.save(material))
            .thenReturn(material);

        when(materialMapper.toGetDTO(material))
            .thenReturn(response);

        MaterialGetDTO resultado =
            materialService.patchMaterial("Cimento", dto);

        assertNotNull(resultado);

        verify(materialMapper).updateEntity(material, dto);
        verify(materialRepository).save(material);
    }

    @Test
    void naoDeveAtualizarMaterialInexistente() {
        when(materialRepository.existsByNome("Madeira"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> materialService.patchMaterial("Madeira", dto)
        );

        verify(materialRepository, never()).save(any());
    }

    @Test
    void deveExcluirMaterial() {
        when(materialRepository.existsByNome("Cimento"))
            .thenReturn(true);

        when(materialRepository.findByNome("Cimento"))
            .thenReturn(material);

        assertDoesNotThrow(
            () -> materialService.deleteMaterialByNome("Cimento")
        );

        verify(materialRepository).delete(material);
    }

    @Test
    void naoDeveExcluirMaterialInexistente() {
        when(materialRepository.existsByNome("Madeira"))
            .thenReturn(false);

        assertThrows(
            NomeNaoEncontradoException.class,
            () -> materialService.deleteMaterialByNome("Madeira")
        );

        verify(materialRepository, never()).delete(any());
    }
}
