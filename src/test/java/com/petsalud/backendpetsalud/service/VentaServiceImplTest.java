package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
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
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    @Test
    void realizarVentaDescuentaStockYCalculaTotal() {
        Usuario usuario = Usuario.builder().id(3L).build();
        Producto p1 = Producto.builder().id(1L).nombre("Alimento").precio(new BigDecimal("5000")).stock(5).build();
        Producto p2 = Producto.builder().id(2L).nombre("Juguete").precio(new BigDecimal("3000")).stock(2).build();
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(p1, p2));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta venta = ventaService.realizarVenta(3L, List.of(1L, 2L));

        assertEquals(new BigDecimal("8000"), venta.getTotal());
        assertEquals(4, p1.getStock());
        assertEquals(1, p2.getStock());
        assertEquals(usuario, venta.getUsuario());
        verify(productoRepository, times(2)).save(any(Producto.class));
    }

    @Test
    void realizarVentaFallaSiProductoNoTieneStock() {
        Usuario usuario = Usuario.builder().id(3L).build();
        Producto p1 = Producto.builder().id(1L).nombre("Alimento").precio(new BigDecimal("5000")).stock(0).build();
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findAllById(List.of(1L))).thenReturn(List.of(p1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(3L, List.of(1L)));
        assertTrue(ex.getMessage().contains("no tiene stock disponible"));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void realizarVentaFallaSiAlgunProductoNoExiste() {
        Usuario usuario = Usuario.builder().id(3L).build();
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(Producto.builder().id(1L).build()));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(3L, List.of(1L, 2L)));
        assertEquals("Algunos productos no fueron encontrados", ex.getMessage());
    }

    @Test
    void realizarVentaFallaSiUsuarioNoExiste() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(99L, List.of(1L)));
        assertEquals("Usuario no encontrado", ex.getMessage());
    }
}
