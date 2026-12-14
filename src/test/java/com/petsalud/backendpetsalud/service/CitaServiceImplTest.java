package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock
    private CitaRepository citaRepository;
    @Mock
    private MascotaRepository mascotaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    @Test
    void agendarCitaCreaConEstadoAgendada() {
        Mascota mascota = Mascota.builder().id(1L).nombre("Firulais").build();
        Usuario veterinario = Usuario.builder().id(2L).email("vet@petsalud.com").build();
        LocalDateTime fecha = LocalDateTime.parse("2026-12-20T10:30:00");
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita cita = citaService.agendarCita(1L, 2L, fecha, "Control");

        assertEquals("Agendada", cita.getEstado());
        assertEquals(mascota, cita.getMascota());
        assertEquals(veterinario, cita.getVeterinario());
        assertEquals(fecha, cita.getFechaHora());
    }

    @Test
    void agendarCitaFallaSiMascotaNoExiste() {
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(99L, 2L, LocalDateTime.now(), "Control"));
        assertEquals("Mascota no encontrada", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void agendarCitaFallaSiVeterinarioNoExiste() {
        Mascota mascota = Mascota.builder().id(1L).build();
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(1L, 99L, LocalDateTime.now(), "Control"));
        assertEquals("Veterinario no encontrado", ex.getMessage());
    }

    @Test
    void actualizarEstadoCitaCambiaEstado() {
        Cita cita = Cita.builder().id(1L).estado("Agendada").build();
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita actualizada = citaService.actualizarEstadoCita(1L, "Completada");

        assertEquals("Completada", actualizada.getEstado());
    }

    @Test
    void actualizarEstadoCitaFallaSiNoExiste() {
        when(citaRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(99L, "Completada"));
        assertEquals("Cita no encontrada", ex.getMessage());
    }
}
