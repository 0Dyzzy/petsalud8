package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.MascotaModelAssembler;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.MascotaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MascotaController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, MascotaModelAssembler.class})
class MascotaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MascotaService mascotaService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private Mascota mascotaEjemplo() {
        return Mascota.builder().id(1L).nombre("Firulais").especie("Perro")
                .propietario(Usuario.builder().id(3L).build()).build();
    }

    @Test
    void listarMascotasRequiereAutenticacion() throws Exception {
        mockMvc.perform(get("/api/mascotas")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void listarTodasLasMascotasDevuelveColeccionHal() throws Exception {
        when(mascotaService.listarTodasLasMascotas()).thenReturn(List.of(mascotaEjemplo()));

        mockMvc.perform(get("/api/mascotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.mascotas[0].nombre").value("Firulais"))
                .andExpect(jsonPath("$._embedded.mascotas[0]._links.propietario.href").exists())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/mascotas")));
    }

    @Test
    @WithMockUser
    void registrarMascotaDevuelve200ConLinks() throws Exception {
        when(mascotaService.registrarMascota(any(Mascota.class), eq(3L))).thenReturn(mascotaEjemplo());

        mockMvc.perform(post("/api/mascotas/propietario/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Firulais\",\"especie\":\"Perro\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/mascotas/1")));
    }

    @Test
    @WithMockUser
    void obtenerMascotaInexistenteDevuelve404() throws Exception {
        when(mascotaService.obtenerMascotaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/mascotas/99")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void listarPorPropietarioDevuelveColeccionFiltrada() throws Exception {
        when(mascotaService.listarMascotasPorPropietario(3L)).thenReturn(List.of(mascotaEjemplo()));

        mockMvc.perform(get("/api/mascotas/propietario/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/mascotas/propietario/3")))
                .andExpect(jsonPath("$._links.coleccion.href", endsWith("/api/mascotas")));
    }

    @Test
    @WithMockUser
    void propietarioInexistenteDevuelve404() throws Exception {
        when(mascotaService.registrarMascota(any(Mascota.class), eq(99L)))
                .thenThrow(new IllegalArgumentException("Propietario no encontrado"));

        mockMvc.perform(post("/api/mascotas/propietario/99")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Propietario no encontrado"));
    }

    @Test
    @WithMockUser
    void eliminarMascotaDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/mascotas/1")).andExpect(status().isNoContent());
    }
}
