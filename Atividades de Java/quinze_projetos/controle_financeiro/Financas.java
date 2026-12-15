package controle_financeiro;

import java.util.ArrayList;
import java.util.HashMap;

public class Financas {
    // Listas fixas usadas no programa todo (static final = constante, igual para todos)
    static final String[] CATEGORIAS = {"CASA", "SAÚDE", "MOBILIDADE", "ESTUDO", "NECESSIDADE", "DESNEC./LAZER", "COMIDA", "INVESTIMENTO"};
    static final String[] PAGAMENTOS = {"PIX", "DÉBITO", "CRÉDITO"};

    ArrayList<Gasto> gastos = new ArrayList<>();
    ArrayList<Entrada> entradas = new ArrayList<>();

    // HashMap = "dicionário": cada CHAVE (categoria) aponta para um VALOR (limite em R$)
    HashMap<String, Double> limites = new HashMap<>();

    public Financas() {
        // Valores máximos da sua planilha (coluna "VALOR MÁXIMO")
        limites.put("CASA", 1500.0);
        limites.put("SAÚDE", 450.0);
        limites.put("MOBILIDADE", 2500.0);
        limites.put("ESTUDO", 400.0);
        limites.put("NECESSIDADE", 1500.0);
        limites.put("DESNEC./LAZER", 500.0);
        limites.put("COMIDA", 500.0);
        limites.put("INVESTIMENTO", 500.0);
    }

    public void adicionarGasto(Gasto gasto) {
        gastos.add(gasto);
    }

    public void adicionarEntrada(Entrada entrada) {
        entradas.add(entrada);
    }

    public void listarGastos() {
        for (Gasto g : gastos) {
            System.out.println(g.resumo());
        }
    }

    public double totalGastos() {
        double total = 0;
        for (Gasto g : gastos) {
            total += g.valor;
        }
        return total;
    }

    public double totalEntradas() {
        double total = 0;
        for (Entrada e : entradas) {
            total += e.valor;
        }
        return total;
    }

    public double saldo() {
        return totalEntradas() - totalGastos();
    }

    public double totalPorModo(String modo) {
        double total = 0;
        for (Gasto g : gastos) {
            if (g.getModo().equals(modo)) {
                total += g.valor;
            }
        }
        return total;
    }

    // Soma os gastos de cada categoria. Resultado: {"CASA" -> 250.0, "NECESSIDADE" -> 650.0, ...}
    public HashMap<String, Double> totalPorCategoria() {
        HashMap<String, Double> totais = new HashMap<>();
        for (Gasto g : gastos) {
            // getOrDefault: pega o total que já existe; se a categoria ainda não apareceu, usa 0
            double totalAtual = totais.getOrDefault(g.categoria, 0.0);
            totais.put(g.categoria, totalAtual + g.valor);
        }
        return totais;
    }

    // Mesma ideia, agrupando pelo tipo de pagamento (PIX, DÉBITO, CRÉDITO)
    public HashMap<String, Double> totalPorPagamento() {
        HashMap<String, Double> totais = new HashMap<>();
        for (Gasto g : gastos) {
            double totalAtual = totais.getOrDefault(g.tipoPagamento, 0.0);
            totais.put(g.tipoPagamento, totalAtual + g.valor);
        }
        return totais;
    }
}
