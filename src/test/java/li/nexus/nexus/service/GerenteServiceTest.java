
package li.nexus.nexus.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import li.nexus.nexus.dto.GerenteGetDTO;
import li.nexus.nexus.dto.GerentePostDTO;
import li.nexus.nexus.entity.Gerente;
import li.nexus.nexus.enums.UserRole;
import li.nexus.nexus.exception.CPFJaCadastradoException;
import li.nexus.nexus.exception.CPFNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.mapper.GerenteMapper;
import li.nexus.nexus.repository.GerenteRepository;

@ExtendWith(MockitoExtension.class)
class GerenteServiceTest {

    @Mock
    private GerenteRepository gerenteRepository;

    @Mock
    private GerenteMapper gerenteMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private GerenteService gerenteService;

    private Gerente gerente;
    private GerentePostDTO dto;
    private GerenteGetDTO response;

    @BeforeEach
    void configurar() {
        gerente = new Gerente(
            1L,
            "Gerente Teste",
            "gerente@email.com",
            "48999999999",
            "12345678901",
            UserRole.GERENTE,
            "senhaCriptografada"
        );

        dto = new GerentePostDTO(
            "Gerente Teste",
            "gerente@email.com",
            "5548999999999",
            "12345678901",
            "senha12345678"
        );

        response = new GerenteGetDTO(
            "Gerente Teste",
            "gerente@email.com",
            "5548999999999",
            "12345678901"
        );
    }

    @Test
    void deveCadastrarGerente() {
        when(gerenteRepository.existsByCpf(dto.getCpf())).thenReturn(false);
        when(gerenteMapper.toEntity(dto)).thenReturn(gerente);
        when(passwordEncoder.encode(dto.getSenha())).thenReturn("senhaCriptografada");
        when(gerenteRepository.save(gerente)).thenReturn(gerente);
        when(gerenteMapper.toGetDto(gerente)).thenReturn(response);

        GerenteGetDTO resultado = gerenteService.saveGerente(dto);

        assertNotNull(resultado);
        assertEquals("Gerente Teste", resultado.getNome());
        verify(gerenteRepository).save(gerente);
        verify(passwordEncoder).encode(dto.getSenha());
        assertEquals(UserRole.GERENTE, gerente.getRole());
    }

    @Test
    void naoDeveCadastrarCpfDuplicado() {
        when(gerenteRepository.existsByCpf(dto.getCpf())).thenReturn(true);

        assertThrows(
            CPFJaCadastradoException.class,
            () -> gerenteService.saveGerente(dto)
        );

        verify(gerenteRepository, never()).save(any());
    }

    @Test
    void deveListarGerentes() {
        when(gerenteRepository.findAll()).thenReturn(List.of(gerente));
        when(gerenteMapper.toGetDTOList(List.of(gerente)))
            .thenReturn(List.of(response));

        List<GerenteGetDTO> resultado = gerenteService.getGerentes();

        assertEquals(1, resultado.size());
        verify(gerenteRepository, atLeastOnce()).findAll();
    }

    @Test
    void naoDeveListarQuandoNaoExistiremGerentes() {
        when(gerenteRepository.findAll()).thenReturn(List.of());

        assertThrows(
            NenhumDadoEncontradoException.class,
            () -> gerenteService.getGerentes()
        );
    }

    @Test
    void deveBuscarGerentePorCpf() {
        when(gerenteRepository.existsByCpf("12345678901")).thenReturn(true);
        when(gerenteRepository.findByCpf("12345678901")).thenReturn(gerente);
        when(gerenteMapper.toGetDto(gerente)).thenReturn(response);

        GerenteGetDTO resultado =
            gerenteService.getGerenteByCpf("12345678901");

        assertNotNull(resultado);
        assertEquals("Gerente Teste", resultado.getNome());
    }

    @Test
    void naoDeveBuscarCpfInexistente() {
        when(gerenteRepository.existsByCpf("00000000000")).thenReturn(false);

        assertThrows(
            CPFNaoEncontradoException.class,
            () -> gerenteService.getGerenteByCpf("00000000000")
        );
    }

    @Test
    void deveAtualizarGerente() {
        when(gerenteRepository.existsByCpf("12345678901")).thenReturn(true);
        when(gerenteRepository.findByCpf("12345678901")).thenReturn(gerente);
        when(gerenteRepository.save(gerente)).thenReturn(gerente);
        when(gerenteMapper.toGetDto(gerente)).thenReturn(response);

        GerenteGetDTO resultado =
            gerenteService.patchGerente("12345678901", dto);

        assertNotNull(resultado);
        verify(gerenteMapper).updateEntity(gerente, dto);
        verify(gerenteRepository).save(gerente);
    }

    @Test
    void naoDeveAtualizarGerenteInexistente() {
        when(gerenteRepository.existsByCpf("00000000000")).thenReturn(false);

        assertThrows(
            CPFNaoEncontradoException.class,
            () -> gerenteService.patchGerente("00000000000", dto)
        );

        verify(gerenteRepository, never()).save(any());
    }

    @Test
    void deveExcluirGerente() {
        when(gerenteRepository.existsByCpf("12345678901")).thenReturn(true);
        when(gerenteRepository.findByCpf("12345678901")).thenReturn(gerente);

        gerenteService.deleteGerenteByCpf("12345678901");

        verify(gerenteRepository).delete(gerente);
    }

    @Test
    void naoDeveExcluirGerenteInexistente() {
        when(gerenteRepository.existsByCpf("00000000000")).thenReturn(false);

        assertThrows(
            CPFNaoEncontradoException.class,
            () -> gerenteService.deleteGerenteByCpf("00000000000")
        );

        verify(gerenteRepository, never()).delete(any());
    }
}
