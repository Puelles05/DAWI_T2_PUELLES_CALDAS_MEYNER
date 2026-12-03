package com.cibertec.biblioteca.mappers;

import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.LibroRequest;
import com.cibertec.biblioteca.models.LibroResponse;

public interface ILibroMapper {

    LibroEntity toEntity(LibroRequest request);

    LibroResponse toResponse(LibroEntity entity);

    void actualizarEntidad(LibroEntity entity, LibroRequest request);
}
