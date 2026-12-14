package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.ExpedienteMedicoModelAssembler;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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

@WebMvcTest(ExpedienteMedicoController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, ExpedienteMedicoModelAssembler.class})
class ExpedienteMedicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExpedienteMedicoService expedienteMedicoService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private ExpedienteMedico expedienteEjemplo() {
        return ExpedienteMedico.builder().id(1L).fecha(LocalDateTime.parse("2026-12-20T11:00:00"))
                .descripcion("Revisión").diagnostico("Sano").tratamiento("Ninguno")
                .mascota(Mascota.builder().id(1L).build())
                .veterinario(Usuario.builder().id(2L).build())
                .build();
    }

    @Test
    void listarExpedientesRequiereAutenticacion() throws Exception {
        mockMvc.perform(get("/api/expedientes")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void listarTodosLosRegistrosDevuelveColeccionHal() throws Exception {
        when(expedienteMedicoService.listarTodosLosRegistros()).thenReturn(List.of(expedienteEjemplo()));

        mockMvc.perform(get("/api/expedientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.expedientes.length()").value(1))
                .andExpect(jsonPath("$._embedded.expedientes[0]._links.mascota.href").exists())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/expedientes")));
    }

    @Test
    @WithMockUser
    void agregarRegistroDevuelve200ConLinks() throws Exception {
        when(expedienteMedicoService.agregarRegistro(eq(1L), eq(2L), any(ExpedienteMedico.class)))
                .thenReturn(expedienteEjemplo());

        mockMvc.perform(post("/api/expedientes")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descripcion\":\"Revisión\",\"diagnostico\":\"Sano\",\"tratamiento\":\"Ninguno\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnostico").value("Sano"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/expedientes/1")));
    }

    @Test
    @WithMockUser
    void obtenerExpedienteInexistenteDevuelve404() throws Exception {
        when(expedienteMedicoService.obtenerRegistroPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/expedientes/99")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void listarPorMascotaDevuelveColeccionFiltrada() throws Exception {
        when(expedienteMedicoService.listarRegistrosPorMascota(1L)).thenReturn(List.of(expedienteEjemplo()));

        mockMvc.perform(get("/api/expedientes/mascota/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/expedientes/mascota/1")))
                .andExpect(jsonPath("$._links.coleccion.href", endsWith("/api/expedientes")));
    }

    @Test
    @WithMockUser
    void mascotaInexistenteDevuelve404() throws Exception {
        when(expedienteMedicoService.agregarRegistro(eq(99L), eq(2L), any(ExpedienteMedico.class)))
                .thenThrow(new IllegalArgumentException("Mascota no encontrada"));

        mockMvc.perform(post("/api/expedientes")
                        .param("mascotaId", "99")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Mascota no encontrada"));
    }

    @Test
    @WithMockUser
    void eliminarExpedienteDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/expedientes/1")).andExpect(status().isNoContent());
    }
}
