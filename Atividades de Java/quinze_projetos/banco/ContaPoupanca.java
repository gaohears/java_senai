package banco;

public class ContaPoupanca extends Conta {
    private static final double TAXA_JUROS = 0.005;   // 0,5% ao mês

    public ContaPoupanca(int numero, Cliente titular) {
        super(numero, titular);
    }

    // Na poupança não tem limite nem taxa: só saca o que tem.
    @Override
    protected double debitar(double valor) throws SaldoInsuficienteException {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor de saque inválido.");
        }
        if (valor > saldo) {
            throw new SaldoInsuficienteException(String.format(
                    "Saldo insuficiente. Disponível: R$ %.2f", saldo));
        }
        saldo -= valor;
        return 0;   // poupança não cobra taxa
    }

    // Método que SÓ a poupança tem
    public void renderJuros() {
        double juros = saldo * TAXA_JUROS;
        saldo += juros;
        registrar("Rendimento", juros);
    }

    @Override
    public String getTipo() {
        return "Poupança";
    }
}
