package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.mappers.ILibroMapper;
import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.LibroRequest;
import com.cibertec.biblioteca.models.LibroResponse;
import com.cibertec.biblioteca.repositories.ILibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private ILibroRepository libroRepository;

    @Mock
    private ILibroMapper libroMapper;

    @InjectMocks
    private LibroService libroService;

    private LibroRequest request;
    private LibroEntity entidad;
    private LibroResponse respuesta;

    @BeforeEach
    void setUp() {
        request = LibroRequest.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
        entidad = LibroEntity.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
        respuesta = LibroResponse.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    @Test
    void crearLibro_Exito_RetornaLibroGuardado() {
        when(libroRepository.existsByIsbn("9780132350884")).thenReturn(false);
        when(libroMapper.toEntity(request)).thenReturn(entidad);
        when(libroRepository.save(entidad)).thenReturn(entidad);
        when(libroMapper.toResponse(entidad)).thenReturn(respuesta);

        LibroResponse resultado = libroService.crearLibro(request);

        assertSame(respuesta, resultado);
        verify(libroRepository).save(entidad);
    }

    @Test
    void crearLibro_IsbnDuplicado_Lanza409() {
        when(libroRepository.existsByIsbn("9780132350884")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.crearLibro(request));

        assertEquals(409, ex.getStatusCode().value());
        verify(libroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void listarLibros_RetornaTodosLosLibros() {
        when(libroRepository.findAll()).thenReturn(List.of(entidad, entidad));
        when(libroMapper.toResponse(entidad)).thenReturn(respuesta);

        List<LibroResponse> resultado = libroService.listarLibros();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertSame(respuesta, resultado.getFirst());
        verify(libroRepository, times(1)).findAll();
        verify(libroMapper, times(2)).toResponse(entidad);
    }

    @Test
    void listarLibros_SinRegistros_RetornaListaVacia() {
        when(libroRepository.findAll()).thenReturn(List.of());

        List<LibroResponse> resultado = libroService.listarLibros();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarLibro_Existe_RetornaLibro() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(libroMapper.toResponse(entidad)).thenReturn(respuesta);

        LibroResponse resultado = libroService.buscarLibro(1L);

        assertSame(respuesta, resultado);
    }

    @Test
    void buscarLibro_NoExiste_Lanza404() {
        when(libroRepository.findById(100L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.buscarLibro(100L));

        assertEquals(404, ex.getStatusCode().value());
        assertEquals("Libro no encontrado con id 100", ex.getReason());
    }

    @Test
    void actualizarLibro_Exito_ActualizaYRetornaLibro() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(libroRepository.existsByIsbnAndIdNot("9780132350884", 1L)).thenReturn(false);
        when(libroRepository.save(entidad)).thenReturn(entidad);
        when(libroMapper.toResponse(entidad)).thenReturn(respuesta);

        LibroResponse resultado = libroService.actualizarLibro(1L, request);

        assertSame(respuesta, resultado);
        verify(libroMapper).actualizarEntidad(entidad, request);
        verify(libroRepository).save(entidad);
    }

    @Test
    void actualizarLibro_NoExiste_Lanza404() {
        when(libroRepository.findById(100L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.actualizarLibro(100L, request));

        assertEquals(404, ex.getStatusCode().value());
        verify(libroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void actualizarLibro_IsbnDeOtroLibro_Lanza409() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(libroRepository.existsByIsbnAndIdNot("9780132350884", 1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.actualizarLibro(1L, request));

        assertEquals(409, ex.getStatusCode().value());
        verify(libroMapper, never()).actualizarEntidad(any(LibroEntity.class), any(LibroRequest.class));
        verify(libroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void eliminarLibro_Existe_EliminaPorId() {
        when(libroRepository.existsById(1L)).thenReturn(true);

        libroService.eliminarLibro(1L);

        verify(libroRepository).deleteById(1L);
    }

    @Test
    void eliminarLibro_NoExiste_Lanza404() {
        when(libroRepository.existsById(100L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.eliminarLibro(100L));

        assertEquals(404, ex.getStatusCode().value());
        verify(libroRepository, never()).deleteById(any(Long.class));
    }
}
