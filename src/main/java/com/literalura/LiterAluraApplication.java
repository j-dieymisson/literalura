package com.literalura;

import com.literalura.service.LiterAluraService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.literalura.enums.Idioma;
import java.util.Scanner;

@SpringBootApplication
public class LiterAluraApplication implements CommandLineRunner {

	private final LiterAluraService service;

	public LiterAluraApplication(LiterAluraService service) {
		this.service = service;
	}

	public static void main(String[] args) {
		SpringApplication.run(LiterAluraApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		Scanner scanner = new Scanner(System.in);
		int opcao = -1;

		while (opcao != 0) {
			exibirMenu();
			try {
				opcao = Integer.parseInt(scanner.nextLine());
				processarOpcao(opcao, scanner);
			} catch (NumberFormatException e) {
				System.out.println("Opção inválida! Por favor, digite um número.");
			} catch (Exception e) {
				System.out.println("Ocorreu um erro: " + e.getMessage());
			}
		}

		System.out.println("Saindo do LiterAlura. Até mais!");
		scanner.close();
	}

	private void exibirMenu() {
		System.out.println("\n--- LiterAlura - Catálogo de Livros ---");
		System.out.println("1. Buscar livro pelo título");
		System.out.println("2. Listar livros registrados");
		System.out.println("3. Listar nossos autores");
		System.out.println("4. Listar autores em determinado ano");
		System.out.println("5. Listar livros em determinado idioma");
		System.out.println("6. Gerar estatísticas de downloads");
		System.out.println("7. Listar Top 10 livros mais baixados");
		System.out.println("8. Buscar autor por nome");
		System.out.println("9. Listar autores nascidos entre anos");
		System.out.println("10. Adicionar livros de várias páginas da API");
		System.out.println("0. Sair");
		System.out.println("-------------------------------------");
		System.out.print("Digite sua opção: ");
	}

	private void processarOpcao(int opcao, Scanner scanner) {
		switch (opcao) {
			case 1:
				System.out.print("Digite o título do livro: ");
				String titulo = scanner.nextLine();
				service.buscarESalvarLivro(titulo);
				break;
			case 2:
				service.listarTodosLivros();
				break;
			case 3:
				service.listarTodosAutores();
				break;
			case 4:
				System.out.print("Digite o ano (ex: 1800): ");
				try {
					int ano = Integer.parseInt(scanner.nextLine());
					service.listarAutoresVivosEmAno(ano);
				} catch (NumberFormatException e) {
					System.out.println("Ano inválido. Por favor, digite um número válido.");
				}
				break;
			case 5:
				System.out.print("Idiomas disponíveis: ");
				for (Idioma lang : Idioma.values()) {
					if (!lang.equals(Idioma.OUTROS)) {
						System.out.print(lang.getCodigoApi().toUpperCase() + " ");
					}
				}
				System.out.println();
				System.out.print("Digite a abreviação do idioma (ex: PT): ");
				String idioma = scanner.nextLine();
				service.listarLivrosPorIdioma(idioma);
				break;
			case 6:
				service.gerarEstatisticasDeDownloads();
				break;
			case 7:
				service.listarTop10LivrosMaisBaixados();
				break;
			case 8:
				System.out.print("Digite o nome do autor: ");
				String nomeAutor = scanner.nextLine();
				service.buscarAutorPorNome(nomeAutor);
				break;
			case 9:
				System.out.print("Digite o ano inicial: ");
				try {
					int anoInicio = Integer.parseInt(scanner.nextLine());
					System.out.print("Digite o ano final: ");
					int anoFim = Integer.parseInt(scanner.nextLine());
					service.listarAutoresNascidosEntre(anoInicio, anoFim);
				} catch (NumberFormatException e) {
					System.out.println("Ano(s) inválido(s). Por favor, digite números válidos.");
				}
				break;
			case 10: 
				System.out.print("Quantas páginas da API deseja carregar (cada página tem ~32 livros)? ");
				try {
					int numPaginas = Integer.parseInt(scanner.nextLine());
					if (numPaginas > 0) {
						service.adicionarLivrosPorPagina(numPaginas);
					} else {
						System.out.println("Número de páginas deve ser maior que zero.");
					}
				} catch (NumberFormatException e) {
					System.out.println("Entrada inválida. Por favor, digite um número.");
				}
				break;
			case 0:
				break;
			default:
				System.out.println("Opção inválida. Por favor, tente novamente.");
				break;
		}
	}
}
