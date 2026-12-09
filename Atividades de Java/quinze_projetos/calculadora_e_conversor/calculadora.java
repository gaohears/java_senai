package calculadora_e_conversor;
// Calculadora e conversor de unidades: Prática lógica, entrada e saída de dados e operações básicas.

import java.util.Scanner;

public class calculadora {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean rodando = true;
        while (rodando) {
            System.out.println("\n===Menu Principal===");
            System.out.println("[1]-Calculadora\n[2]-Conversor de unidades\n[0]-Sair");
            char opcao = scanner.next().charAt(0);

            switch (opcao) {
                case '1':
                    calculadora_basica(scanner);
                    break;

                case '2':
                    conversor_de_unidades(scanner);
                    break;

                case '0':
                    System.out.println("Programa encerrado.");
                    rodando = false;
                    break;

                default:
                    System.out.println("Opção inválida, escolha 1, 2 ou 0.");
                    break;
            }
        }
        scanner.close();
    }

    // CALCULADORA
    public static void calculadora_basica(Scanner scanner) {
        boolean continuar = true;
        while (continuar) {
            System.out.println("===Calculadora Java===");

            System.out.println("Digite o primeiro número: ");
            double primeiro_numero = scanner.nextDouble();

            System.out.println("Selecione a operação matemática desejada:\n[+]\n[-]\n[*]\n[/]");
            char operacao_matematica = scanner.next().charAt(0);

            System.out.println("Digite o segundo número: ");
            double segundo_numero = scanner.nextDouble();

            switch (operacao_matematica) {
                case '+':
                    double resultado_soma = primeiro_numero + segundo_numero;
                    System.out.println("O resultado da soma é: "+ resultado_soma);
                    break;

                case '-':
                    double resultado_subtracao = primeiro_numero - segundo_numero;
                    System.out.println("O resultado da subtração é: " + resultado_subtracao);
                    break;

                case '*':
                    double resultado_multiplicacao = primeiro_numero * segundo_numero;
                    System.out.println("O resultado da multiplicação é: " + resultado_multiplicacao);
                    break;

                case '/':
                    double resultado_divisao = primeiro_numero / segundo_numero;
                    System.out.println("O resultado da divisão é: " + resultado_divisao);
                    break;

                default:
                    System.out.println("A operação selecionada não está disponível, selecione uma operação dentro das dispobilizadas (+, -, * ou /).");
                    break;
            }
            continuar = deseja_continuar(scanner, "Deseja realizar outra operação matemática: [S]-Sim | [N]-Não");
        }
    }

    // CONVERSOR DE UNIDADE
    public static void conversor_de_unidades(Scanner scanner) {
        boolean continuar = true;
        while (continuar) {
            System.out.println("===Conversor de Unidades===");
            System.out.println("Escolha o tipo de conversão:\n[1]-Comprimento\n[2]-Massa\n[3]-Temperatura\n[4]-Tempo");
            char tipo = scanner.next().charAt(0);

            switch (tipo) {
                case '1':
                    String[] unidades_comprimento = {"Quilômetro (km)", "Metro (m)", "Centímetro (cm)", "Milímetro (mm)"};
                    double[] fatores_comprimento = {1000, 1, 0.01, 0.001};
                    converter_por_fator(scanner, unidades_comprimento, fatores_comprimento);
                    break;

                case '2':
                    String[] unidades_massa = {"Tonelada (t)", "Quilograma (kg)", "Grama (g)", "Miligrama (mg)"};
                    double[] fatores_massa = {1000, 1, 0.001, 0.000001};
                    converter_por_fator(scanner, unidades_massa, fatores_massa);
                    break;

                case '3':
                    converter_temperatura(scanner);
                    break;

                case '4':
                    String[] unidades_tempo = {"Dia (d)", "Hora (h)", "Minuto (min)", "Segundo (s)"};
                    double[] fatores_tempo = {86400, 3600, 60, 1};
                    converter_por_fator(scanner, unidades_tempo, fatores_tempo);
                    break;

                default:
                    System.out.println("Tipo de conversão inválido, escolha de 1 a 4.");
                    break;
            }
            continuar = deseja_continuar(scanner, "Deseja realizar outra conversão: [S]-Sim | [N]-Não");
        }
    }

    public static void converter_por_fator(Scanner scanner, String[] unidades, double[] fatores) {
        int origem = escolher_unidade(scanner, unidades, "Converter DE qual unidade?");
        int destino = escolher_unidade(scanner, unidades, "Converter PARA qual unidade?");

        System.out.println("Digite o valor: ");
        double valor = scanner.nextDouble();

        double valor_na_base = valor * fatores[origem];
        double resultado = valor_na_base / fatores[destino];

        System.out.println(valor + " " + unidades[origem] + " = " + resultado + " " + unidades[destino]);
    }

    public static void converter_temperatura(Scanner scanner) {
        String[] unidades = {"Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)"};
        int origem = escolher_unidade(scanner, unidades, "Converter DE qual unidade?");
        int destino = escolher_unidade(scanner, unidades, "Converter PARA qual unidade?");

        System.out.println("Digite o valor: ");
        double valor = scanner.nextDouble();

        double celsius;
        switch (origem) {
            case 1:
                celsius = (valor - 32) * 5 / 9;
                break;
            case 2:
                celsius = valor - 273.15;
                break;
            default:
                celsius = valor;
                break;
        }

        double resultado;
        switch (destino) {
            case 1:
                resultado = celsius * 9 / 5 + 32;
                break;
            case 2:
                resultado = celsius + 273.15;
                break;
            default:
                resultado = celsius;
                break;
        }

        System.out.println(valor + " " + unidades[origem] + " = " + resultado + " " + unidades[destino]);
    }

    public static int escolher_unidade(Scanner scanner, String[] unidades, String pergunta) {
        while (true) {
            System.out.println(pergunta);
            for (int i = 0; i < unidades.length; i++) {
                System.out.println("[" + (i + 1) + "] " + unidades[i]);
            }
            int escolha = scanner.nextInt();
            if (escolha >= 1 && escolha <= unidades.length) {
                return escolha - 1;
            }
            System.out.println("Opção inválida, tente novamente.");
        }
    }

    public static boolean deseja_continuar(Scanner scanner, String pergunta) {
        System.out.println(pergunta);
        char decisao = scanner.next().toUpperCase().charAt(0);
        if (decisao == 'S') {
            return true;
        }
        else if (decisao == 'N') {
            return false;
        }
        else {
            System.out.println("Opção selecionada inválida, voltando ao menu principal.");
            return false;
        }
    }
}
