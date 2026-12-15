package estoque;

// Erro de regra de negócio (ex.: tirar mais do que tem no estoque).
public class EstoqueException extends Exception {
    public EstoqueException(String mensagem) {
        super(mensagem);
    }
}
