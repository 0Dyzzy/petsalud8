package com.petsalud.backendpetsalud.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petsalud.backendpetsalud.assembler.*;
import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.exception.GlobalExceptionHandler;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.*;
import org.junit.jupiter.api.Test;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.configuration.SpringDocHateoasConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        UsuarioController.class,
        MascotaController.class,
        CitaController.class,
        ExpedienteMedicoController.class,
        ProductoController.class,
        VentaController.class,
        RecompensaController.class,
        NotificacionController.class
})
@Import({
        SecurityConfig.class,
        OpenApiConfig.class,
        GlobalExceptionHandler.class,
        UsuarioModelAssembler.class,
        MascotaModelAssembler.class,
        CitaModelAssembler.class,
        ExpedienteMedicoModelAssembler.class,
        ProductoModelAssembler.class,
        VentaModelAssembler.class,
        RecompensaModelAssembler.class,
        NotificacionModelAssembler.class
})
@ImportAutoConfiguration({
        SpringDocConfiguration.class,
        SpringDocConfigProperties.class,
        SpringDocWebMvcConfiguration.class,
        SpringDocHateoasConfiguration.class
})
class OpenApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean private UsuarioService usuarioService;
    @MockBean private MascotaService mascotaService;
    @MockBean private CitaService citaService;
    @MockBean private ExpedienteMedicoService expedienteMedicoService;
    @MockBean private ProductoService productoService;
    @MockBean private VentaService ventaService;
    @MockBean private RecompensaService recompensaService;
    @MockBean private NotificacionService notificacionService;
    @MockBean private UsuarioDetailsService usuarioDetailsService;

    @Test
    void apiDocsGeneraContratoValidoYCoherente() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        if (Boolean.parseBoolean(System.getProperty("export.openapi", "false"))) {
            Files.writeString(Path.of("docs/openapi.json"), json);
        }

        JsonNode root = objectMapper.readTree(json);
        assertThat(root.path("openapi").asText()).startsWith("3.");
        assertThat(root.path("info").path("title").asText()).isEqualTo("PetSalud API");
        assertThat(root.path("servers").get(0).path("url").asText()).isEqualTo("/");
        assertThat(root.path("components").path("securitySchemes").has("basicAuth")).isTrue();

        // POST /api/ventas debe declarar requestBody como array de int64
        JsonNode ventaBodySchema = root.path("paths").path("/api/ventas").path("post")
                .path("requestBody").path("content").path("application/json").path("schema");
        assertThat(ventaBodySchema.path("type").asText()).isEqualTo("array");
        assertThat(ventaBodySchema.path("items").path("type").asText()).isEqualTo("integer");
        assertThat(ventaBodySchema.path("items").path("format").asText()).isEqualTo("int64");

        // POST /api/usuarios/registro debe ser público (security: [])
        JsonNode registroSecurity = root.path("paths").path("/api/usuarios/registro").path("post").path("security");
        assertThat(registroSecurity.isArray()).isTrue();
        assertThat(registroSecurity).isEmpty();

        // Ningún 401 debe declarar content heredado y ningún GET /{id} 404 debe declarar content
        Iterator<Map.Entry<String, JsonNode>> paths = root.path("paths").fields();
        int operaciones = 0;
        while (paths.hasNext()) {
            Map.Entry<String, JsonNode> pathEntry = paths.next();
            String path = pathEntry.getKey();
            Iterator<Map.Entry<String, JsonNode>> methods = pathEntry.getValue().fields();
            while (methods.hasNext()) {
                Map.Entry<String, JsonNode> methodEntry = methods.next();
                operaciones++;
                JsonNode responses = methodEntry.getValue().path("responses");
                if (responses.has("401")) {
                    assertThat(responses.path("401").has("content"))
                            .as("401 en %s %s no debe declarar content", methodEntry.getKey(), path)
                            .isFalse();
                }
                if ("get".equals(methodEntry.getKey()) && path.endsWith("/{id}") && responses.has("404")) {
                    assertThat(responses.path("404").has("content"))
                            .as("404 en GET %s no debe declarar content", path)
                            .isFalse();
                }
            }
        }
        assertThat(operaciones).isEqualTo(47);
    }
}
