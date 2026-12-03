package com.cibertec.biblioteca.controllers;

import com.cibertec.biblioteca.models.LibroResponse;
import com.cibertec.biblioteca.models.ReservaRequest;
import com.cibertec.biblioteca.services.IReservaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservaController.class)
class ReservaControllerTest {

    private static final String RESERVA_VALIDA = """
            { "cantidad": 3 }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IReservaService reservaService;

    @Test
    void reservarLibro_Status200() throws Exception {
        LibroResponse actualizado = LibroResponse.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(7)
                .build();
        when(reservaService.reservarLibro(eq(1L), any(ReservaRequest.class))).thenReturn(actualizado);

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RESERVA_VALIDA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.stock").value(7));

        verify(reservaService).reservarLibro(eq(1L), any(ReservaRequest.class));
    }

    @Test
    void reservarLibro_CantidadInvalida_Status400() throws Exception {
        when(reservaService.reservarLibro(eq(1L), any(ReservaRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La cantidad a reservar debe ser mayor que cero"));

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"cantidad\": -5 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("La cantidad a reservar debe ser mayor que cero"));
    }

    @Test
    void reservarLibro_JsonIncorrecto_Status400() throws Exception {
        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ cantidad: "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(reservaService);
    }

    @Test
    void reservarLibro_LibroNoExiste_Status404() throws Exception {
        when(reservaService.reservarLibro(eq(100L), any(ReservaRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con id 100"));

        mockMvc.perform(post("/api/libros/100/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RESERVA_VALIDA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/libros/100/reservas"));
    }

    @Test
    void reservarLibro_SinStock_Status409() throws Exception {
        when(reservaService.reservarLibro(eq(1L), any(ReservaRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "El libro no tiene stock disponible"));

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RESERVA_VALIDA))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void reservarLibro_CantidadSuperaStock_Status422() throws Exception {
        when(reservaService.reservarLibro(eq(1L), any(ReservaRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                        "La cantidad solicitada (100) supera el stock disponible (10)"));

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"cantidad\": 100 }"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void reservarLibro_ErrorInesperado_Status500() throws Exception {
        when(reservaService.reservarLibro(eq(1L), any(ReservaRequest.class)))
                .thenThrow(new IllegalStateException("fallo inesperado"));

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RESERVA_VALIDA))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
