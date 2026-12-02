package com.pos.api.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de las reglas de stock del modelo {@link Producto}.
 * No levantan contexto de Spring ni acceden a base de datos.
 */
public class ProductoTest {
    @Test
    @DisplayName(value = """
            Escenario: Reponer cuando el stock actual es igual al mínimo
              Dado que el producto tiene un stock actual de 5 y un stock mínimo de 5
              Cuando se evalúa si el producto necesita reposición
              Entonces el resultado debe ser verdadero
            """)
    void deberiaReponerCuandoStockActualEsMenorOIgualAlMinimo() {
        Producto producto = new Producto();
        producto.setStockActual(5);
        producto.setStockMinimo(10);
        assertTrue(producto.necesitaReposicion());
    }

    @Test
    @DisplayName(value = """
            Escenario: Reponer cuando el stock actual es menor al mínimo
              Dado que el producto tiene un stock actual de 3 y un stock mínimo de 5
              Cuando se evalúa si el producto necesita reposición
              Entonces el resultado debe ser verdadero
            """)
    void deberiaReponerCuandoStockActualEsMenorAlMinimo() {
        Producto producto = new Producto();
        producto.setStockActual(3);
        producto.setStockMinimo(10);
        assertTrue(producto.necesitaReposicion());
    }

    @Test
    @DisplayName(value = """
            Escenario: No reponer cuando el stock actual es mayor al mínimo
              Dado que el producto tiene un stock actual de 8 y un stock mínimo de 5
              Cuando se evalúa si el producto necesita reposición
              Entonces el resultado debe ser falso
            """)
    void noDeberiaReponerCuandoStockActualEsMayorAlMinimo() {
        Producto producto = new Producto();
        producto.setStockActual(8);
        producto.setStockMinimo(5);
        assertFalse(producto.necesitaReposicion());
    }

    @Test
    @DisplayName(value = """
            Escenario: Rechazar el descuento de cero unidades cuando la cantidad debe ser positiva
              Dado que el producto tiene un stock actual de 10
              Cuando se intenta descontar 0 unidades del stock
              Entonces se debe rechazar la operación con un error de cantidad inválida
              Y el stock actual debe mantenerse en 10
            """)
    void deberiaLanzarExcepcionCuandoSeIntentaDescontarCero() {
        Producto producto = new Producto();
        producto.setStockActual(10);

        assertThrows(IllegalArgumentException.class, () -> producto.descontarStock(0));
        assertEquals(10, producto.getStockActual());
    }

    @Test
    @DisplayName("""
            Escenario: No reponer cuando ambos stocks son nulos
              Dado que el producto tiene un stock actual nulo y un stock mínimo nulo
              Cuando se evalúa si el producto necesita reposición
              Entonces el resultado debe ser falso
            """)
    void noDeberiaReponerCuandoAmbosStocksSonNulos() {
        Producto producto = new Producto();
        producto.setStockActual(null);
        producto.setStockMinimo(null);

        assertFalse(producto.necesitaReposicion());
    }

    @Test
    @DisplayName("""
            Escenario: No reponer cuando el stock actual es nulo
              Dado que el producto tiene un stock actual nulo y un stock mínimo de 5
              Cuando se evalúa si el producto necesita reposición
              Entonces el resultado debe ser falso
            """)
    void noDeberiaReponerCuandoStockActualEsNulo() {
        Producto producto = new Producto();
        producto.setStockActual(null);
        producto.setStockMinimo(5);

        assertFalse(producto.necesitaReposicion());
    }

    @Test
    @DisplayName("""
            Escenario: No reponer cuando el stock mínimo es nulo
              Dado que el producto tiene un stock actual de 5 y un stock mínimo nulo
              Cuando se evalúa si el producto necesita reposición
              Entonces el resultado debe ser falso
            """)
    void noDeberiaReponerCuandoStockMinimoEsNulo() {
        Producto producto = new Producto();
        producto.setStockActual(5);
        producto.setStockMinimo(null);

        assertFalse(producto.necesitaReposicion());
    }

    @Test
    @DisplayName("""
            Escenario: Rechazar descuento con cantidad negativa
              Dado que el producto tiene un stock actual de 10
              Cuando se intenta descontar -1 unidades del stock
              Entonces se debe lanzar IllegalArgumentException
            """)
    void deberiaLanzarExcepcionAlDescontarCantidadNegativa() {
        Producto producto = new Producto();
        producto.setStockActual(10);

        assertThrows(IllegalArgumentException.class, () -> producto.descontarStock(-1));
    }

