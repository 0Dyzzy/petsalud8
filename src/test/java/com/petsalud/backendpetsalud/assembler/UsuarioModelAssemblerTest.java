package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioModelAssemblerTest {

    private final UsuarioModelAssembler assembler = new UsuarioModelAssembler();

    @Test
    void construyeEnlacesDelUsuario() {
        EntityModel<Usuario> model = assembler.toModel(Usuario.builder().id(3L).email("cliente@petsalud.com").build());

        assertThat(model.getLink("self").get().getHref()).endsWith("/api/usuarios/3");
        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("mascotas").get().getHref()).contains("/api/mascotas/propietario/3");
        assertThat(model.getLink("ventas").get().getHref()).contains("/api/ventas/usuario/3");
        assertThat(model.getLink("recompensas").get().getHref()).contains("/api/recompensas/usuario/3");
        assertThat(model.getLink("notificaciones").get().getHref()).contains("/api/notificaciones/usuario/3");
    }

    @Test
    void manejaUsuarioSinId() {
        EntityModel<Usuario> model = assembler.toModel(Usuario.builder().build());

        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("mascotas")).isEmpty();
    }
}
