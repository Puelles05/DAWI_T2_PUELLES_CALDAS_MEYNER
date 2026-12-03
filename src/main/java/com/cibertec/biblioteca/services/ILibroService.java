package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.models.LibroRequest;
import com.cibertec.biblioteca.models.LibroResponse;

import java.util.List;

public interface ILibroService {

    LibroResponse crearLibro(LibroRequest request);

    List<LibroResponse> listarLibros();

    LibroResponse buscarLibro(Long id);

    LibroResponse actualizarLibro(Long id, LibroRequest request);

    void eliminarLibro(Long id);
}
