package estoque.desktop;

import estoque.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// ABA DE RELATÓRIOS: escolhe o período e o tipo, mostra tabela + resumo + gráfico.
public class PainelRelatorios extends JPanel implements Atualizavel {
    private static final String VENDAS = "Vendas no período";
    private static final String MAIS_VENDIDOS = "Produtos mais vendidos";
    private static final String POR_DIA = "Faturamento por dia";
    private static final String POR_PAGAMENTO = "Faturamento por forma de pagamento";
    private static final String ESTOQUE_BAIXO = "Produtos com estoque baixo";
    private static final String VALOR_ESTOQUE = "Valor do estoque por categoria";

    private final VendaDAO vendaDAO = new VendaDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    private final JComboBox<String> campoTipo = new JComboBox<>(new String[]{
            VENDAS, MAIS_VENDIDOS, POR_DIA, POR_PAGAMENTO, ESTOQUE_BAIXO, VALOR_ESTOQUE});
    private final JTextField campoInicio = new JTextField(9);
    private final JTextField campoFim = new JTextField(9);

    private final DefaultTableModel modelo = Util.modeloSomenteLeitura();
    private final JTable tabela = Util.criarTabela(modelo);
    private final JLabel rotuloResumo = new JLabel(" ");
    private final GraficoBarras grafico = new GraficoBarras();

    public PainelRelatorios() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Período padrão: do dia 1 do mês até hoje
        LocalDate hoje = LocalDate.now();
        campoInicio.setText(Util.data(hoje.withDayOfMonth(1)));
        campoFim.setText(Util.data(hoje));

        campoTipo.setPrototypeDisplayValue(POR_PAGAMENTO + "    ");   // largura do maior nome
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton botaoGerar = new JButton("Gerar relatório");
        botaoGerar.setFont(botaoGerar.getFont().deriveFont(Font.BOLD));
        JButton botaoExportar = new JButton("Exportar CSV...");
        filtros.add(new JLabel("Relatório:"));
        filtros.add(campoTipo);
        filtros.add(new JLabel("De:"));
        filtros.add(campoInicio);
        filtros.add(new JLabel("Até:"));
        filtros.add(campoFim);
        filtros.add(botaoGerar);
        filtros.add(botaoExportar);
        add(filtros, BorderLayout.NORTH);

