package com.literalura.service;

import com.literalura.dto.DadosLivro;
import com.literalura.dto.DadosResultadosAPI;
import com.literalura.model.Autor;
import com.literalura.model.Livro;
import com.literalura.repository.AutorRepository;
import com.literalura.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.literalura.enums.Idioma;

import java.util.List;
import java.util.Optional;
import java.util.LongSummaryStatistics;
import java.util.stream.Collectors;

@Service
public class LiterAluraService {

    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;
    private final ConsumoApi consumoApi = new ConsumoApi();
    private final ConverteDados conversor = new ConverteDados();
    private final String ENDERECO_API = "https://gutendex.com/books/";

    public LiterAluraService(LivroRepository livroRepository, AutorRepository autorRepository) {
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
    }

    //1.
    @Transactional
    public void buscarESalvarLivro(String titulo) {
        String url = ENDERECO_API + "?search=" + titulo.replace(" ", "+");
        String json = consumoApi.obterDados(url);
        DadosResultadosAPI dados = conversor.obterDados(json, DadosResultadosAPI.class);

        if (dados != null && !dados.resultados().isEmpty()) {
            DadosLivro dadosLivro = dados.resultados().get(0);

            Optional<Livro> livroExistente = livroRepository.findByTituloContainsIgnoreCase(dadosLivro.titulo());
            if (livroExistente.isPresent()) {
                System.out.println("Livro '" + dadosLivro.titulo() + "' já está registrado no banco de dados.");
                return;
            }

            Autor autorDoLivro = null;
            if (dadosLivro.autores() != null && !dadosLivro.autores().isEmpty()) {
                String nomeAutor = dadosLivro.autores().get(0).nome();
                Optional<Autor> autorExistente = autorRepository.findByNomeContainsIgnoreCase(nomeAutor);

                if (autorExistente.isPresent()) {
                    autorDoLivro = autorExistente.get();
                } else {
                    Autor novoAutorTransient = new Autor(dadosLivro.autores().get(0));
                    autorDoLivro = autorRepository.save(novoAutorTransient);
                }
            }

            Livro livro = new Livro(dadosLivro);
            livro.setAutor(autorDoLivro);

            livroRepository.save(livro);
            System.out.println("Livro salvo com sucesso:\n" + livro);
        } else {
            System.out.println("Livro não encontrado na API Gutendex.");
        }
    }

