package com.literalura.repository;

import com.literalura.model.Livro;
import com.literalura.enums.Idioma;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {
    Optional<Livro> findByTituloContainsIgnoreCase(String titulo);


    List<Livro> findByIdioma(Idioma idioma);
}
