package com.cibertec.biblioteca.controllers;

import com.cibertec.biblioteca.models.LibroResponse;
import com.cibertec.biblioteca.models.ReservaRequest;
import com.cibertec.biblioteca.services.IReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/libros/{id}/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final IReservaService reservaService;

    @PostMapping
    public ResponseEntity<LibroResponse> reservarLibro(@PathVariable("id") Long id,
                                                       @RequestBody ReservaRequest request) {
        return ResponseEntity.ok(reservaService.reservarLibro(id, request));
    }
}
