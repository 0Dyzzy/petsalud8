package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.ProductoModelAssembler;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, ProductoModelAssembler.class})
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private Producto productoEjemplo() {
        return Producto.builder().id(1L).nombre("Juguete").descripcion("Pelota")
                .precio(new BigDecimal("9990")).stock(10).categoria("Juguetes").build();
    }

    @Test
    void listarProductosRequiereAutenticacion() throws Exception {
        mockMvc.perform(get("/api/productos")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void listarProductosDevuelveColeccionHal() throws Exception {
        when(productoService.listarProductos()).thenReturn(List.of(productoEjemplo()));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.productos[0].nombre").value("Juguete"))
                .andExpect(jsonPath("$._embedded.productos[0]._links.misma-categoria.href").exists())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/productos")));
    }

    @Test
    @WithMockUser
    void obtenerProductoPorIdDevuelveLinks() throws Exception {
        when(productoService.obtenerProductoPorId(1L)).thenReturn(Optional.of(productoEjemplo()));

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/productos/1")));
    }

    @Test
    @WithMockUser
    void obtenerProductoInexistenteDevuelve404() throws Exception {
        when(productoService.obtenerProductoPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/productos/99")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void productoDuplicadoDevuelve400() throws Exception {
        when(productoService.agregarProducto(any(Producto.class)))
                .thenThrow(new IllegalArgumentException("El producto ya existe"));

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Juguete\",\"precio\":9990,\"stock\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El producto ya existe"));
    }

    @Test
    @WithMockUser
    void eliminarProductoReferenciadoDevuelve409() throws Exception {
        doThrow(new DataIntegrityViolationException("FK")).when(productoService).eliminarProducto(1L);

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @WithMockUser
    void listarPorCategoriaDevuelveColeccionFiltrada() throws Exception {
        when(productoService.listarProductosPorCategoria("Juguetes")).thenReturn(List.of(productoEjemplo()));

        mockMvc.perform(get("/api/productos/categoria").param("categoria", "Juguetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value(org.hamcrest.Matchers.containsString("/api/productos/categoria")))
                .andExpect(jsonPath("$._links.coleccion.href", endsWith("/api/productos")));
    }

    @Test
    @WithMockUser
    void listarStockBajoDevuelveColeccion() throws Exception {
        when(productoService.listarProductosConStockBajo(10)).thenReturn(List.of(productoEjemplo()));

        mockMvc.perform(get("/api/productos/stock-bajo").param("cantidad", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.productos.length()").value(1));
    }

    @Test
    @WithMockUser
    void cantidadInvalidaDevuelve400() throws Exception {
        mockMvc.perform(get("/api/productos/stock-bajo").param("cantidad", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
