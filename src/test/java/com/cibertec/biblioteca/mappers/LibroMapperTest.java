package com.cibertec.biblioteca.mappers;

import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.LibroRequest;
import com.cibertec.biblioteca.models.LibroResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LibroMapperTest {

    private final ILibroMapper libroMapper = new LibroMapper();

    @Test
    void toResponse_CopiaTodosLosCampos() {
        LibroEntity entidad = new LibroEntity(5L, "Refactoring", "Martin Fowler", "9780134757599", 4);

        LibroResponse respuesta = libroMapper.toResponse(entidad);

        assertEquals(5L, respuesta.getId());
        assertEquals("Refactoring", respuesta.getTitulo());
        assertEquals("Martin Fowler", respuesta.getAutor());
        assertEquals("9780134757599", respuesta.getIsbn());
        assertEquals(4, respuesta.getStock());
    }
}
