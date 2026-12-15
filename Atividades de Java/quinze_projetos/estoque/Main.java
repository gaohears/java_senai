package estoque;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    static Scanner scanner = new Scanner(System.in);
    static ProdutoDAO produtoDAO = new ProdutoDAO();
    static CategoriaDAO categoriaDAO = new CategoriaDAO();

    public static void main(String[] args) {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n========= GERENCIADOR DE ESTOQUE =========");
            System.out.println("[1] Listar produtos");
            System.out.println("[2] Buscar produto por nome");
            System.out.println("[3] Cadastrar produto");
            System.out.println("[4] Editar produto");
            System.out.println("[5] Excluir produto");
            System.out.println("[6] Entrada de estoque (compra)");
            System.out.println("[7] Saída de estoque (venda)");
            System.out.println("[8] Histórico de um produto");
            System.out.println("[9] Produtos com estoque baixo");
            System.out.println("[10] Valor total do estoque");
            System.out.println("[11] Gerenciar categorias");
            System.out.println("[0] Sair");
            opcao = lerInteiro("Escolha: ");

            try {
                switch (opcao) {
                    case 1 -> mostrar(produtoDAO.listar());
                    case 2 -> mostrar(produtoDAO.buscarPorNome(lerTexto("Nome (ou parte): ")));
                    case 3 -> cadastrarProduto();
                    case 4 -> editarProduto();
                    case 5 -> excluirProduto();
                    case 6 -> movimentar("ENTRADA");
                    case 7 -> movimentar("SAIDA");
                    case 8 -> verHistorico();
                    case 9 -> mostrar(produtoDAO.listarEstoqueBaixo());
                    case 10 -> valorTotal();
                    case 11 -> menuCategorias();
                    case 0 -> System.out.println("Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (EstoqueException e) {
                System.out.println("ATENÇÃO: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("ERRO NO BANCO DE DADOS: " + e.getMessage());
            }
        }
    }

    // ===================== PRODUTOS =====================

    static void mostrar(List<Produto> produtos) {
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
            return;
        }
        for (Produto p : produtos) {
            System.out.println(p);
        }
    }

    static void cadastrarProduto() throws SQLException {
        String nome = lerTexto("Nome: ");
        double preco = lerValor("Preço: R$ ");
        int quantidade = lerInteiro("Quantidade inicial: ");
        int minimo = lerInteiro("Estoque mínimo: ");
        Integer categoria = escolherCategoria(null);

        Produto novo = new Produto(0, nome, preco, quantidade, minimo, categoria, null);
        int id = produtoDAO.inserir(novo);
        System.out.println("Produto cadastrado com id " + id + ".");
    }

    static void editarProduto() throws SQLException {
        Produto p = pedirProduto();
        if (p == null) return;
        System.out.println("Editando: " + p);
        System.out.println("(Aperte Enter para manter o valor atual)");

        String nome = lerTextoOpcional("Nome [" + p.getNome() + "]: ");
        if (!nome.isEmpty()) p.setNome(nome);

        String preco = lerTextoOpcional("Preço [" + p.getPreco() + "]: ");
        if (!preco.isEmpty()) p.setPreco(converterValor(preco, p.getPreco()));

        String minimo = lerTextoOpcional("Estoque mínimo [" + p.getEstoqueMinimo() + "]: ");
        if (!minimo.isEmpty()) p.setEstoqueMinimo(converterInteiro(minimo, p.getEstoqueMinimo()));

        p.setIdCategoria(escolherCategoria(p.getIdCategoria()));

        if (produtoDAO.atualizar(p)) {
            System.out.println("Produto atualizado!");
        }
    }

    static void excluirProduto() throws SQLException {
        Produto p = pedirProduto();
        if (p == null) return;
        System.out.println(p);
        String resposta = lerTexto("Tem certeza que deseja excluir? (s/n): ");
        if (resposta.equalsIgnoreCase("s") && produtoDAO.excluir(p.getId())) {
            System.out.println("Produto excluído.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    static void movimentar(String tipo) throws SQLException, EstoqueException {
        Produto p = pedirProduto();
        if (p == null) return;
        System.out.println(p);
        int quantidade = lerInteiro("Quantidade de " + (tipo.equals("ENTRADA") ? "entrada" : "saída") + ": ");
        produtoDAO.movimentar(p.getId(), tipo, quantidade);
        Produto atualizado = produtoDAO.buscarPorId(p.getId());
        System.out.println("Feito! Estoque atual: " + atualizado.getQuantidade());
        if (atualizado.estaAbaixoDoMinimo()) {
            System.out.println("ATENÇÃO: este produto está abaixo do estoque mínimo!");
        }
    }

    static void verHistorico() throws SQLException {
        Produto p = pedirProduto();
        if (p == null) return;
        System.out.println("Histórico de " + p.getNome() + ":");
        List<String> linhas = produtoDAO.historico(p.getId());
        if (linhas.isEmpty()) {
            System.out.println("Nenhuma movimentação.");
        }
        for (String linha : linhas) {
            System.out.println(linha);
        }
    }

    static void valorTotal() throws SQLException {
        double total = 0;
        int itens = 0;
        for (Produto p : produtoDAO.listar()) {
            total += p.getValorEmEstoque();
            itens += p.getQuantidade();
        }
        System.out.printf("Itens em estoque: %d | Valor total: R$ %.2f%n", itens, total);
    }

    static Produto pedirProduto() throws SQLException {
        int id = lerInteiro("Id do produto: ");
        Produto p = produtoDAO.buscarPorId(id);
        if (p == null) {
            System.out.println("Produto " + id + " não encontrado.");
        }
        return p;
    }

    // ===================== CATEGORIAS =====================

    static void menuCategorias() throws SQLException {
        System.out.println("\n--- Categorias ---");
        System.out.println("[1] Listar  [2] Cadastrar  [3] Renomear  [4] Excluir  [0] Voltar");
        int opcao = lerInteiro("Escolha: ");
        switch (opcao) {
            case 1 -> listarCategorias();
            case 2 -> {
                categoriaDAO.inserir(new Categoria(lerTexto("Nome da categoria: ")));
                System.out.println("Categoria cadastrada!");
            }
            case 3 -> {
                Categoria c = categoriaDAO.buscarPorId(lerInteiro("Id da categoria: "));
                if (c == null) {
                    System.out.println("Categoria não encontrada.");
                } else {
                    c.setNome(lerTexto("Novo nome: "));
                    categoriaDAO.atualizar(c);
                    System.out.println("Categoria renomeada!");
                }
            }
            case 4 -> {
                int id = lerInteiro("Id da categoria: ");
                String resposta = lerTexto("Os produtos dela ficarão sem categoria. Confirma? (s/n): ");
                if (resposta.equalsIgnoreCase("s") && categoriaDAO.excluir(id)) {
                    System.out.println("Categoria excluída.");
                } else {
                    System.out.println("Nada foi excluído.");
                }
            }
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    static void listarCategorias() throws SQLException {
        List<Categoria> categorias = categoriaDAO.listar();
        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada.");
        }
        for (Categoria c : categorias) {
            System.out.println(c);
        }
    }

    // Retorna o id escolhido, ou null para "sem categoria"
    static Integer escolherCategoria(Integer atual) throws SQLException {
        listarCategorias();
        String texto = lerTextoOpcional("Id da categoria (0 = sem categoria"
                + (atual != null ? ", Enter = manter " + atual : "") + "): ");
        if (texto.isEmpty()) return atual;
        int id = converterInteiro(texto, 0);
        if (id == 0) return null;
        if (categoriaDAO.buscarPorId(id) == null) {
            System.out.println("Categoria não existe, produto ficará sem categoria.");
            return null;
        }
        return id;
    }

    // ===================== LEITURA DO TECLADO =====================

    static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) return texto;
            System.out.println("Não pode ficar vazio.");
        }
    }

    static String lerTextoOpcional(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                if (valor >= 0) return valor;
                System.out.println("Não pode ser negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    static double lerValor(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                double valor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                if (valor >= 0) return valor;
                System.out.println("Não pode ser negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor válido (ex.: 10,50).");
            }
        }
    }

    static int converterInteiro(String texto, int padrao) {
        try {
            int valor = Integer.parseInt(texto);
            return valor >= 0 ? valor : padrao;
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido, mantido o anterior.");
            return padrao;
        }
    }

    static double converterValor(String texto, double padrao) {
        try {
            double valor = Double.parseDouble(texto.replace(",", "."));
            return valor >= 0 ? valor : padrao;
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido, mantido o anterior.");
            return padrao;
        }
    }
}
