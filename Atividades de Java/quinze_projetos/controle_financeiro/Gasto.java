package controle_financeiro;

public abstract class Gasto {
    String nome;
    double valor;
    String categoria;
    String tipoPagamento;
    boolean pago;

    public Gasto(String nome, double valor, String categoria, String tipoPagamento, boolean pago) {
        this.nome = nome;
        this.valor = valor;
        this.categoria = categoria;
        this.tipoPagamento = tipoPagamento;
        this.pago = pago;
    }

    public abstract String getModo();

    // A informação que muda de filha para filha (dia, parcelas ou data), em forma de texto.
    // Usada para salvar no arquivo.
    public abstract String getExtra();

    public String resumo() {
        String situacao = pago ? "Pago" : "Pendente";
        return getModo() + " | " + nome + " | R$ " + String.format("%.2f", valor) + " | " + categoria + " | " + tipoPagamento + " | " + situacao;
    }
}