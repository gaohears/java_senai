package estoque.desktop;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// Gráfico de barras horizontais desenhado "na mão" com Graphics2D.
// Sobrescrevemos paintComponent: o Swing chama esse método toda vez
// que precisa redesenhar o componente.
public class GraficoBarras extends JPanel {
    private final List<String> rotulos = new ArrayList<>();
    private final List<Double> valores = new ArrayList<>();
    private boolean valoresEmReais = true;
    private static final Color COR_BARRA = new Color(25, 118, 210);

    public GraficoBarras() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(300, 200));
    }

    public void definirDados(List<String> rotulos, List<Double> valores, boolean emReais) {
        this.rotulos.clear();
        this.valores.clear();
        // Mostra no máximo 10 barras para caber na tela
        for (int i = 0; i < Math.min(10, rotulos.size()); i++) {
            this.rotulos.add(rotulos.get(i));
            this.valores.add(valores.get(i));
        }
        this.valoresEmReais = emReais;
        repaint();   // pede para o Swing redesenhar
    }

    public void limpar() {
        rotulos.clear();
        valores.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (valores.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.drawString("Sem dados para o gráfico.", 20, 30);
            return;
        }

        double maior = 0;
        for (double v : valores) maior = Math.max(maior, v);
        if (maior == 0) maior = 1;

        int margem = 12;
        int larguraRotulo = 170;
        int larguraValor = 95;
        int alturaLinha = Math.min(28, (getHeight() - 2 * margem) / valores.size());
        int larguraMaxBarra = getWidth() - larguraRotulo - larguraValor - 2 * margem;
        FontMetrics fm = g2.getFontMetrics();

        for (int i = 0; i < valores.size(); i++) {
            int y = margem + i * alturaLinha;
            int meioTexto = y + (alturaLinha + fm.getAscent()) / 2 - 2;

            // Rótulo (corta se for muito comprido)
            String rotulo = rotulos.get(i);
            while (fm.stringWidth(rotulo) > larguraRotulo - 10 && rotulo.length() > 3) {
                rotulo = rotulo.substring(0, rotulo.length() - 2);
            }
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(rotulo, margem, meioTexto);

            // Barra proporcional ao maior valor
            int largura = (int) (valores.get(i) / maior * larguraMaxBarra);
            g2.setColor(COR_BARRA);
            g2.fillRoundRect(margem + larguraRotulo, y + 4, Math.max(largura, 2), alturaLinha - 8, 6, 6);

            // Valor
            String texto = valoresEmReais ? Util.moeda(valores.get(i))
                                          : String.valueOf(valores.get(i).intValue());
            g2.setColor(Color.BLACK);
            g2.drawString(texto, margem + larguraRotulo + largura + 6, meioTexto);
        }
    }
}
