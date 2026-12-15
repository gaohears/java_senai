package controle_financeiro;

public class Teste {
    public static void main (String[] args) {
        GastoFixo internet = new GastoFixo("Internet", 100.0, "CASA", "PIX", true, 15);     
        Parcelamento carro = new Parcelamento("Carro", 500.0, "MOBILIDADE", "PIX", false, 18);
        GastoDoMes mercado = new GastoDoMes("Mercado", 350.0, "NECESSIDADE", "DÉBITO", true, "05/12");

        Financas financas = new Financas();
        financas.adicionarGasto(internet);
        financas.adicionarGasto(carro);
        financas.adicionarGasto(mercado);

        financas.adicionarEntrada(new Entrada("Quartel", "05/12", 5000.0));
        financas.adicionarEntrada(new Entrada("Aluguel", "10/12", 600.0));

        financas.listarGastos();
        System.out.println("Total de entradas: R$ " + String.format("%.2f", financas.totalEntradas()));
        System.out.println("Total de gastos: R$ " + String.format("%.2f", financas.totalGastos()));
        System.out.println("Saldo: R$ " + String.format("%.2f", financas.saldo()));
        System.out.println("Gastos fixos: R$ " + String.format("%.2f", financas.totalPorModo("FIXO")));
        System.out.println("Gastos parcelados: R$ " + String.format("%.2f", financas.totalPorModo("PARCELADO")));
        System.out.println("Gastos no mês: R$ " + String.format("%.2f", financas.totalPorModo("NO MÊS")));
    }
}