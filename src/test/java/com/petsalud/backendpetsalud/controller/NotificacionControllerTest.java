package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.NotificacionModelAssembler;
import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.NotificacionService;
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

@WebMvcTest(NotificacionController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, NotificacionModelAssembler.class})
class NotificacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificacionService notificacionService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private Notificacion notificacionEjemplo(boolean leida) {
        return Notificacion.builder().id(1L).mensaje("Recordatorio").tipo("Recordatorio")
                .fecha(LocalDateTime.parse("2026-12-20T09:00:00")).leida(leida)
                .usuario(Usuario.builder().id(3L).build()).build();
    }

    @Test
    void listarNotificacionesRequiereAutenticacion() throws Exception {
        mockMvc.perform(get("/api/notificaciones")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void listarTodasLasNotificacionesDevuelveColeccionHal() throws Exception {
        when(notificacionService.listarTodasLasNotificaciones()).thenReturn(List.of(notificacionEjemplo(false)));

        mockMvc.perform(get("/api/notificaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.notificaciones[0].mensaje").value("Recordatorio"))
                .andExpect(jsonPath("$._embedded.notificaciones[0]._links.marcar-leida.href").exists())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/notificaciones")));
    }

    @Test
    @WithMockUser
    void notificacionLeidaNoIncluyeMarcarLeida() throws Exception {
        when(notificacionService.obtenerNotificacionPorId(1L)).thenReturn(Optional.of(notificacionEjemplo(true)));

        mockMvc.perform(get("/api/notificaciones/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.marcar-leida").doesNotExist())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/notificaciones/1")));
    }

    @Test
    @WithMockUser
    void enviarNotificacionDevuelve200ConLinks() throws Exception {
        when(notificacionService.enviarNotificacion(eq(3L), any(Notificacion.class)))
                .thenReturn(notificacionEjemplo(false));

        mockMvc.perform(post("/api/notificaciones/usuario/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mensaje\":\"Recordatorio\",\"tipo\":\"Recordatorio\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.marcar-leida.href").exists());
    }

    @Test
    @WithMockUser
    void obtenerNotificacionInexistenteDevuelve404() throws Exception {
        when(notificacionService.obtenerNotificacionPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/notificaciones/99")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void listarNoLeidasDevuelveColeccionConEnlaces() throws Exception {
        when(notificacionService.listarNotificacionesNoLeidas(3L)).thenReturn(List.of(notificacionEjemplo(false)));

        mockMvc.perform(get("/api/notificaciones/usuario/3/no-leidas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/notificaciones/usuario/3/no-leidas")))
                .andExpect(jsonPath("$._links.por-usuario.href").exists())
                .andExpect(jsonPath("$._links.coleccion.href", endsWith("/api/notificaciones")));
    }

    @Test
    @WithMockUser
    void marcarComoLeidaDevuelve204() throws Exception {
        mockMvc.perform(put("/api/notificaciones/1/leida")).andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminarNotificacionDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/notificaciones/1")).andExpect(status().isNoContent());
    }
}
