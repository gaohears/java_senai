package banco;

import java.util.ArrayList;

// CLASSE ABSTRATA: não dá para fazer "new Conta(...)".
// Ela só serve de modelo para ContaCorrente e ContaPoupanca.
public abstract class Conta {
    private int numero;
    private Cliente titular;          // COMPOSIÇÃO: uma Conta TEM um Cliente
    protected double saldo;           // protected: as classes filhas podem acessar
    private ArrayList<String> extrato = new ArrayList<>();

    public Conta(int numero, Cliente titular) {
        this.numero = numero;
        this.titular = titular;
        this.saldo = 0;
    }

    public int getNumero() {
        return numero;
    }

    public Cliente getTitular() {
        return titular;
    }

    public double getSaldo() {
        return saldo;
    }
    // Repare: NÃO existe setSaldo. O saldo só muda por depositar/sacar.

    public void depositar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor de depósito inválido.");
        }
        saldo += valor;
        registrar("Depósito", valor);
    }

    // Cada tipo de conta tem uma regra diferente para tirar dinheiro,
    // então o método é abstrato: as filhas são OBRIGADAS a implementar.
    // Ele valida, desconta do saldo e retorna a taxa cobrada (0 se não tiver).
    protected abstract double debitar(double valor) throws SaldoInsuficienteException;

    public abstract String getTipo();

    public void sacar(double valor) throws SaldoInsuficienteException {
        double taxa = debitar(valor);   // cada filha faz do seu jeito
        registrar("Saque", -valor);
        if (taxa > 0) {
            registrar("Taxa", -taxa);
        }
    }

    public void transferir(Conta destino, double valor) throws SaldoInsuficienteException {
        if (destino == this) {
            throw new IllegalArgumentException("Não é possível transferir para a mesma conta.");
        }
        double taxa = this.debitar(valor);   // se não tiver saldo, a exceção para tudo aqui
        registrar("Transferência enviada para conta " + destino.getNumero(), -valor);
        if (taxa > 0) {
            registrar("Taxa", -taxa);
        }
        destino.saldo += valor;
        destino.registrar("Transferência recebida da conta " + this.numero, valor);
    }

    protected void registrar(String descricao, double valor) {
        extrato.add(String.format("%-45s R$ %10.2f", descricao, valor));
    }

    public void mostrarExtrato() {
        System.out.println("===== EXTRATO - " + getTipo() + " " + numero + " =====");
        System.out.println("Titular: " + titular.getNome());
        if (extrato.isEmpty()) {
            System.out.println("Nenhuma movimentação.");
        }
        for (String linha : extrato) {
            System.out.println(linha);
        }
        System.out.printf("Saldo atual: R$ %.2f%n", saldo);
    }

    // toString é chamado automaticamente quando fazemos System.out.println(conta)
    @Override
    public String toString() {
        return String.format("[%d] %s - %s - Saldo: R$ %.2f",
                numero, getTipo(), titular.getNome(), saldo);
    }
}
