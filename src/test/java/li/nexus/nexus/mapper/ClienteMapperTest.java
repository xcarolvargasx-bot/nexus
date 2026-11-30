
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

import li.nexus.nexus.dto.ClienteGetDTO;
import li.nexus.nexus.dto.ClientePostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.enums.CategoriaCliente;

class ClienteMapperTest {

    private ClienteMapper clienteMapper;

    private Cliente cliente;

    private ClientePostDTO dto;

    @BeforeEach
    void configurar() {

        clienteMapper = Mappers.getMapper(ClienteMapper.class);

        cliente = new Cliente();

        cliente.setId(1L);
        cliente.setNome("Cliente Teste");
        cliente.setEmail("cliente@email.com");
        cliente.setTelefone("48999999999");
        cliente.setLimite(5000.0);
        cliente.setCnpj("12345678000199");
        cliente.setCategoria(CategoriaCliente.BASICO);

        dto = new ClientePostDTO(
            "Cliente Teste",
            "cliente@email.com",
            "48999999999",
            5000.0,
            "12345678000199",
            CategoriaCliente.BASICO
        );
    }

    @Test
    void deveConverterDtoParaEntidade() {

        Cliente resultado = clienteMapper.toEntity(dto);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(dto.getNome(), resultado.getNome()),
            () -> assertEquals(dto.getEmail(), resultado.getEmail()),
            () -> assertEquals(dto.getTelefone(), resultado.getTelefone()),
            () -> assertEquals(dto.getLimite(), resultado.getLimite()),
            () -> assertEquals(dto.getCnpj(), resultado.getCnpj()),
            () -> assertEquals(dto.getCategoria(), resultado.getCategoria())
        );
    }

    @Test
    void naoDeveGerarIdAoConverterDtoParaEntidade() {

        Cliente resultado = clienteMapper.toEntity(dto);

        assertNotNull(resultado);
        assertNull(resultado.getId());
    }

    @Test
    void deveConverterClienteVipParaEntidade() {

        dto.setCategoria(CategoriaCliente.VIP);

        Cliente resultado = clienteMapper.toEntity(dto);

        assertEquals(
            CategoriaCliente.VIP,
            resultado.getCategoria()
        );
    }

    @Test
    void deveRetornarNuloAoConverterDtoNulo() {

        Cliente resultado = clienteMapper.toEntity(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterEntidadeParaDto() {

        ClienteGetDTO resultado =
            clienteMapper.toGetDTO(cliente);

        assertNotNull(resultado);

        assertAll(
            () -> assertEquals(cliente.getNome(), resultado.getNome()),
            () -> assertEquals(cliente.getEmail(), resultado.getEmail()),
            () -> assertEquals(cliente.getTelefone(), resultado.getTelefone()),
            () -> assertEquals(cliente.getLimite(), resultado.getLimite()),
            () -> assertEquals(cliente.getCnpj(), resultado.getCnpj()),
            () -> assertEquals(cliente.getCategoria(), resultado.getCategoria())
        );
    }

    @Test
    void deveConverterClienteVipParaDto() {

        cliente.setCategoria(CategoriaCliente.VIP);

        ClienteGetDTO resultado =
            clienteMapper.toGetDTO(cliente);

        assertEquals(
            CategoriaCliente.VIP,
            resultado.getCategoria()
        );
    }

    @Test
    void deveRetornarNuloAoConverterEntidadeNula() {

        ClienteGetDTO resultado =
            clienteMapper.toGetDTO(null);

        assertNull(resultado);
    }

    @Test
    void deveConverterListaDeClientes() {

        Cliente segundoCliente = new Cliente();

        segundoCliente.setId(2L);
        segundoCliente.setNome("Segundo Cliente");
        segundoCliente.setEmail("segundo@email.com");
        segundoCliente.setTelefone("48988888888");
        segundoCliente.setLimite(10000.0);
        segundoCliente.setCnpj("98765432000188");
        segundoCliente.setCategoria(CategoriaCliente.VIP);

        List<ClienteGetDTO> resultado =
            clienteMapper.toGetDTOList(
                List.of(cliente, segundoCliente)
            );

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        assertAll(
            () -> assertEquals(
                "Cliente Teste",
                resultado.get(0).getNome()
            ),
            () -> assertEquals(
                "Segundo Cliente",
                resultado.get(1).getNome()
            ),
            () -> assertEquals(
                CategoriaCliente.VIP,
                resultado.get(1).getCategoria()
            )
        );
    }

    @Test
    void deveConverterListaVazia() {

        List<ClienteGetDTO> resultado =
            clienteMapper.toGetDTOList(List.of());

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarNuloAoConverterListaNula() {

        List<ClienteGetDTO> resultado =
            clienteMapper.toGetDTOList(null);

        assertNull(resultado);
    }

    @Test
    void deveAtualizarTodosOsCamposDoCliente() {

        ClientePostDTO atualizacao = new ClientePostDTO(
            "Novo Nome",
            "novo@email.com",
            "48977777777",
            8000.0,
            "98765432000188",
            CategoriaCliente.VIP
        );

        clienteMapper.updateEntity(cliente, atualizacao);

        assertAll(
            () -> assertEquals("Novo Nome", cliente.getNome()),
            () -> assertEquals("novo@email.com", cliente.getEmail()),
            () -> assertEquals("48977777777", cliente.getTelefone()),
            () -> assertEquals(8000.0, cliente.getLimite()),
            () -> assertEquals("98765432000188", cliente.getCnpj()),
            () -> assertEquals(CategoriaCliente.VIP, cliente.getCategoria())
        );
    }

    @Test
    void devePreservarIdAoAtualizarCliente() {

        dto.setNome("Nome Atualizado");

        clienteMapper.updateEntity(cliente, dto);

        assertEquals(1L, cliente.getId());
        assertEquals("Nome Atualizado", cliente.getNome());
    }

    @Test
    void deveAtualizarSomenteNome() {

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setNome("Novo Nome");

        clienteMapper.updateEntity(cliente, atualizacao);

        assertAll(
            () -> assertEquals("Novo Nome", cliente.getNome()),
            () -> assertEquals("cliente@email.com", cliente.getEmail()),
            () -> assertEquals("48999999999", cliente.getTelefone()),
            () -> assertEquals(5000.0, cliente.getLimite()),
            () -> assertEquals("12345678000199", cliente.getCnpj()),
            () -> assertEquals(CategoriaCliente.BASICO, cliente.getCategoria()),
            () -> assertEquals(1L, cliente.getId())
        );
    }

    @Test
    void deveAtualizarSomenteLimite() {

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setLimite(15000.0);

        clienteMapper.updateEntity(cliente, atualizacao);

        assertEquals(15000.0, cliente.getLimite());
        assertEquals("Cliente Teste", cliente.getNome());
        assertEquals(1L, cliente.getId());
    }

    @Test
    void deveAtualizarSomenteCategoria() {

        ClientePostDTO atualizacao = new ClientePostDTO();

        atualizacao.setCategoria(CategoriaCliente.VIP);

        clienteMapper.updateEntity(cliente, atualizacao);

        assertEquals(CategoriaCliente.VIP, cliente.getCategoria());
        assertEquals("Cliente Teste", cliente.getNome());
        assertEquals(5000.0, cliente.getLimite());
    }

    @Test
    void deveIgnorarCamposNulosNaAtualizacao() {

        ClientePostDTO atualizacao = new ClientePostDTO();

        clienteMapper.updateEntity(cliente, atualizacao);

        assertAll(
            () -> assertEquals(1L, cliente.getId()),
            () -> assertEquals("Cliente Teste", cliente.getNome()),
            () -> assertEquals("cliente@email.com", cliente.getEmail()),
            () -> assertEquals("48999999999", cliente.getTelefone()),
            () -> assertEquals(5000.0, cliente.getLimite()),
            () -> assertEquals("12345678000199", cliente.getCnpj()),
            () -> assertEquals(CategoriaCliente.BASICO, cliente.getCategoria())
        );
    }

    @Test
    void devePreservarEntidadeQuandoDtoForNulo() {

        clienteMapper.updateEntity(cliente, null);

        assertAll(
            () -> assertEquals(1L, cliente.getId()),
            () -> assertEquals("Cliente Teste", cliente.getNome()),
            () -> assertEquals("cliente@email.com", cliente.getEmail()),
            () -> assertEquals("48999999999", cliente.getTelefone()),
            () -> assertEquals(5000.0, cliente.getLimite()),
            () -> assertEquals("12345678000199", cliente.getCnpj()),
            () -> assertEquals(CategoriaCliente.BASICO, cliente.getCategoria())
        );
    }
}
