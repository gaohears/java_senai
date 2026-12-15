package controle_financeiro;

public class GastoDoMes extends Gasto {
    String data;

    public GastoDoMes(String nome, double valor, String categoria, String tipoPagamento, boolean pago, String data) {
        super(nome, valor, categoria, tipoPagamento, pago);
        this.data = data;
    }

    @Override
    public String getModo() {
        return "NO MÊS";
    }

    @Override
    public String getExtra() {
        return data;
    }
}
