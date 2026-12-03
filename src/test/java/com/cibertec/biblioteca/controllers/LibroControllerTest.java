package com.cibertec.biblioteca.controllers;

import com.cibertec.biblioteca.models.LibroRequest;
import com.cibertec.biblioteca.models.LibroResponse;
import com.cibertec.biblioteca.services.ILibroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LibroController.class)
class LibroControllerTest {

    private static final String LIBRO_VALIDO = """
            {
              "titulo": "Clean Code",
              "autor": "Robert C. Martin",
              "isbn": "9780132350884",
              "stock": 10
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ILibroService libroService;

    private LibroResponse libroRespuesta() {
        return LibroResponse.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    @Test
    void crearLibro_Status201() throws Exception {
        when(libroService.crearLibro(any(LibroRequest.class))).thenReturn(libroRespuesta());

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIBRO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.autor").value("Robert C. Martin"))
                .andExpect(jsonPath("$.isbn").value("9780132350884"))
                .andExpect(jsonPath("$.stock").value(10));

        verify(libroService).crearLibro(any(LibroRequest.class));
    }

    @Test
    void crearLibro_CamposObligatoriosVacios_Status400() throws Exception {
        String cuerpo = """
                { "titulo": "", "autor": "", "isbn": "", "stock": 5 }
                """;

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/libros"))
                .andExpect(jsonPath("$.message").isNotEmpty());

        verifyNoInteractions(libroService);
    }

    @Test
    void crearLibro_IsbnSinTrece_Digitos_Status400() throws Exception {
        String cuerpo = """
                { "titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "12345", "stock": 5 }
                """;

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(startsWith("isbn: El ISBN debe tener exactamente 13 d")));

        verifyNoInteractions(libroService);
    }

    @Test
    void crearLibro_StockNegativo_Status400() throws Exception {
        String cuerpo = """
                { "titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "9780132350884", "stock": -1 }
                """;

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("stock: El stock debe ser mayor o igual a cero"));

        verifyNoInteractions(libroService);
    }

    @Test
    void crearLibro_JsonIncorrecto_Status400() throws Exception {
        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ esto no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(libroService);
    }

    @Test
    void crearLibro_IsbnDuplicado_Status409() throws Exception {
        when(libroService.crearLibro(any(LibroRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN 9780132350884 ya está registrado"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIBRO_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(startsWith("El ISBN 9780132350884 ya est")));
    }

    @Test
    void crearLibro_ViolacionDeIntegridad_Status409() throws Exception {
        when(libroService.crearLibro(any(LibroRequest.class)))
                .thenThrow(new DataIntegrityViolationException("uk_libros_isbn"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIBRO_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(startsWith("El ISBN ya est")));
    }

    @Test
    void crearLibro_ErrorInesperado_Status500() throws Exception {
        when(libroService.crearLibro(any(LibroRequest.class)))
                .thenThrow(new IllegalStateException("fallo inesperado"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIBRO_VALIDO))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Error interno del servidor"));
    }

    @Test
    void listarLibros_Status200() throws Exception {
        when(libroService.listarLibros()).thenReturn(List.of(libroRespuesta()));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Clean Code"));

        verify(libroService).listarLibros();
    }

    @Test
    void listarLibros_SinRegistros_RetornaListaVacia() throws Exception {
        when(libroService.listarLibros()).thenReturn(List.of());

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void buscarLibro_Status200() throws Exception {
        when(libroService.buscarLibro(1L)).thenReturn(libroRespuesta());

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("9780132350884"));

        verify(libroService).buscarLibro(1L);
    }

    @Test
    void buscarLibro_NoExiste_Status404() throws Exception {
        when(libroService.buscarLibro(100L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con id 100"));

        mockMvc.perform(get("/api/libros/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Libro no encontrado con id 100"))
                .andExpect(jsonPath("$.path").value("/api/libros/100"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void actualizarLibro_Status200() throws Exception {
        when(libroService.actualizarLibro(eq(1L), any(LibroRequest.class))).thenReturn(libroRespuesta());

        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIBRO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"));

        verify(libroService).actualizarLibro(eq(1L), any(LibroRequest.class));
    }

    @Test
    void actualizarLibro_DatosInvalidos_Status400() throws Exception {
        String cuerpo = """
                { "titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "9780132350884" }
                """;

        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("stock: El stock es obligatorio"));

        verifyNoInteractions(libroService);
    }

    @Test
    void actualizarLibro_NoExiste_Status404() throws Exception {
        when(libroService.actualizarLibro(eq(100L), any(LibroRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con id 100"));

        mockMvc.perform(put("/api/libros/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIBRO_VALIDO))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void actualizarLibro_IsbnDeOtroLibro_Status409() throws Exception {
        when(libroService.actualizarLibro(eq(1L), any(LibroRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN pertenece a otro libro"));

        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIBRO_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void eliminarLibro_Status204() throws Exception {
        mockMvc.perform(delete("/api/libros/1"))
                .andExpect(status().isNoContent());

        verify(libroService).eliminarLibro(1L);
    }

    @Test
    void eliminarLibro_NoExiste_Status404() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con id 100"))
                .when(libroService).eliminarLibro(100L);

        mockMvc.perform(delete("/api/libros/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void metodoNoSoportado_Status405() throws Exception {
        mockMvc.perform(patch("/api/libros/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.path").value("/api/libros/1"));

        verifyNoInteractions(libroService);
    }
}
