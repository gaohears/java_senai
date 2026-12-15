package controle_financeiro;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

// Um painel que desenha um gráfico de pizza com legenda.
// Herda de JPanel e reescreve paintComponent, o método que o Swing chama para desenhar o painel.
public class GraficoPizza extends JPanel {
    String titulo;
    // LinkedHashMap = HashMap que lembra a ordem em que os itens foram colocados
    LinkedHashMap<String, Double> dados = new LinkedHashMap<>();

    static final Color[] CORES = {
        new Color(192, 80, 77),   // vermelho
        new Color(155, 187, 89),  // verde
        new Color(79, 129, 189),  // azul
        new Color(247, 150, 70),  // laranja
        new Color(128, 100, 162), // roxo
        new Color(75, 172, 198),  // azul-claro
        new Color(230, 190, 50),  // amarelo
        new Color(140, 140, 140)  // cinza
    };

    public GraficoPizza(String titulo) {
        this.titulo = titulo;
        setBackground(Color.WHITE);
    }

    // Recebe os valores novos (só guarda os maiores que zero) e manda redesenhar
    public void setDados(Map<String, Double> novosDados) {
        dados = new LinkedHashMap<>();
        for (Map.Entry<String, Double> item : novosDados.entrySet()) {
            if (item.getValue() > 0) {
                dados.put(item.getKey(), item.getValue());
            }
        }
        repaint(); // pede ao Swing para chamar o paintComponent de novo
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // pinta o fundo branco
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // bordas suaves

        // Título
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString(titulo, 10, 20);

        double total = 0;
        for (double valor : dados.values()) {
            total += valor;
        }
        if (total == 0) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString("Sem dados", 10, 45);
            return;
        }

        // Tamanho da pizza: o que couber depois de reservar espaço para o título e a legenda
        int alturaLegenda = dados.size() * 18 + 10;
        int tamanho = Math.min(getWidth() - 20, getHeight() - 40 - alturaLegenda);
        tamanho = Math.max(tamanho, 40);
        int x = (getWidth() - tamanho) / 2;
        int y = 30;

        // Fatias: cada uma ocupa (valor / total) dos 360 graus
        int anguloInicial = 90;   // começa no topo (90° = meio-dia)
        int anguloUsado = 0;
        int indice = 0;
        for (double valor : dados.values()) {
            int angulo = (int) Math.round(valor / total * 360);
            if (indice == dados.size() - 1) {
                angulo = 360 - anguloUsado; // a última fatia fecha o círculo (evita sobra por arredondamento)
            }
            g2.setColor(CORES[indice % CORES.length]);
            g2.fillArc(x, y, tamanho, tamanho, anguloInicial - anguloUsado, -angulo); // negativo = sentido horário
            anguloUsado += angulo;
            indice++;
        }

        // Legenda: um quadradinho colorido + nome, valor e porcentagem
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        int yLegenda = y + tamanho + 22;
        indice = 0;
        for (Map.Entry<String, Double> item : dados.entrySet()) {
            double porcentagem = item.getValue() / total * 100;
            g2.setColor(CORES[indice % CORES.length]);
            g2.fillRect(10, yLegenda - 10, 12, 12);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(item.getKey() + "  R$ " + String.format("%.2f", item.getValue())
                    + "  (" + String.format("%.1f", porcentagem) + "%)", 28, yLegenda);
            yLegenda += 18;
            indice++;
        }
    }
}
