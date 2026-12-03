package com.cibertec.biblioteca.mappers;

import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.LibroRequest;
import com.cibertec.biblioteca.models.LibroResponse;
import org.springframework.stereotype.Component;

@Component
public class LibroMapper implements ILibroMapper {

    @Override
    public LibroEntity toEntity(LibroRequest request) {
        return LibroEntity.builder()
                .titulo(request.getTitulo())
                .autor(request.getAutor())
                .isbn(request.getIsbn())
                .stock(request.getStock())
                .build();
    }

    @Override
    public LibroResponse toResponse(LibroEntity entity) {
        return LibroResponse.builder()
                .id(entity.getId())
                .titulo(entity.getTitulo())
                .autor(entity.getAutor())
                .isbn(entity.getIsbn())
                .stock(entity.getStock())
                .build();
    }

    @Override
    public void actualizarEntidad(LibroEntity entity, LibroRequest request) {
        entity.setTitulo(request.getTitulo());
        entity.setAutor(request.getAutor());
        entity.setIsbn(request.getIsbn());
        entity.setStock(request.getStock());
    }
}
