package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.models.LibroResponse;
import com.cibertec.biblioteca.models.ReservaRequest;

public interface IReservaService {

    LibroResponse reservarLibro(Long id, ReservaRequest request);
}
