package estoque;

// Um produto dentro do carrinho / da venda.
public class ItemVenda {
    private int idProduto;
    private String nomeProduto;
    private int quantidade;
    private double precoUnitario;

    public ItemVenda(int idProduto, String nomeProduto, int quantidade, double precoUnitario) {
        this.idProduto = idProduto;
        this.nomeProduto = nomeProduto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public int getIdProduto() { return idProduto; }
    public String getNomeProduto() { return nomeProduto; }
    public int getQuantidade() { return quantidade; }
    public double getPrecoUnitario() { return precoUnitario; }

    public void somarQuantidade(int mais) {
        quantidade += mais;
    }

    public double getSubtotal() {
        return quantidade * precoUnitario;
    }
}
