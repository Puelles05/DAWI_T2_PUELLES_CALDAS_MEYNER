package com.cibertec.biblioteca.models;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LibroResponse {
    private Long id;
    private String titulo;
    private String autor;
    private String isbn;
    private Integer stock;
}
