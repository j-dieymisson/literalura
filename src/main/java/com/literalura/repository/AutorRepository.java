package com.literalura.repository;

import com.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    Optional<Autor> findByNomeContainsIgnoreCase(String nome);
    List<Autor> findByAnoNascimentoLessThanEqualAndAnoFalecimentoGreaterThanEqual(Integer anoMinimo, Integer anoMaximo);
    List<Autor> findByAnoNascimentoLessThanEqualAndAnoFalecimentoIsNull(Integer ano);


    List<Autor> findByAnoNascimentoBetween(Integer anoInicio, Integer anoFim);
}