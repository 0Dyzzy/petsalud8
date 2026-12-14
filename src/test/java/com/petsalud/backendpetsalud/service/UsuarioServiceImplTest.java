package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(usuarioService, "passwordEncoder", passwordEncoder);
    }

    @Test
    void registrarUsuarioCifraPasswordYFuerzaRolCliente() {
        Usuario usuario = Usuario.builder()
                .email("nuevo@petsalud.com")
                .password("clave123")
                .nombre("Nuevo")
                .rol(Rol.ADMIN)
                .build();
        when(usuarioRepository.findByEmail("nuevo@petsalud.com")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = usuarioService.registrarUsuario(usuario);

        assertEquals(Rol.CLIENTE, resultado.getRol());
        assertNotEquals("clave123", resultado.getPassword());
        assertTrue(passwordEncoder.matches("clave123", resultado.getPassword()));
    }

    @Test
    void registrarUsuarioRechazaEmailDuplicado() {
        Usuario existente = Usuario.builder().id(1L).email("cliente@petsalud.com").build();
        Usuario nuevo = Usuario.builder().email("cliente@petsalud.com").password("clave123").build();
        when(usuarioRepository.findByEmail("cliente@petsalud.com")).thenReturn(Optional.of(existente));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(nuevo));
        assertEquals("El email ya está registrado", ex.getMessage());
        verify(usuarioRepository, never()).save(any());
    }
}
