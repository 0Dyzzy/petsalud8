package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.assertj.core.api.Assertions.assertThat;

class RecompensaModelAssemblerTest {

    private final RecompensaModelAssembler assembler = new RecompensaModelAssembler();

    @Test
    void construyeEnlacesDeRecompensa() {
        Recompensa recompensa = Recompensa.builder()
                .id(5L).puntos(10).usuario(Usuario.builder().id(3L).build()).build();

        EntityModel<Recompensa> model = assembler.toModel(recompensa);

        assertThat(model.getLink("self").get().getHref()).endsWith("/api/recompensas/5");
        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("usuario")).isPresent();
        assertThat(model.getLink("por-usuario")).isPresent();
    }

    @Test
    void manejaUsuarioNulo() {
        EntityModel<Recompensa> model = assembler.toModel(Recompensa.builder().id(5L).build());

        assertThat(model.getLink("usuario")).isEmpty();
        assertThat(model.getLink("por-usuario")).isEmpty();
    }
}
