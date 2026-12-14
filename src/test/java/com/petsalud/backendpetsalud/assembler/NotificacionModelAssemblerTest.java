package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.assertj.core.api.Assertions.assertThat;

class NotificacionModelAssemblerTest {

    private final NotificacionModelAssembler assembler = new NotificacionModelAssembler();

    @Test
    void incluyeMarcarLeidaCuandoNoEstaLeida() {
        Notificacion notificacion = Notificacion.builder()
                .id(1L).leida(false).usuario(Usuario.builder().id(3L).build()).build();

        EntityModel<Notificacion> model = assembler.toModel(notificacion);

        assertThat(model.getLink("self")).isPresent();
        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("usuario")).isPresent();
        assertThat(model.getLink("por-usuario")).isPresent();
        assertThat(model.getLink("no-leidas")).isPresent();
        assertThat(model.getLink("marcar-leida")).isPresent();
    }

    @Test
    void omiteMarcarLeidaCuandoYaEstaLeida() {
        Notificacion notificacion = Notificacion.builder()
                .id(1L).leida(true).usuario(Usuario.builder().id(3L).build()).build();

        EntityModel<Notificacion> model = assembler.toModel(notificacion);

        assertThat(model.getLink("marcar-leida")).isEmpty();
        assertThat(model.getLink("usuario")).isPresent();
    }

    @Test
    void manejaUsuarioNulo() {
        Notificacion notificacion = Notificacion.builder().id(1L).leida(false).usuario(null).build();

        EntityModel<Notificacion> model = assembler.toModel(notificacion);

        assertThat(model.getLink("usuario")).isEmpty();
        assertThat(model.getLink("por-usuario")).isEmpty();
        assertThat(model.getLink("marcar-leida")).isPresent();
    }
}
