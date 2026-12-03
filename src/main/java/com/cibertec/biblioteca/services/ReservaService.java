package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.mappers.ILibroMapper;
import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.LibroResponse;
import com.cibertec.biblioteca.models.ReservaRequest;
import com.cibertec.biblioteca.repositories.ILibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ReservaService implements IReservaService {

    private final ILibroRepository libroRepository;
    private final ILibroMapper libroMapper;

    @Override
    @Transactional
    public LibroResponse reservarLibro(Long id, ReservaRequest request) {
        LibroEntity libro = libroRepository.buscarPorIdParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Libro no encontrado con id " + id));

        Integer cantidad = request.getCantidad();
        if (cantidad == null || cantidad <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La cantidad a reservar debe ser mayor que cero");
        }
        if (libro.getStock() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El libro no tiene stock disponible");
        }
        if (cantidad > libro.getStock()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "La cantidad solicitada (" + cantidad + ") supera el stock disponible ("
                            + libro.getStock() + ")");
        }

        libro.setStock(libro.getStock() - cantidad);
        return libroMapper.toResponse(libroRepository.save(libro));
    }
}
