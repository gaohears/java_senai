package banco;

// EXCEÇÃO PRÓPRIA: em vez de só imprimir "erro", o método "lança" (throw)
// esta exceção, e quem chamou decide o que fazer com ela (try-catch).
public class SaldoInsuficienteException extends Exception {
    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
