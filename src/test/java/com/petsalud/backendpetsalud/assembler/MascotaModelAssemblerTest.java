package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.assertj.core.api.Assertions.assertThat;

class MascotaModelAssemblerTest {

    private final MascotaModelAssembler assembler = new MascotaModelAssembler();

    @Test
    void construyeEnlacesDeMascotaConPropietario() {
        Mascota mascota = Mascota.builder().id(1L).nombre("Firulais")
                .propietario(Usuario.builder().id(3L).build()).build();

        EntityModel<Mascota> model = assembler.toModel(mascota);

        assertThat(model.getLink("self").get().getHref()).endsWith("/api/mascotas/1");
        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("propietario").get().getHref()).endsWith("/api/usuarios/3");
        assertThat(model.getLink("por-propietario")).isPresent();
        assertThat(model.getLink("citas")).isPresent();
        assertThat(model.getLink("expedientes")).isPresent();
    }

    @Test
    void manejaRelacionesNulas() {
        EntityModel<Mascota> model = assembler.toModel(Mascota.builder().id(1L).propietario(null).build());

        assertThat(model.getLink("propietario")).isEmpty();
        assertThat(model.getLink("por-propietario")).isEmpty();
        assertThat(model.getLink("citas")).isPresent();
    }

    @Test
    void manejaPropietarioSinId() {
        Mascota mascota = Mascota.builder().id(1L).propietario(Usuario.builder().build()).build();

        EntityModel<Mascota> model = assembler.toModel(mascota);

        assertThat(model.getLink("propietario")).isEmpty();
        assertThat(model.getLink("por-propietario")).isEmpty();
    }
}
