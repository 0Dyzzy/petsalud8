package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.UsuarioModelAssembler;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, UsuarioModelAssembler.class})
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    @Test
    void endpointProtegidoSinCredencialesDevuelve401() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registroEsPublicoYNoExponePassword() throws Exception {
        Usuario registrado = Usuario.builder().id(10L).email("nuevo@petsalud.com")
                .password("$2a$10$hashsecreto").nombre("Nuevo").rol(Rol.CLIENTE).build();
        when(usuarioService.registrarUsuario(any(Usuario.class))).thenReturn(registrado);

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Usuario.builder()
                                .email("nuevo@petsalud.com").password("clave123").nombre("Nuevo").build())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nuevo@petsalud.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/usuarios/10")));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void listarUsuariosDevuelveColeccionHal() throws Exception {
        when(usuarioService.listarUsuarios()).thenReturn(List.of(
                Usuario.builder().id(1L).email("admin@petsalud.com").password("hash").rol(Rol.ADMIN).build(),
                Usuario.builder().id(3L).email("cliente@petsalud.com").password("hash").rol(Rol.CLIENTE).build()));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.usuarios").isArray())
                .andExpect(jsonPath("$._embedded.usuarios.length()").value(2))
                .andExpect(jsonPath("$._embedded.usuarios[0].password").doesNotExist())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/usuarios")));
    }

    @Test
    @WithMockUser
    void obtenerUsuarioPorIdDevuelveRecursoConLinks() throws Exception {
        when(usuarioService.obtenerUsuarioPorId(1L)).thenReturn(Optional.of(
                Usuario.builder().id(1L).email("admin@petsalud.com").rol(Rol.ADMIN).build()));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@petsalud.com"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/usuarios/1")))
                .andExpect(jsonPath("$._links.mascotas.href").exists());
    }

    @Test
    @WithMockUser
    void obtenerUsuarioInexistenteDevuelve404() throws Exception {
        when(usuarioService.obtenerUsuarioPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void emailDuplicadoDevuelve400ConApiError() throws Exception {
        when(usuarioService.registrarUsuario(any(Usuario.class)))
                .thenThrow(new IllegalArgumentException("El email ya está registrado"));

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"cliente@petsalud.com\",\"password\":\"clave123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("El email ya está registrado"))
                .andExpect(jsonPath("$.path").value("/api/usuarios/registro"));
    }
}
