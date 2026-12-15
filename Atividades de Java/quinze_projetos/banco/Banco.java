package banco;

import java.util.ArrayList;

// O Banco guarda todas as contas numa lista (ArrayList).
public class Banco {
    private String nome;
    private ArrayList<Conta> contas = new ArrayList<>();
    private int proximoNumero = 1001;

    public Banco(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public ContaCorrente abrirContaCorrente(Cliente cliente, double limite) {
        ContaCorrente conta = new ContaCorrente(proximoNumero++, cliente, limite);
        contas.add(conta);
        return conta;
    }

    public ContaPoupanca abrirContaPoupanca(Cliente cliente) {
        ContaPoupanca conta = new ContaPoupanca(proximoNumero++, cliente);
        contas.add(conta);
        return conta;
    }

    // Retorna null se não encontrar
    public Conta buscarConta(int numero) {
        for (Conta conta : contas) {
            if (conta.getNumero() == numero) {
                return conta;
            }
        }
        return null;
    }

    public void listarContas() {
        if (contas.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada.");
            return;
        }
        // POLIMORFISMO: a lista é de Conta, mas cada uma se comporta
        // como ContaCorrente ou ContaPoupanca (veja o getTipo no toString).
        for (Conta conta : contas) {
            System.out.println(conta);
        }
    }

    public void renderJurosPoupancas() {
        int quantidade = 0;
        for (Conta conta : contas) {
            // instanceof: verifica se a conta é uma poupança
            if (conta instanceof ContaPoupanca poupanca) {
                poupanca.renderJuros();
                quantidade++;
            }
        }
        System.out.println("Juros aplicados em " + quantidade + " poupança(s).");
    }

    public double getTotalDepositado() {
        double total = 0;
        for (Conta conta : contas) {
            total += conta.getSaldo();
        }
        return total;
    }
}
