
package li.nexus.nexus.controller;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import li.nexus.nexus.dto.MaterialGetDTO;
import li.nexus.nexus.dto.MaterialPostDTO;
import li.nexus.nexus.exception.GlobalExceptionHandler;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.service.MaterialService;

@ExtendWith(MockitoExtension.class)
class MaterialControllerTest {

    @Mock
    private MaterialService materialService;

    @InjectMocks
    private MaterialController materialController;

    private MockMvc mockMvc;

    private MaterialGetDTO response;

    private static final String NOME = "Cimento";

    private static final String JSON_MATERIAL = """
        {
            "nome": "Cimento",
            "quantidade": 100,
            "valor": 35.50,
            "descricao": "Saco de cimento de 50kg"
        }
        """;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
            .standaloneSetup(materialController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        response = new MaterialGetDTO(
            "Cimento",
            100,
            new BigDecimal("35.50"),
            "Saco de cimento de 50kg"
        );
    }

    @Test
    void deveCadastrarMaterial() throws Exception {

        when(materialService.saveMaterial(any(MaterialPostDTO.class)))
            .thenReturn(response);

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_MATERIAL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Cimento"))
            .andExpect(jsonPath("$.quantidade").value(100))
            .andExpect(jsonPath("$.valor").value(35.50))
            .andExpect(jsonPath("$.descricao")
                .value("Saco de cimento de 50kg"))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(materialService).saveMaterial(
            any(MaterialPostDTO.class)
        );
    }

    @Test
    void naoDeveCadastrarMaterialComNomeVazio() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"Cimento\"", "\"\""
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComNomeNulo() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"Cimento\"", "null"
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComQuantidadeNula() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"quantidade\": 100",
            "\"quantidade\": null"
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComQuantidadeZero() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"quantidade\": 100",
            "\"quantidade\": 0"
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComQuantidadeNegativa() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"quantidade\": 100",
            "\"quantidade\": -10"
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComValorNulo() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"valor\": 35.50",
            "\"valor\": null"
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComValorZero() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"valor\": 35.50",
            "\"valor\": 0"
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComValorNegativo() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"valor\": 35.50",
            "\"valor\": -35.50"
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComDescricaoVazia() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"Saco de cimento de 50kg\"", "\"\""
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void naoDeveCadastrarMaterialComDescricaoNula() throws Exception {

        String json = JSON_MATERIAL.replace(
            "\"Saco de cimento de 50kg\"", "null"
        );

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }

    @Test
    void deveListarMateriais() throws Exception {

        when(materialService.getMaterials())
            .thenReturn(List.of(response));

        mockMvc.perform(get("/materiais"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].nome").value("Cimento"))
            .andExpect(jsonPath("$[0].quantidade").value(100))
            .andExpect(jsonPath("$[0].valor").value(35.50));

        verify(materialService).getMaterials();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremMateriais() throws Exception {

        when(materialService.getMaterials())
            .thenThrow(new NenhumDadoEncontradoException(
                "Nenhum dado encontrado"
            ));

        mockMvc.perform(get("/materiais"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarMaterialPorNome() throws Exception {

        when(materialService.getMaterialByNome(NOME))
            .thenReturn(response);

        mockMvc.perform(get("/materiais/{nome}", NOME))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value(NOME))
            .andExpect(jsonPath("$.quantidade").value(100))
            .andExpect(jsonPath("$.valor").value(35.50))
            .andExpect(jsonPath("$.id").doesNotExist());

        verify(materialService).getMaterialByNome(NOME);
    }

    @Test
    void naoDeveBuscarMaterialInexistente() throws Exception {

        when(materialService.getMaterialByNome("Inexistente"))
            .thenThrow(new NomeNaoEncontradoException(
                "Material nao encontrado"
            ));

        mockMvc.perform(get("/materiais/{nome}", "Inexistente"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarQuantidadeDoMaterial() throws Exception {

        response.setQuantidade(200);

        when(materialService.patchMaterial(
                eq(NOME), any(MaterialPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "quantidade": 200
            }
            """;

        mockMvc.perform(patch("/materiais/{nome}", NOME)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.quantidade").value(200));

        verify(materialService).patchMaterial(
            eq(NOME), any(MaterialPostDTO.class)
        );
    }

    @Test
    void deveAtualizarValorDoMaterial() throws Exception {

        response.setValor(new BigDecimal("45.90"));

        when(materialService.patchMaterial(
                eq(NOME), any(MaterialPostDTO.class)))
            .thenReturn(response);

        String json = """
            {
                "valor": 45.90
            }
            """;

        mockMvc.perform(patch("/materiais/{nome}", NOME)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valor").value(45.90));

        verify(materialService).patchMaterial(
            eq(NOME), any(MaterialPostDTO.class)
        );
    }

    @Test
    void naoDeveAtualizarMaterialInexistente() throws Exception {

        when(materialService.patchMaterial(
                eq("Inexistente"), any(MaterialPostDTO.class)))
            .thenThrow(new NomeNaoEncontradoException(
                "Material nao encontrado"
            ));

        mockMvc.perform(patch("/materiais/{nome}", "Inexistente")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_MATERIAL))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirMaterial() throws Exception {

        mockMvc.perform(delete("/materiais/{nome}", NOME))
            .andExpect(status().isOk());

        verify(materialService).deleteMaterialByNome(NOME);
    }

    @Test
    void naoDeveExcluirMaterialInexistente() throws Exception {

        doThrow(new NomeNaoEncontradoException(
            "Material nao encontrado"
        )).when(materialService)
            .deleteMaterialByNome("Inexistente");

        mockMvc.perform(delete("/materiais/{nome}", "Inexistente"))
            .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveAceitarJsonInvalido() throws Exception {

        mockMvc.perform(post("/materiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{json invalido}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(materialService);
    }
}
