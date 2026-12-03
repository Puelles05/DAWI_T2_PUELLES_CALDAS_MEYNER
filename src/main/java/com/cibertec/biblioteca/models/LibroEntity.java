package com.cibertec.biblioteca.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "libros",
        uniqueConstraints = @UniqueConstraint(name = "uk_libros_isbn", columnNames = "isbn"))
public class LibroEntity extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String autor;

    @Column(nullable = false, length = 150)
    private String isbn;

    @Column(nullable = false)
    private Integer stock;

    @Builder
    public LibroEntity(Long id, String titulo, String autor, String isbn, Integer stock) {
        super(id);
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.stock = stock;
    }
}
