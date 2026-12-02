package com.pos.api.application.usecase;

import com.pos.api.domain.exception.CategoriaDuplicadaException;
import com.pos.api.domain.exception.CategoriaNoEncontradaException;
import com.pos.api.domain.exception.MarcaDuplicadaException;
import com.pos.api.domain.exception.ProveedorDuplicadoException;
import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.model.Marca;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.domain.port.ICategoriaRepositoryPort;
import com.pos.api.domain.port.IMarcaRepositoryPort;
import com.pos.api.domain.port.IProveedorRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de los casos de uso de catálogos.
 * Usan Mockito para aislar la persistencia y verificar reglas de validación.
 */
@ExtendWith(MockitoExtension.class)
class CatalogosUseCaseTest {

    @Mock
    private ICategoriaRepositoryPort categoriaRepository;
    @Mock
    private IMarcaRepositoryPort marcaRepository;
    @Mock
    private IProveedorRepositoryPort proveedorRepository;

    @Test
    @DisplayName("Crear categoría normaliza el nombre y la deja activa")
    void deberiaCrearCategoriaActivaYNormalizada() {
        CrearCategoriaUseCase useCase = new CrearCategoriaUseCase(categoriaRepository);
        Categoria categoria = new Categoria("  Bebidas  ");
        when(categoriaRepository.existsByNombre("Bebidas")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Categoria resultado = useCase.execute(categoria);

        assertEquals("Bebidas", resultado.getNombre());
        assertTrue(resultado.getEstaActivo());
        verify(categoriaRepository).save(categoria);
    }

    @Test
    @DisplayName("Crear categoría duplicada lanza excepción de conflicto")
    void deberiaRechazarCategoriaDuplicada() {
        CrearCategoriaUseCase useCase = new CrearCategoriaUseCase(categoriaRepository);
        when(categoriaRepository.existsByNombre("Bebidas")).thenReturn(true);

        assertThrows(CategoriaDuplicadaException.class,
                () -> useCase.execute(new Categoria("Bebidas")));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar categoría inexistente lanza excepción 404")
    void deberiaRechazarActualizacionDeCategoriaInexistente() {
        ActualizarCategoriaUseCase useCase = new ActualizarCategoriaUseCase(categoriaRepository);
        UUID categoriaId = UUID.randomUUID();
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.empty());

        assertThrows(CategoriaNoEncontradaException.class,
                () -> useCase.actualizar(categoriaId, new Categoria("Bebidas")));
    }

    @Test
    @DisplayName("Actualizar categoría conserva el estado cuando no se envía estaActivo")
    void deberiaConservarEstadoAlActualizarCategoria() {
        ActualizarCategoriaUseCase useCase = new ActualizarCategoriaUseCase(categoriaRepository);
        UUID categoriaId = UUID.randomUUID();
        Categoria existente = new Categoria("Bebidas");
        existente.setCategoriaId(categoriaId);
        existente.setEstaActivo(true);
        Categoria cambios = new Categoria("Bebidas sin gas");
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(existente));
        when(categoriaRepository.existsByNombreAndCategoriaIdNot("Bebidas sin gas", categoriaId)).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Categoria resultado = useCase.actualizar(categoriaId, cambios);

        assertEquals("Bebidas sin gas", resultado.getNombre());
        assertTrue(resultado.getEstaActivo());
    }

    @Test
    @DisplayName("Crear marca duplicada lanza excepción de conflicto")
    void deberiaRechazarMarcaDuplicada() {
        CrearMarcaUseCase useCase = new CrearMarcaUseCase(marcaRepository);
        when(marcaRepository.existsByNombre("Marca Demo")).thenReturn(true);

        assertThrows(MarcaDuplicadaException.class,
                () -> useCase.execute(new Marca("Marca Demo")));
    }

    @Test
    @DisplayName("Crear proveedor normaliza campos opcionales y lo deja activo")
    void deberiaCrearProveedorNormalizado() {
        CrearProveedorUseCase useCase = new CrearProveedorUseCase(proveedorRepository);
        Proveedor proveedor = new Proveedor();
        proveedor.setNombre("  Proveedor Demo  ");
        proveedor.setDocumentoFiscal("  123456789  ");
        proveedor.setEmail("   ");
        when(proveedorRepository.existsByDocumentoFiscal("123456789")).thenReturn(false);
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(inv -> inv.getArgument(0));

        Proveedor resultado = useCase.execute(proveedor);

        assertEquals("Proveedor Demo", resultado.getNombre());
        assertEquals("123456789", resultado.getDocumentoFiscal());
        assertNull(resultado.getEmail());
        assertTrue(resultado.getEstaActivo());
    }

    @Test
    @DisplayName("Crear proveedor con documento fiscal duplicado lanza excepción de conflicto")
    void deberiaRechazarProveedorDuplicado() {
        CrearProveedorUseCase useCase = new CrearProveedorUseCase(proveedorRepository);
        Proveedor proveedor = new Proveedor("Proveedor Demo");
        proveedor.setDocumentoFiscal("123456789");
        when(proveedorRepository.existsByDocumentoFiscal("123456789")).thenReturn(true);

        assertThrows(ProveedorDuplicadoException.class, () -> useCase.execute(proveedor));
        verify(proveedorRepository, never()).save(any());
    }
}
