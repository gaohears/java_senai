package estoque.desktop;

import estoque.Conexao;

import javax.swing.*;
import java.sql.Connection;

// Ponto de partida da versão com interface gráfica.
public class AppDesktop {
    public static void main(String[] args) {
        // Usa a aparência do sistema (fica com cara de programa do Windows)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // se não der, fica com a aparência padrão do Java
        }

        // Toda tela Swing deve ser criada na "thread de eventos" (EDT)
        SwingUtilities.invokeLater(() -> {
            // Testa a conexão antes de abrir: se o banco estiver fora, avisa e fecha
            try (Connection teste = Conexao.conectar()) {
                new TelaPrincipal().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Não consegui conectar ao banco de dados.\n\n" + e.getMessage()
                        + "\n\nVerifique se o MySQL está ligado e se o db.properties está certo.",
                        "Erro de conexão", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
