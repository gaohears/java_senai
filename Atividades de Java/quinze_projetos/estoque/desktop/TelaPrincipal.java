package estoque.desktop;

import javax.swing.*;
import java.awt.*;

// Janela principal: três abas (Cadastro, Vendas, Relatórios).
public class TelaPrincipal extends JFrame {
    private final JTabbedPane abas = new JTabbedPane();

    public TelaPrincipal() {
        super("Mercadinho - Gestão de Estoque e Vendas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 680);
        setMinimumSize(new Dimension(950, 560));
        setLocationRelativeTo(null);   // centraliza na tela

        abas.setFont(abas.getFont().deriveFont(Font.BOLD, 14f));
        abas.addTab("  Cadastro de produtos  ", new PainelProdutos());
        abas.addTab("  Vendas (caixa)  ", new PainelVendas());
        abas.addTab("  Relatórios  ", new PainelRelatorios());
        add(abas);

        // Toda vez que troca de aba, recarrega os dados do banco.
        // Ex.: vendeu no caixa -> o estoque já aparece atualizado no cadastro.
        abas.addChangeListener(e -> atualizarAbaAtual());
        atualizarAbaAtual();
    }

    private void atualizarAbaAtual() {
        Component aba = abas.getSelectedComponent();
        if (aba instanceof Atualizavel atualizavel) {
            atualizavel.atualizar();
        }
    }
}