        grafico.setBorder(BorderFactory.createTitledBorder("Gráfico"));
        JSplitPane divisao = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tabela), grafico);
        divisao.setResizeWeight(0.55);
        add(divisao, BorderLayout.CENTER);

        rotuloResumo.setFont(rotuloResumo.getFont().deriveFont(Font.BOLD, 14f));
        add(rotuloResumo, BorderLayout.SOUTH);

        botaoGerar.addActionListener(e -> atualizar());
        campoTipo.addActionListener(e -> atualizar());
        botaoExportar.addActionListener(e -> exportarCsv());

        // Duplo clique numa venda: mostra os itens (o "cupom")
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && VENDAS.equals(campoTipo.getSelectedItem())) {
                    mostrarCupom();
                }
            }
        });
    }

    @Override
    public void atualizar() {
        String tipo = (String) campoTipo.getSelectedItem();
        boolean usaPeriodo = !tipo.equals(ESTOQUE_BAIXO) && !tipo.equals(VALOR_ESTOQUE);
        campoInicio.setEnabled(usaPeriodo);
        campoFim.setEnabled(usaPeriodo);

        try {
            LocalDate inicio = usaPeriodo ? Util.lerData(campoInicio.getText(), "De") : null;
            LocalDate fim = usaPeriodo ? Util.lerData(campoFim.getText(), "Até") : null;
            if (usaPeriodo && fim.isBefore(inicio)) {
                Util.aviso(this, "A data final é antes da inicial.");
                return;
            }
            switch (tipo) {
                case VENDAS -> relatorioVendas(inicio, fim);
                case MAIS_VENDIDOS -> relatorioMaisVendidos(inicio, fim);
                case POR_DIA -> relatorioPorDia(inicio, fim);
                case POR_PAGAMENTO -> relatorioPorPagamento(inicio, fim);
                case ESTOQUE_BAIXO -> relatorioEstoqueBaixo();
                case VALOR_ESTOQUE -> relatorioValorEstoque();
            }
        } catch (IllegalArgumentException e) {
            Util.aviso(this, e.getMessage());
        } catch (SQLException e) {
            Util.erro(this, "Erro ao gerar relatório:\n" + e.getMessage());
        }
    }

    // ===================== CADA RELATÓRIO =====================

    private void relatorioVendas(LocalDate inicio, LocalDate fim) throws SQLException {
        List<Object[]> linhas = vendaDAO.vendasNoPeriodo(inicio, fim);
        modelo.setColumnIdentifiers(new String[]{"Nº", "Data/hora", "Pagamento", "Itens", "Total"});
        modelo.setRowCount(0);
        double total = 0;
        for (Object[] l : linhas) {
            total += (Double) l[4];
            modelo.addRow(new Object[]{l[0], Util.dataHora((LocalDateTime) l[1]), l[2], l[3], Util.moeda((Double) l[4])});
        }
        double ticketMedio = linhas.isEmpty() ? 0 : total / linhas.size();
        rotuloResumo.setText(String.format("%d venda(s)  |  Faturamento: %s  |  Ticket médio: %s   (duplo clique para ver os itens)",
                linhas.size(), Util.moeda(total), Util.moeda(ticketMedio)));
        grafico.limpar();
        // O gráfico aqui é por dia: reaproveita o relatório de faturamento por dia
        List<Object[]> dias = vendaDAO.porDia(inicio, fim);
        List<String> rotulos = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        for (Object[] d : dias) {
            rotulos.add(Util.data((LocalDate) d[0]));
            valores.add((Double) d[2]);
        }
        grafico.definirDados(rotulos, valores, true);
    }

    private void relatorioMaisVendidos(LocalDate inicio, LocalDate fim) throws SQLException {
        List<Object[]> linhas = vendaDAO.maisVendidos(inicio, fim);
        modelo.setColumnIdentifiers(new String[]{"Posição", "Produto", "Qtd. vendida", "Faturamento"});
        modelo.setRowCount(0);
        List<String> rotulos = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        int unidades = 0;
        for (int i = 0; i < linhas.size(); i++) {
            Object[] l = linhas.get(i);
            unidades += (Integer) l[1];
            modelo.addRow(new Object[]{(i + 1) + "º", l[0], l[1], Util.moeda((Double) l[2])});
            rotulos.add((String) l[0]);
            valores.add(((Integer) l[1]).doubleValue());
        }
        rotuloResumo.setText(linhas.size() + " produto(s) diferentes  |  " + unidades + " unidade(s) vendidas");
        grafico.definirDados(rotulos, valores, false);
    }

    private void relatorioPorDia(LocalDate inicio, LocalDate fim) throws SQLException {
        List<Object[]> linhas = vendaDAO.porDia(inicio, fim);
        modelo.setColumnIdentifiers(new String[]{"Dia", "Nº de vendas", "Faturamento"});
        modelo.setRowCount(0);
        List<String> rotulos = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        double total = 0;
        for (Object[] l : linhas) {
            total += (Double) l[2];
            modelo.addRow(new Object[]{Util.data((LocalDate) l[0]), l[1], Util.moeda((Double) l[2])});
            rotulos.add(Util.data((LocalDate) l[0]));
            valores.add((Double) l[2]);
        }
        double media = linhas.isEmpty() ? 0 : total / linhas.size();
        rotuloResumo.setText("Faturamento: " + Util.moeda(total) + "  |  Média por dia com venda: " + Util.moeda(media));
        grafico.definirDados(rotulos, valores, true);
    }

    private void relatorioPorPagamento(LocalDate inicio, LocalDate fim) throws SQLException {
        List<Object[]> linhas = vendaDAO.porFormaPagamento(inicio, fim);
        modelo.setColumnIdentifiers(new String[]{"Forma de pagamento", "Nº de vendas", "Total", "% do faturamento"});
        modelo.setRowCount(0);
        double total = 0;
        for (Object[] l : linhas) total += (Double) l[2];
        List<String> rotulos = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        for (Object[] l : linhas) {
            double valor = (Double) l[2];
            modelo.addRow(new Object[]{l[0], l[1], Util.moeda(valor),
                    String.format("%.1f%%", total == 0 ? 0 : valor * 100 / total)});
            rotulos.add((String) l[0]);
            valores.add(valor);
        }
        rotuloResumo.setText("Faturamento total: " + Util.moeda(total));
        grafico.definirDados(rotulos, valores, true);
    }

    private void relatorioEstoqueBaixo() throws SQLException {
        List<Produto> produtos = produtoDAO.listarEstoqueBaixo();
        modelo.setColumnIdentifiers(new String[]{"Id", "Produto", "Categoria", "Estoque", "Mínimo", "Comprar (p/ chegar ao mínimo)"});
        modelo.setRowCount(0);
        List<String> rotulos = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        for (Produto p : produtos) {
            int faltam = p.getEstoqueMinimo() - p.getQuantidade();
            modelo.addRow(new Object[]{p.getId(), p.getNome(), p.getNomeCategoria(),
                    p.getQuantidade(), p.getEstoqueMinimo(), faltam});
            rotulos.add(p.getNome());
            valores.add((double) faltam);
        }
        rotuloResumo.setText(produtos.isEmpty() ? "Nenhum produto abaixo do mínimo."
                : produtos.size() + " produto(s) precisam de reposição.");
        grafico.definirDados(rotulos, valores, false);
    }

    private void relatorioValorEstoque() throws SQLException {
        // Agrupa em Java (sem SQL novo), somando o valor de cada produto na sua categoria
        List<String> categorias = new ArrayList<>();
        List<Double> valores = new ArrayList<>();
        List<Integer> unidades = new ArrayList<>();
        for (Produto p : produtoDAO.listar()) {
            int i = categorias.indexOf(p.getNomeCategoria());
            if (i < 0) {
                categorias.add(p.getNomeCategoria());
                valores.add(0.0);
                unidades.add(0);
                i = categorias.size() - 1;
            }
            valores.set(i, valores.get(i) + p.getValorEmEstoque());
            unidades.set(i, unidades.get(i) + p.getQuantidade());
        }
        modelo.setColumnIdentifiers(new String[]{"Categoria", "Unidades", "Valor em estoque"});
        modelo.setRowCount(0);
        double total = 0;
        for (int i = 0; i < categorias.size(); i++) {
            total += valores.get(i);
            modelo.addRow(new Object[]{categorias.get(i), unidades.get(i), Util.moeda(valores.get(i))});
        }
        rotuloResumo.setText("Valor total do estoque (preço de venda): " + Util.moeda(total));
        grafico.definirDados(categorias, valores, true);
    }

    // ===================== EXTRAS =====================

    private void mostrarCupom() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) return;
        int idVenda = (Integer) modelo.getValueAt(linha, 0);
        try {
            StringBuilder cupom = new StringBuilder();
            cupom.append("VENDA Nº ").append(idVenda).append("\n");
            cupom.append(modelo.getValueAt(linha, 1)).append(" - ").append(modelo.getValueAt(linha, 2)).append("\n");
            cupom.append("----------------------------------------------\n");
            for (ItemVenda item : vendaDAO.itensDaVenda(idVenda)) {
                cupom.append(String.format("%-22s %3d x %9s = %10s%n",
                        item.getNomeProduto(), item.getQuantidade(),
                        Util.moeda(item.getPrecoUnitario()), Util.moeda(item.getSubtotal())));
            }
            cupom.append("----------------------------------------------\n");
            cupom.append("TOTAL: ").append(modelo.getValueAt(linha, 4));

            JTextArea area = new JTextArea(cupom.toString());
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Cupom da venda", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException e) {
            Util.erro(this, "Erro ao carregar itens:\n" + e.getMessage());
        }
    }

    // Salva a tabela atual num arquivo .csv (abre no Excel)
    private void exportarCsv() {
        if (modelo.getRowCount() == 0) {
            Util.aviso(this, "Gere um relatório com dados antes de exportar.");
            return;
        }
        JFileChooser escolha = new JFileChooser();
        escolha.setSelectedFile(new File("relatorio.csv"));
        if (escolha.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File arquivo = escolha.getSelectedFile();
        // Excel em português usa ";" como separador. O BOM (﻿) faz o Excel entender os acentos.
        try (PrintWriter saida = new PrintWriter(arquivo, StandardCharsets.UTF_8)) {
            saida.print('﻿');
            List<String> cabecalho = new ArrayList<>();
            for (int c = 0; c < modelo.getColumnCount(); c++) cabecalho.add(modelo.getColumnName(c));
            saida.println(String.join(";", cabecalho));
            for (int l = 0; l < modelo.getRowCount(); l++) {
                List<String> celulas = new ArrayList<>();
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    celulas.add(String.valueOf(modelo.getValueAt(l, c)).replace(";", ","));
                }
                saida.println(String.join(";", celulas));
            }
            Util.info(this, "Relatório salvo em:\n" + arquivo.getAbsolutePath());
        } catch (IOException e) {
            Util.erro(this, "Não consegui salvar o arquivo:\n" + e.getMessage());
        }
    }
}
