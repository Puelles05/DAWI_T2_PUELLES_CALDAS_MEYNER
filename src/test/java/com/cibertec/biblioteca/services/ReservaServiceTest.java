package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.mappers.ILibroMapper;
import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.LibroResponse;
import com.cibertec.biblioteca.models.ReservaRequest;
import com.cibertec.biblioteca.repositories.ILibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ILibroRepository libroRepository;

    @Mock
    private ILibroMapper libroMapper;

    @InjectMocks
    private ReservaService reservaService;

    private LibroEntity libro;
    private LibroResponse respuesta;

    @BeforeEach
    void setUp() {
        libro = LibroEntity.builder()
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
                .stock(7)
                .build();
    }

    @Test
    void reservarLibro_Exito_DescuentaStock() {
        when(libroRepository.buscarPorIdParaActualizar(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.save(libro)).thenReturn(libro);
        when(libroMapper.toResponse(libro)).thenReturn(respuesta);

        LibroResponse resultado = reservaService.reservarLibro(1L, new ReservaRequest(3));

        assertSame(respuesta, resultado);
        assertEquals(7, libro.getStock());
        verify(libroRepository).save(libro);
    }

    @Test
    void reservarLibro_CantidadIgualAlStock_DejaStockEnCero() {
        when(libroRepository.buscarPorIdParaActualizar(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.save(libro)).thenReturn(libro);
        when(libroMapper.toResponse(libro)).thenReturn(respuesta);

        reservaService.reservarLibro(1L, new ReservaRequest(10));

        assertEquals(0, libro.getStock());
    }

    @Test
    void reservarLibro_LibroNoExiste_Lanza404() {
        when(libroRepository.buscarPorIdParaActualizar(100L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reservaService.reservarLibro(100L, new ReservaRequest(3)));

        assertEquals(404, ex.getStatusCode().value());
        verify(libroRepository, never()).save(any(LibroEntity.class));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -5})
    void reservarLibro_CantidadNoPositiva_Lanza400(int cantidad) {
        when(libroRepository.buscarPorIdParaActualizar(1L)).thenReturn(Optional.of(libro));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reservaService.reservarLibro(1L, new ReservaRequest(cantidad)));

        assertEquals(400, ex.getStatusCode().value());
        assertEquals(10, libro.getStock());
        verify(libroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void reservarLibro_CantidadNula_Lanza400() {
        when(libroRepository.buscarPorIdParaActualizar(1L)).thenReturn(Optional.of(libro));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reservaService.reservarLibro(1L, new ReservaRequest()));

        assertEquals(400, ex.getStatusCode().value());
        verify(libroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void reservarLibro_SinStock_Lanza409() {
        libro.setStock(0);
        when(libroRepository.buscarPorIdParaActualizar(1L)).thenReturn(Optional.of(libro));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reservaService.reservarLibro(1L, new ReservaRequest(1)));

        assertEquals(409, ex.getStatusCode().value());
        assertEquals("El libro no tiene stock disponible", ex.getReason());
        verify(libroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void reservarLibro_CantidadSuperaStock_Lanza422() {
        when(libroRepository.buscarPorIdParaActualizar(1L)).thenReturn(Optional.of(libro));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reservaService.reservarLibro(1L, new ReservaRequest(100)));

        assertEquals(422, ex.getStatusCode().value());
        assertEquals(10, libro.getStock());
        verify(libroRepository, never()).save(any(LibroEntity.class));
    }
}
