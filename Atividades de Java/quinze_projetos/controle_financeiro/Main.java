package controle_financeiro;

import java.io.IOException;
import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        Financas financas = new Financas();

        // Carrega o que foi salvo da última vez (na primeira vez, começa vazio)
        try {
            ArquivoFinancas.carregar(financas);
        } catch (IOException erro) {
            JOptionPane.showMessageDialog(null, "Não foi possível ler o arquivo: " + erro.getMessage());
        }

        TelaPrincipal tela = new TelaPrincipal(financas);
        tela.setVisible(true);
    }
}
