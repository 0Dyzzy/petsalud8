package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Test
    void agregarProductoRechazaNombreDuplicado() {
        Producto existente = Producto.builder().id(1L).nombre("Juguete").build();
        Producto nuevo = Producto.builder().nombre("Juguete").precio(BigDecimal.TEN).stock(1).build();
        when(productoRepository.findByNombre("Juguete")).thenReturn(Optional.of(existente));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productoService.agregarProducto(nuevo));
        assertEquals("El producto ya existe", ex.getMessage());
        verify(productoRepository, never()).save(any());
    }

    @Test
    void agregarProductoGuardaSiNoExiste() {
        Producto nuevo = Producto.builder().nombre("Juguete").precio(BigDecimal.TEN).stock(1).build();
        when(productoRepository.findByNombre("Juguete")).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = productoService.agregarProducto(nuevo);

        assertEquals("Juguete", guardado.getNombre());
    }

    @Test
    void listarProductosConStockBajoDelegaAlRepositorio() {
        List<Producto> esperados = List.of(Producto.builder().id(1L).stock(3).build());
        when(productoRepository.findByStockLessThan(10)).thenReturn(esperados);

        List<Producto> resultado = productoService.listarProductosConStockBajo(10);

        assertEquals(esperados, resultado);
        verify(productoRepository).findByStockLessThan(10);
    }
}
