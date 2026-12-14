package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.CitaModelAssembler;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.CitaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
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

@WebMvcTest(CitaController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, CitaModelAssembler.class})
class CitaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CitaService citaService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private Cita citaEjemplo() {
        return Cita.builder().id(1L).estado("Agendada").motivo("Control")
                .fechaHora(LocalDateTime.parse("2026-12-20T10:30:00"))
                .mascota(Mascota.builder().id(1L).build())
                .veterinario(Usuario.builder().id(2L).build())
                .build();
    }

    @Test
    void listarCitasRequiereAutenticacion() throws Exception {
        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void listarTodasLasCitasDevuelveColeccionHal() throws Exception {
        when(citaService.listarTodasLasCitas()).thenReturn(List.of(citaEjemplo()));

        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.citas[0].motivo").value("Control"))
                .andExpect(jsonPath("$._embedded.citas[0]._links.actualizar-estado.href").exists())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/citas")));
    }

    @Test
    @WithMockUser
    void agendarCitaDevuelve200ConLinks() throws Exception {
        when(citaService.agendarCita(eq(1L), eq(2L), any(LocalDateTime.class), eq("Control")))
                .thenReturn(citaEjemplo());

        mockMvc.perform(post("/api/citas")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .param("fechaHora", "2026-12-20T10:30:00")
                        .param("motivo", "Control"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Agendada"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/citas/1")));
    }

    @Test
    @WithMockUser
    void agendarCitaConFechaInvalidaDevuelve400() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .param("fechaHora", "fecha-mala")
                        .param("motivo", "Control"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser
    void obtenerCitaInexistenteDevuelve404() throws Exception {
        when(citaService.obtenerCitaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/citas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void listarCitasPorMascotaUsaSelfFiltradoYColeccionGeneral() throws Exception {
        when(citaService.listarCitasPorMascota(1L)).thenReturn(List.of(citaEjemplo()));

        mockMvc.perform(get("/api/citas/mascota/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/citas/mascota/1")))
                .andExpect(jsonPath("$._links.coleccion.href", endsWith("/api/citas")));
    }

    @Test
    @WithMockUser
    void actualizarEstadoDevuelve200() throws Exception {
        Cita completada = citaEjemplo();
        completada.setEstado("Completada");
        when(citaService.actualizarEstadoCita(1L, "Completada")).thenReturn(completada);

        mockMvc.perform(put("/api/citas/1/estado").param("estado", "Completada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Completada"));
    }

    @Test
    @WithMockUser
    void eliminarCitaDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/citas/1"))
                .andExpect(status().isNoContent());
    }
}