    @Test
    @DisplayName("""
            Escenario: Rechazar descuento cuando el stock actual es nulo
              Dado que el producto tiene un stock actual nulo
              Cuando se intenta descontar 3 unidades del stock
              Entonces se debe lanzar IllegalArgumentException
            """)
    void deberiaLanzarExcepcionAlDescontarCuandoStockActualEsNulo() {
        Producto producto = new Producto();
        producto.setStockActual(null);

        assertThrows(IllegalArgumentException.class, () -> producto.descontarStock(3));
    }

    @Test
    @DisplayName("""
            Escenario: Rechazar descuento cuando la cantidad supera el stock disponible
              Dado que el producto tiene un stock actual de 5
              Cuando se intenta descontar 8 unidades del stock
              Entonces se debe lanzar IllegalArgumentException
            """)
    void deberiaLanzarExcepcionCuandoCantidadEsMayorAlStock() {
        Producto producto = new Producto();
        producto.setStockActual(5);

        assertThrows(IllegalArgumentException.class, () -> producto.descontarStock(8));
    }

    @Test
    @DisplayName("""
            Escenario: Descontar una cantidad válida dentro del stock disponible
              Dado que el producto tiene un stock actual de 10
              Cuando se descuentan 3 unidades del stock
              Entonces el stock actual debe quedar en 7
            """)
    void deberiaDescontarStockCuandoCantidadEsValida() {
        Producto producto = new Producto();
        producto.setStockActual(10);

        producto.descontarStock(3);

        assertEquals(7, producto.getStockActual());
    }

    @Test
    @DisplayName("""
            Escenario: Sumar unidades al stock disponible
              Dado que el producto tiene un stock actual de 10
              Cuando se agregan 5 unidades
              Entonces el stock actual debe quedar en 15
            """)
    void deberiaAgregarStockCuandoCantidadEsValida() {
        Producto producto = new Producto();
        producto.setStockActual(10);

        producto.agregarStock(5);

        assertEquals(15, producto.getStockActual());
    }

    @Test
    @DisplayName("""
            Escenario: Sumar unidades cuando el stock actual es nulo
              Dado que el producto no tiene stock registrado
              Cuando se agregan 4 unidades
              Entonces el stock actual debe quedar en 4
            """)
    void deberiaAgregarStockCuandoStockActualEsNulo() {
        Producto producto = new Producto();
        producto.setStockActual(null);

        producto.agregarStock(4);

        assertEquals(4, producto.getStockActual());
    }

    @Test
    @DisplayName("""
            Escenario: Rechazar suma de cero o cantidades negativas
              Dado que el producto tiene un stock actual de 10
              Cuando se intenta agregar 0 o -1 unidades
              Entonces se debe lanzar IllegalArgumentException
              Y el stock actual debe mantenerse en 10
            """)
    void deberiaRechazarAgregarStockNoPositivo() {
        Producto producto = new Producto();
        producto.setStockActual(10);

        assertThrows(IllegalArgumentException.class, () -> producto.agregarStock(0));
        assertThrows(IllegalArgumentException.class, () -> producto.agregarStock(-1));
        assertEquals(10, producto.getStockActual());
    }

    @Test
    @DisplayName("""
            Escenario: Ajustar el stock al valor contado
              Dado que el producto tiene un stock actual de 10
              Cuando se ajusta el stock a 3
              Entonces el stock actual debe quedar en 3
            """)
    void deberiaAjustarStockAlValorContado() {
        Producto producto = new Producto();
        producto.setStockActual(10);

        producto.ajustarStock(3);

        assertEquals(3, producto.getStockActual());
    }

    @Test
    @DisplayName("""
            Escenario: Rechazar ajuste con cantidad negativa
              Dado que el producto tiene un stock actual de 10
              Cuando se ajusta el stock a -1
              Entonces se debe lanzar IllegalArgumentException
              Y el stock actual debe mantenerse en 10
            """)
    void deberiaRechazarAjusteNegativo() {
        Producto producto = new Producto();
        producto.setStockActual(10);

        assertThrows(IllegalArgumentException.class, () -> producto.ajustarStock(-1));
        assertEquals(10, producto.getStockActual());
    }
}
