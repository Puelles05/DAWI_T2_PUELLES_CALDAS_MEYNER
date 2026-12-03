package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.mappers.ILibroMapper;
import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.LibroRequest;
import com.cibertec.biblioteca.models.LibroResponse;
import com.cibertec.biblioteca.repositories.ILibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService implements ILibroService {

    private final ILibroRepository libroRepository;
    private final ILibroMapper libroMapper;

    @Override
    @Transactional
    public LibroResponse crearLibro(LibroRequest request) {
        if (libroRepository.existsByIsbn(request.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El ISBN " + request.getIsbn() + " ya está registrado");
        }
        LibroEntity guardado = libroRepository.save(libroMapper.toEntity(request));
        return libroMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibroResponse> listarLibros() {
        return libroRepository.findAll()
                .stream()
                .map(libroMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroResponse buscarLibro(Long id) {
        return libroMapper.toResponse(buscarEntidad(id));
    }

    @Override
    @Transactional
    public LibroResponse actualizarLibro(Long id, LibroRequest request) {
        LibroEntity existente = buscarEntidad(id);
        if (libroRepository.existsByIsbnAndIdNot(request.getIsbn(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El ISBN " + request.getIsbn() + " pertenece a otro libro");
        }
        libroMapper.actualizarEntidad(existente, request);
        return libroMapper.toResponse(libroRepository.save(existente));
    }

    @Override
    @Transactional
    public void eliminarLibro(Long id) {
        if (!libroRepository.existsById(id)) {
            throw libroNoEncontrado(id);
        }
        libroRepository.deleteById(id);
    }

    private LibroEntity buscarEntidad(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> libroNoEncontrado(id));
    }

    private ResponseStatusException libroNoEncontrado(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con id " + id);
    }
}
