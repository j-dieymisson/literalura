![LiterAlura Banner](src/main/resources/img/img-readme.png)

## 📚 Sobre o Projeto
O LiterAlura é um **catálogo de livros interativo** via console, construído em **Java** com o framework **Spring Boot**. Ele consome a **API Gutendex** para buscar informações e utiliza **PostgreSQL** com **Spring Data JPA** para persistir os dados, criando um acervo local de livros e autores.

---

## 🚀 Funcionalidades Principais
| Funcionalidade                | Descrição                                                              |
|-------------------------------|------------------------------------------------------------------------|
| 🔍 **Buscar Livro**           | Conecta-se à API Gutendex pelo título, adicionando ao catálogo se não existir. |
| 📖 **Listar Livros**          | Exibe todos os livros salvos no seu banco de dados local.               |
| ✍️ **Listar Autores**         | Mostra os autores com detalhes de vida e obras.                        |
| 🗣️ **Listar por Idioma**     | Filtra os livros por código de idioma (ex: PT, EN, ES, FR).                    |
| 📊 **Estatísticas de Downloads** | Calcula o total, média, maior e menor número de downloads.             |
| 🏆 **Top 10 Livros**          | Exibe os 10 títulos com mais downloads do acervo.                      |
| 🕵️ **Buscar Autor**          | Localiza um autor específico pelo nome no acervo local.                  |

---

## ⚙️ Tecnologias
Este projeto foi desenvolvido utilizando as seguintes tecnologias:

* **Java 17+**
* **Spring Boot 3.x**
* **Spring Data JPA & Hibernate**
* **PostgreSQL**
* **API Gutendex**
* **Maven**
* **Lombok**
* **Jackson**

---

_📖 Desfrute do LiterAlura e explore o universo da literatura! 🚀_