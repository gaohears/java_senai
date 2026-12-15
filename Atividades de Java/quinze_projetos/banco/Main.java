package banco;

import java.util.Scanner;

public class Main {
    static Scanner scanner = new Scanner(System.in);
    static Banco banco = new Banco("Banco SENAI");

    public static void main(String[] args) {
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n===== " + banco.getNome() + " =====");
            System.out.println("[1] Abrir conta corrente");
            System.out.println("[2] Abrir conta poupança");
            System.out.println("[3] Depositar");
            System.out.println("[4] Sacar");
            System.out.println("[5] Transferir");
            System.out.println("[6] Ver extrato");
            System.out.println("[7] Listar contas");
            System.out.println("[8] Render juros das poupanças");
            System.out.println("[0] Sair");
            opcao = lerInteiro("Escolha uma opção: ");

            // try-catch: se alguma operação lançar exceção, mostramos a mensagem
            // e o programa continua rodando em vez de quebrar.
            try {
                switch (opcao) {
                    case 1 -> abrirContaCorrente();
                    case 2 -> abrirContaPoupanca();
                    case 3 -> depositar();
                    case 4 -> sacar();
                    case 5 -> transferir();
                    case 6 -> verExtrato();
                    case 7 -> banco.listarContas();
                    case 8 -> banco.renderJurosPoupancas();
                    case 0 -> System.out.println("Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (SaldoInsuficienteException e) {
                System.out.println("ERRO: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        }
        System.out.printf("Total guardado no banco: R$ %.2f%n", banco.getTotalDepositado());
    }

    static Cliente lerCliente() {
        System.out.print("Nome do cliente: ");
        String nome = scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine();
        return new Cliente(nome, cpf);
    }

    static void abrirContaCorrente() {
        Cliente cliente = lerCliente();
        double limite = lerValor("Limite do cheque especial: R$ ");
        Conta conta = banco.abrirContaCorrente(cliente, limite);
        System.out.println("Conta corrente aberta! Número: " + conta.getNumero());
    }

    static void abrirContaPoupanca() {
        Cliente cliente = lerCliente();
        Conta conta = banco.abrirContaPoupanca(cliente);
        System.out.println("Conta poupança aberta! Número: " + conta.getNumero());
    }

    static void depositar() {
        Conta conta = pedirConta("Número da conta: ");
        if (conta == null) return;
        conta.depositar(lerValor("Valor do depósito: R$ "));
        System.out.printf("Depósito feito! Novo saldo: R$ %.2f%n", conta.getSaldo());
    }

    static void sacar() throws SaldoInsuficienteException {
        Conta conta = pedirConta("Número da conta: ");
        if (conta == null) return;
        conta.sacar(lerValor("Valor do saque: R$ "));
        System.out.printf("Saque feito! Novo saldo: R$ %.2f%n", conta.getSaldo());
    }

    static void transferir() throws SaldoInsuficienteException {
        Conta origem = pedirConta("Conta de origem: ");
        if (origem == null) return;
        Conta destino = pedirConta("Conta de destino: ");
        if (destino == null) return;
        origem.transferir(destino, lerValor("Valor da transferência: R$ "));
        System.out.println("Transferência concluída!");
    }

    static void verExtrato() {
        Conta conta = pedirConta("Número da conta: ");
        if (conta != null) {
            conta.mostrarExtrato();
        }
    }

    static Conta pedirConta(String mensagem) {
        int numero = lerInteiro(mensagem);
        Conta conta = banco.buscarConta(numero);
        if (conta == null) {
            System.out.println("Conta " + numero + " não encontrada.");
        }
        return conta;
    }

    // Lê um número inteiro sem quebrar se o usuário digitar texto
    static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    // Aceita tanto 10.50 quanto 10,50
    static double lerValor(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor válido.");
            }
        }
    }
}
