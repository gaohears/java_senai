package controle_financeiro;

public class GastoFixo extends Gasto{
    int diaVencimento;

    public GastoFixo(String nome, double valor, String categoria, String tipoPagamento, boolean pago, int diaVencimento) {
        super(nome, valor, categoria, tipoPagamento, pago);
        this.diaVencimento = diaVencimento;
    }
    
    @Override
    public String getModo() {
        return "FIXO";
    }

    @Override
    public String getExtra() {
        return String.valueOf(diaVencimento);
    }
}