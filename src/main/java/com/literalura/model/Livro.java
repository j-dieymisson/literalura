package com.literalura.model;

import com.literalura.dto.DadosLivro;
import com.literalura.enums.Idioma;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "livros")
@Getter
@Setter
@NoArgsConstructor
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String titulo;

    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Autor autor;

    @Enumerated(EnumType.STRING)
    private Idioma idioma;

    private Long numeroDownloads;

    public Livro(DadosLivro dadosLivro) {
        this.titulo = dadosLivro.titulo();
        if (dadosLivro.autores() != null && !dadosLivro.autores().isEmpty()) {
            this.autor = new Autor(dadosLivro.autores().get(0));
        }
        if (dadosLivro.idiomas() != null && !dadosLivro.idiomas().isEmpty()) {
            this.idioma = Idioma.fromString(dadosLivro.idiomas().get(0));
        }
        this.numeroDownloads = dadosLivro.numeroDownloads();
    }

    @Override
    public String toString() {
        return "---------- Livro ----------" +
                "\nTítulo: " + titulo +
                "\nAutor: " + (autor != null ? autor.getNome() : "Desconhecido") +
                "\nIdioma: " + (idioma != null ? idioma.getCodigoApi() : "N/A") +
                "\nNúmero de Downloads: " + numeroDownloads +
                "\n---------------------------";
    }
}