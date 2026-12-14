package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.assertj.core.api.Assertions.assertThat;

class CitaModelAssemblerTest {

    private final CitaModelAssembler assembler = new CitaModelAssembler();

    @Test
    void construyeEnlacesCompletosParaCitaActiva() {
        Usuario veterinario = Usuario.builder().id(2L).build();
        Mascota mascota = Mascota.builder().id(1L).propietario(Usuario.builder().id(3L).build()).build();
        Cita cita = Cita.builder().id(10L).estado("Agendada").mascota(mascota).veterinario(veterinario).build();

        EntityModel<Cita> model = assembler.toModel(cita);

        assertThat(model.getLink("self")).isPresent();
        assertThat(model.getLink("self").get().getHref()).endsWith("/api/citas/10");
        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("mascota").get().getHref()).endsWith("/api/mascotas/1");
        assertThat(model.getLink("veterinario").get().getHref()).endsWith("/api/usuarios/2");
        assertThat(model.getLink("por-mascota")).isPresent();
        assertThat(model.getLink("por-veterinario")).isPresent();
        assertThat(model.getLink("expedientes")).isPresent();
        assertThat(model.getLink("actualizar-estado")).isPresent();
        assertThat(model.getLink("cancelar")).isPresent();
    }

    @Test
    void omiteEnlacesDinamicosSiCitaEstaCompletadaOCancelada() {
        Cita completada = Cita.builder().id(1L).estado("Completada").build();
        Cita cancelada = Cita.builder().id(2L).estado("cancelada").build();

        assertThat(assembler.toModel(completada).getLink("actualizar-estado")).isEmpty();
        assertThat(assembler.toModel(completada).getLink("cancelar")).isEmpty();
        assertThat(assembler.toModel(cancelada).getLink("actualizar-estado")).isEmpty();
        assertThat(assembler.toModel(cancelada).getLink("cancelar")).isEmpty();
    }

    @Test
    void manejaRelacionesNulasSinNpe() {
        Cita cita = Cita.builder().id(5L).estado("Agendada").mascota(null).veterinario(null).build();

        EntityModel<Cita> model = assembler.toModel(cita);

        assertThat(model.getLink("self")).isPresent();
        assertThat(model.getLink("mascota")).isEmpty();
        assertThat(model.getLink("veterinario")).isEmpty();
    }

    @Test
    void manejaMascotaSinIdSinNpe() {
        Cita cita = Cita.builder().id(5L).estado("Agendada").mascota(Mascota.builder().build()).build();

        EntityModel<Cita> model = assembler.toModel(cita);

        assertThat(model.getLink("mascota")).isEmpty();
        assertThat(model.getLink("expedientes")).isEmpty();
    }
}
