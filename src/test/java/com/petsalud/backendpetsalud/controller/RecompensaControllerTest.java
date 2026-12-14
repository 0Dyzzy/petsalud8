package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.RecompensaModelAssembler;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.RecompensaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecompensaController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, RecompensaModelAssembler.class})
class RecompensaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecompensaService recompensaService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private Recompensa recompensaEjemplo() {
        return Recompensa.builder().id(1L).puntos(10).descripcion("Compra")
                .fecha(LocalDateTime.parse("2026-12-20T12:00:00"))
                .usuario(Usuario.builder().id(3L).build()).build();
    }

    @Test
    void listarRecompensasRequiereAutenticacion() throws Exception {
        mockMvc.perform(get("/api/recompensas")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void listarTodasLasRecompensasDevuelveColeccionHal() throws Exception {
        when(recompensaService.listarTodasLasRecompensas()).thenReturn(List.of(recompensaEjemplo()));

        mockMvc.perform(get("/api/recompensas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.recompensas[0].puntos").value(10))
                .andExpect(jsonPath("$._embedded.recompensas[0]._links.usuario.href").exists())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/recompensas")));
    }

    @Test
    @WithMockUser
    void agregarRecompensaDevuelve200ConLinks() throws Exception {
        when(recompensaService.agregarRecompensa(eq(3L), any(Recompensa.class))).thenReturn(recompensaEjemplo());

        mockMvc.perform(post("/api/recompensas/usuario/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntos\":10,\"descripcion\":\"Compra\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/recompensas/1")));
    }

    @Test
    @WithMockUser
    void obtenerRecompensaInexistenteDevuelve404() throws Exception {
        when(recompensaService.obtenerRecompensaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/recompensas/99")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void listarPorUsuarioDevuelveColeccionFiltrada() throws Exception {
        when(recompensaService.listarRecompensasPorUsuario(3L)).thenReturn(List.of(recompensaEjemplo()));

        mockMvc.perform(get("/api/recompensas/usuario/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/recompensas/usuario/3")))
                .andExpect(jsonPath("$._links.coleccion.href", endsWith("/api/recompensas")));
    }

    @Test
    @WithMockUser
    void eliminarRecompensaDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/recompensas/1")).andExpect(status().isNoContent());
    }
}
