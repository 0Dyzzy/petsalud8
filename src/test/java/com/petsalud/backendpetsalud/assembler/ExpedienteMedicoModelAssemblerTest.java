package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.assertj.core.api.Assertions.assertThat;

class ExpedienteMedicoModelAssemblerTest {

    private final ExpedienteMedicoModelAssembler assembler = new ExpedienteMedicoModelAssembler();

    @Test
    void construyeEnlacesDeExpediente() {
        ExpedienteMedico expediente = ExpedienteMedico.builder()
                .id(4L)
                .mascota(Mascota.builder().id(1L).build())
                .veterinario(Usuario.builder().id(2L).build())
                .build();

        EntityModel<ExpedienteMedico> model = assembler.toModel(expediente);

        assertThat(model.getLink("self").get().getHref()).endsWith("/api/expedientes/4");
        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("mascota")).isPresent();
        assertThat(model.getLink("veterinario")).isPresent();
        assertThat(model.getLink("por-mascota")).isPresent();
        assertThat(model.getLink("citas")).isPresent();
    }

    @Test
    void manejaRelacionesNulas() {
        ExpedienteMedico expediente = ExpedienteMedico.builder().id(4L).build();

        EntityModel<ExpedienteMedico> model = assembler.toModel(expediente);

        assertThat(model.getLink("mascota")).isEmpty();
        assertThat(model.getLink("veterinario")).isEmpty();
        assertThat(model.getLink("citas")).isEmpty();
    }
}
