package controle_financeiro;

public class Parcelamento extends Gasto{
    int parcelasRestantes;

    public Parcelamento(String nome, double valor, String categoria, String tipoPagamento, boolean pago, int parcelasRestantes) {
        super(nome, valor, categoria, tipoPagamento, pago);
        this.parcelasRestantes = parcelasRestantes;
    }

    @Override
    public String getModo() {
        return "PARCELADO";
    }

    @Override
    public String getExtra() {
        return String.valueOf(parcelasRestantes);
    }

    public double getRestante() {
        return valor * parcelasRestantes;
    }
}