    //2.
    public void listarTodosLivros() {
        List<Livro> livros = livroRepository.findAll();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro registrado no momento.");
        } else {
            livros.forEach(System.out::println);
        }
    }

    //3.
    public void listarTodosAutores() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("Nenhum autor registrado no momento.");
        } else {
            autores.forEach(System.out::println);
        }
    }

    //4.
    public void listarAutoresVivosEmAno(Integer ano) {
        List<Autor> autoresVivos = autorRepository.findByAnoNascimentoLessThanEqualAndAnoFalecimentoIsNull(ano);

        if (autoresVivos.isEmpty()) {
            System.out.println("Nenhum autor encontrado vivo no ano " + ano + ".");
        } else {
            System.out.println("--- Autores Vivos em " + ano + " ---");
            autoresVivos.forEach(System.out::println);
        }
    }

    //5.
    public void listarLivrosPorIdioma(String idiomaString) {
        Idioma idiomaEnum = Idioma.fromString(idiomaString);

        if (idiomaEnum == Idioma.OUTROS && !idiomaString.isEmpty()) {
            System.out.println("Idioma inválido ou não mapeado: " + idiomaString + ".");
            System.out.println("Idiomas suportados: PT, EN, ES, FR.");
            return;
        }

        List<Livro> livros = livroRepository.findByIdioma(idiomaEnum);
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado no idioma " + idiomaString + ".");
        } else {
            livros.forEach(System.out::println);
        }
    }

    //6.
    public void gerarEstatisticasDeDownloads() {
        List<Livro> livros = livroRepository.findAll();

        if (livros.isEmpty()) {
            System.out.println("Não há livros registrados para gerar estatísticas.");
            return;
        }

        LongSummaryStatistics stats = livros.stream()
                .filter(l -> l.getNumeroDownloads() != null)
                .mapToLong(Livro::getNumeroDownloads)
                .summaryStatistics();

        System.out.println("\n--- Estatísticas de Downloads ---");
        System.out.println("Total de Livros (com downloads): " + stats.getCount());
        System.out.println("Média de Downloads: " + String.format("%.2f", stats.getAverage()));
        System.out.println("Maior Número de Downloads: " + stats.getMax());
        System.out.println("Menor Número de Downloads: " + stats.getMin());
        System.out.println("---------------------------------");
    }

    //7.
    public void listarTop10LivrosMaisBaixados() {
        List<Livro> topLivros = livroRepository.findAll().stream()
                .filter(l -> l.getNumeroDownloads() != null)
                .sorted((l1, l2) -> l2.getNumeroDownloads().compareTo(l1.getNumeroDownloads()))
                .limit(10)
                .collect(Collectors.toList());

        if (topLivros.isEmpty()) {
            System.out.println("Nenhum livro com downloads registrados para o Top 10.");
        } else {
            System.out.println("\n--- Top 10 Livros Mais Baixados ---");
            topLivros.forEach(System.out::println);
            System.out.println("------------------------------------");
        }
    }


    //8.
    public void buscarAutorPorNome(String nome) {
        Optional<Autor> autor = autorRepository.findByNomeContainsIgnoreCase(nome);
        if (autor.isPresent()) {
            System.out.println("\n--- Autor Encontrado ---");
            System.out.println(autor.get());
            System.out.println("------------------------");
        } else {
            System.out.println("Autor '" + nome + "' não encontrado no banco de dados.");
        }
    }

    //9.
    public void listarAutoresNascidosEntre(Integer anoInicio, Integer anoFim) {
        List<Autor> autores = autorRepository.findByAnoNascimentoBetween(anoInicio, anoFim);
        if (autores.isEmpty()) {
            System.out.println("Nenhum autor encontrado que nasceu entre os anos " + anoInicio + " e " + anoFim + ".");
        } else {
            System.out.println("\n--- Autores Nascidos entre " + anoInicio + " e " + anoFim + " ---");
            autores.forEach(System.out::println);
            System.out.println("----------------------------------------");
        }
    }

    //10.
    @Transactional
    public void adicionarLivrosPorPagina(int numeroPaginas) {
        System.out.println("Iniciando a adição de livros de " + numeroPaginas + " páginas da API Gutendex...");
        int livrosAdicionadosComSucesso = 0;
        int tentativas = 0;

        for (int i = 1; i <= numeroPaginas; i++) {
            System.out.println("Buscando livros da página " + i + "...");
            String url = ENDERECO_API + "?page=" + i;
            String json = consumoApi.obterDados(url);
            DadosResultadosAPI dados = conversor.obterDados(json, DadosResultadosAPI.class);

            if (dados != null && !dados.resultados().isEmpty()) {
                for (DadosLivro dadosLivro : dados.resultados()) {
                    tentativas++;
                    try {
                        // Verifica se o livro já existe antes de tentar salvá-lo
                        Optional<Livro> livroExistente = livroRepository.findByTituloContainsIgnoreCase(dadosLivro.titulo());
                        if (livroExistente.isPresent()) {
                            // System.out.println("Livro '" + dadosLivro.titulo() + "' já registrado. Pulando.");
                            continue; // Pula para o próximo livro se já existir
                        }

                        // Lógica de gerenciamento do autor, similar a 'buscarESalvarLivro'
                        Autor autorDoLivro = null;
                        if (dadosLivro.autores() != null && !dadosLivro.autores().isEmpty()) {
                            String nomeAutor = dadosLivro.autores().get(0).nome();
                            Optional<Autor> autorExistente = autorRepository.findByNomeContainsIgnoreCase(nomeAutor);

                            if (autorExistente.isPresent()) {
                                autorDoLivro = autorExistente.get();
                            } else {
                                Autor novoAutorTransient = new Autor(dadosLivro.autores().get(0));
                                autorDoLivro = autorRepository.save(novoAutorTransient);
                            }
                        }

                        Livro livro = new Livro(dadosLivro);
                        livro.setAutor(autorDoLivro);

                        livroRepository.save(livro);
                        livrosAdicionadosComSucesso++;
                        // System.out.println("Livro '" + livro.getTitulo() + "' adicionado com sucesso.");

                    } catch (Exception e) {
                        System.err.println("Erro ao adicionar livro '" + dadosLivro.titulo() + "': " + e.getMessage());
                        // Continua para o próximo livro mesmo em caso de erro individual
                    }
                }
            } else {
                System.out.println("Nenhum livro encontrado na página " + i + " ou limite de páginas atingido.");
                break; // Sai do loop se não houver mais páginas ou resultados
            }
        }
        System.out.println("\n--- Processo de Adição em Massa Concluído ---");
        System.out.println(livrosAdicionadosComSucesso + " livros adicionados com sucesso.");
        System.out.println(tentativas + " livros processados (incluindo existentes/com erro).");
        System.out.println("----------------------------------------------");
    }
}
