package com.cibertec.biblioteca.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ModelosTest {

    @Test
    void libroEntity_ConstructoresGettersSettersYBuilder() {
        LibroEntity vacia = new LibroEntity();
        vacia.setId(1L);
        vacia.setTitulo("Clean Code");
        vacia.setAutor("Robert C. Martin");
        vacia.setIsbn("9780132350884");
        vacia.setStock(10);

        assertEquals(1L, vacia.getId());
        assertEquals("Clean Code", vacia.getTitulo());
        assertEquals("Robert C. Martin", vacia.getAutor());
        assertEquals("9780132350884", vacia.getIsbn());
        assertEquals(10, vacia.getStock());

        var builder = LibroEntity.builder();
        assertNotNull(builder.toString());
        LibroEntity construida = builder.id(2L).titulo("T").autor("A").isbn("I").stock(3).build();
        assertEquals(2L, construida.getId());

        LibroEntity completa = new LibroEntity(3L, "T", "A", "I", 1);
        assertEquals(3L, completa.getId());
    }

    @Test
    void libroRequest_ConstructoresGettersSettersYBuilder() {
        LibroRequest vacio = new LibroRequest();
        vacio.setTitulo("Clean Code");
        vacio.setAutor("Robert C. Martin");
        vacio.setIsbn("9780132350884");
        vacio.setStock(10);

        assertEquals("Clean Code", vacio.getTitulo());
        assertEquals("Robert C. Martin", vacio.getAutor());
        assertEquals("9780132350884", vacio.getIsbn());
        assertEquals(10, vacio.getStock());

        var builder = LibroRequest.builder();
        assertNotNull(builder.toString());
        LibroRequest construido = builder.titulo("T").autor("A").isbn("I").stock(3).build();
        assertEquals("T", construido.getTitulo());

        LibroRequest completo = new LibroRequest("T", "A", "I", 1);
        assertEquals(1, completo.getStock());
    }

    @Test
    void libroResponse_BuilderYGetters() {
        var builder = LibroResponse.builder();
        assertNotNull(builder.toString());

        LibroResponse respuesta = builder
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();

        assertEquals(1L, respuesta.getId());
        assertEquals("Clean Code", respuesta.getTitulo());
        assertEquals("Robert C. Martin", respuesta.getAutor());
        assertEquals("9780132350884", respuesta.getIsbn());
        assertEquals(10, respuesta.getStock());
    }

    @Test
    void reservaRequest_ConstructoresGettersYSetters() {
        ReservaRequest vacia = new ReservaRequest();
        vacia.setCantidad(3);
        assertEquals(3, vacia.getCantidad());

        ReservaRequest completa = new ReservaRequest(5);
        assertEquals(5, completa.getCantidad());
    }

    @Test
    void errorResponse_BuilderYGetters() {
        LocalDateTime ahora = LocalDateTime.now();

        var builder = ErrorResponse.builder();
        assertNotNull(builder.toString());

        ErrorResponse error = builder
                .timestamp(ahora)
                .status(404)
                .error("Not Found")
                .message("Libro no encontrado con id 100")
                .path("/api/libros/100")
                .build();

        assertEquals(ahora, error.getTimestamp());
        assertEquals(404, error.getStatus());
        assertEquals("Not Found", error.getError());
        assertEquals("Libro no encontrado con id 100", error.getMessage());
        assertEquals("/api/libros/100", error.getPath());
    }
}
