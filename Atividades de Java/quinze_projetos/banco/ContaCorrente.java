package banco;

// HERANÇA: ContaCorrente É UMA Conta, e ganha tudo o que Conta tem.
public class ContaCorrente extends Conta {
    private static final double TAXA_SAQUE = 1.50;
    private double limite;   // cheque especial

    public ContaCorrente(int numero, Cliente titular, double limite) {
        super(numero, titular);   // chama o construtor da Conta
        this.limite = limite;
    }

    // SOBRESCRITA: regra própria (pode usar o limite e cobra taxa)
    @Override
    protected double debitar(double valor) throws SaldoInsuficienteException {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor de saque inválido.");
        }
        double total = valor + TAXA_SAQUE;
        if (total > saldo + limite) {
            throw new SaldoInsuficienteException(String.format(
                    "Saldo insuficiente. Disponível (com limite): R$ %.2f", saldo + limite - TAXA_SAQUE));
        }
        saldo -= total;
        return TAXA_SAQUE;
    }

    @Override
    public String getTipo() {
        return "Conta Corrente";
    }

    public double getLimite() {
        return limite;
    }
}
