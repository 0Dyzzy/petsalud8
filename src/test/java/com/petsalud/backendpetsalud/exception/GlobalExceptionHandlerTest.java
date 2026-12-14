package com.petsalud.backendpetsalud.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DummyController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @RestController
    static class DummyController {
        @GetMapping("/no-encontrado")
        public void noEncontrado() {
            throw new IllegalArgumentException("Mascota no encontrada");
        }

        @GetMapping("/no-fueron-encontrados")
        public void noFueronEncontrados() {
            throw new IllegalArgumentException("Algunos productos no fueron encontrados");
        }

        @PostMapping("/json")
        public void json(@RequestBody Map<String, Object> body) {
        }

        @GetMapping("/regla")
        public void regla() {
            throw new IllegalArgumentException("El producto ya existe");
        }

        @GetMapping("/fecha")
        public void fecha(@RequestParam String fecha) {
            LocalDateTime.parse(fecha);
        }

        @GetMapping("/conflicto")
        public void conflicto() {
            throw new DataIntegrityViolationException("FK constraint");
        }

        @GetMapping("/tipo/{id}")
        public void tipo(@PathVariable Long id) {
        }

        @GetMapping("/falta-param")
        public void faltaParam(@RequestParam String obligatorio) {
        }
    }

    @Test
    void illegalArgumentNoEncontradoDevuelve404() throws Exception {
        mockMvc.perform(get("/no-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Mascota no encontrada"))
                .andExpect(jsonPath("$.path").value("/no-encontrado"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void illegalArgumentDeNegocioDevuelve400() throws Exception {
        mockMvc.perform(get("/regla"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("El producto ya existe"));
    }

    @Test
    void fechaInvalidaDevuelve400() throws Exception {
        mockMvc.perform(get("/fecha").param("fecha", "2026-99-99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("ISO-8601")));
    }

    @Test
    void dataIntegrityViolationDevuelve409() throws Exception {
        mockMvc.perform(get("/conflicto"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void tipoDeParametroInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/tipo/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void parametroFaltanteDevuelve400() throws Exception {
        mockMvc.perform(get("/falta-param"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Falta el parámetro requerido: obligatorio"));
    }

    @Test
    void illegalArgumentNoFueronEncontradosDevuelve404() throws Exception {
        mockMvc.perform(get("/no-fueron-encontrados"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Algunos productos no fueron encontrados"));
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{json-invalido"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cuerpo de la solicitud inválido o mal formado"));
    }
}
