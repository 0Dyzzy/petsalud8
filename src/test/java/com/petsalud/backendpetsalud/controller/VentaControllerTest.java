package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.VentaModelAssembler;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.VentaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VentaController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, VentaModelAssembler.class})
class VentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VentaService ventaService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private Venta ventaEjemplo() {
        return Venta.builder().id(1L).fecha(LocalDateTime.parse("2026-12-20T13:00:00"))
                .total(new BigDecimal("9990"))
                .usuario(Usuario.builder().id(3L).build())
                .productos(List.of(Producto.builder().id(1L).build()))
                .build();
    }

    @Test
    void listarVentasRequiereAutenticacion() throws Exception {
        mockMvc.perform(get("/api/ventas")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void listarTodasLasVentasDevuelveColeccionHal() throws Exception {
        when(ventaService.listarTodasLasVentas()).thenReturn(List.of(ventaEjemplo()));

        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.ventas[0].total").value(9990))
                .andExpect(jsonPath("$._embedded.ventas[0]._links.usuario.href").exists())
                .andExpect(jsonPath("$._embedded.ventas[0]._links.productos.href").exists())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/ventas")));
    }

    @Test
    @WithMockUser
    void obtenerVentaInexistenteDevuelve404() throws Exception {
        when(ventaService.obtenerVentaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ventas/99")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void realizarVentaDevuelve200ConLinks() throws Exception {
        when(ventaService.realizarVenta(eq(3L), eq(List.of(1L)))).thenReturn(ventaEjemplo());

        mockMvc.perform(post("/api/ventas").param("usuarioId", "3")
                        .contentType(MediaType.APPLICATION_JSON).content("[1]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/ventas/1")));
    }

    @Test
    @WithMockUser
    void ventaSinStockDevuelve400() throws Exception {
        when(ventaService.realizarVenta(eq(3L), eq(List.of(1L))))
                .thenThrow(new IllegalArgumentException("El producto Juguete no tiene stock disponible"));

        mockMvc.perform(post("/api/ventas").param("usuarioId", "3")
                        .contentType(MediaType.APPLICATION_JSON).content("[1]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El producto Juguete no tiene stock disponible"));
    }

    @Test
    @WithMockUser
    void ventaConProductoInexistenteDevuelve404() throws Exception {
        when(ventaService.realizarVenta(eq(3L), eq(List.of(99L))))
                .thenThrow(new IllegalArgumentException("Algunos productos no fueron encontrados"));

        mockMvc.perform(post("/api/ventas").param("usuarioId", "3")
                        .contentType(MediaType.APPLICATION_JSON).content("[99]"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Algunos productos no fueron encontrados"));
    }

    @Test
    @WithMockUser
    void listarVentasPorUsuarioDevuelveColeccionFiltrada() throws Exception {
        when(ventaService.listarVentasPorUsuario(3L)).thenReturn(List.of(ventaEjemplo()));

        mockMvc.perform(get("/api/ventas/usuario/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/ventas/usuario/3")))
                .andExpect(jsonPath("$._links.coleccion.href", endsWith("/api/ventas")));
    }
}
