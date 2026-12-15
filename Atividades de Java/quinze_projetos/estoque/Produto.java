package estoque;

// MODELO: representa uma linha da tabela "produtos".
public class Produto {
    private int id;
    private String nome;
    private double preco;
    private int quantidade;
    private int estoqueMinimo;
    private Integer idCategoria;     // Integer (e não int) porque pode ser null
    private String nomeCategoria;    // vem do JOIN, só para mostrar na tela

    public Produto(int id, String nome, double preco, int quantidade,
                   int estoqueMinimo, Integer idCategoria, String nomeCategoria) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
        this.idCategoria = idCategoria;
        this.nomeCategoria = nomeCategoria;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public double getPreco() { return preco; }
    public int getQuantidade() { return quantidade; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public Integer getIdCategoria() { return idCategoria; }
    public String getNomeCategoria() { return nomeCategoria == null ? "Sem categoria" : nomeCategoria; }

    public void setNome(String nome) { this.nome = nome; }
    public void setPreco(double preco) { this.preco = preco; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
    // Sem setQuantidade: a quantidade só muda por entrada/saída de estoque.

    public boolean estaAbaixoDoMinimo() {
        return quantidade < estoqueMinimo;
    }

    public double getValorEmEstoque() {
        return preco * quantidade;
    }

    @Override
    public String toString() {
        String categoria = (nomeCategoria == null) ? "Sem categoria" : nomeCategoria;
        String alerta = estaAbaixoDoMinimo() ? "  <-- ESTOQUE BAIXO" : "";
        return String.format("[%3d] %-25s %-14s R$ %8.2f  Qtd: %4d (mín %d)%s",
                id, nome, categoria, preco, quantidade, estoqueMinimo, alerta);
    }
}
