package com.literalura.model;

import com.literalura.dto.DadosAutor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "autores")
@Getter
@Setter
@NoArgsConstructor
public class Autor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nome;
    private Integer anoNascimento;
    private Integer anoFalecimento;

    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Livro> livros;

    public Autor(DadosAutor dadosAutor) {
        this.nome = dadosAutor.nome();
        this.anoNascimento = dadosAutor.anoNascimento();
        this.anoFalecimento = dadosAutor.anoFalecimento();
    }

    public void setLivros(List<Livro> livros) {
        livros.forEach(livro -> livro.setAutor(this));
        this.livros = livros;
    }

    @Override
    public String toString() {
        return "---------- Autor ----------" +
                "\nNome: " + nome +
                "\nAno de Nascimento: " + (anoNascimento != null ? anoNascimento : "N/A") +
                "\nAno de Falecimento: " + (anoFalecimento != null ? anoFalecimento : "N/A") +
                "\nLivros: " + (livros != null && !livros.isEmpty() ?
                livros.stream().map(Livro::getTitulo).collect(Collectors.joining(", ")) : "Nenhum livro registrado") +
                "\n---------------------------";
    }
}