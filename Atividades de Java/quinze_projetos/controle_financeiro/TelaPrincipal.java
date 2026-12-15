package controle_financeiro;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Color;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class TelaPrincipal extends JFrame {
    Financas financas;

    // Aba Gastos
    DefaultTableModel modeloTabela;
    JComboBox<String> campoModo;
    JTextField campoNome;
    JTextField campoValor;
    JComboBox<String> campoCategoria;
    JComboBox<String> campoPagamento;
    JCheckBox campoPago;
    JTextField campoExtra;
    JButton botaoAdicionar;

    // Aba Entradas
    DefaultTableModel modeloEntradas;
    JTextField campoEntradaNome;
    JTextField campoEntradaData;
    JTextField campoEntradaValor;
    JButton botaoAdicionarEntrada;

    // Aba Por categoria
    DefaultTableModel modeloCategorias;
    DefaultTableModel modeloPagamentos;

    // Aba Gráficos
    GraficoPizza graficoModo;
    GraficoPizza graficoPagamento;
    GraficoPizza graficoCategoria;

    // Resumo (embaixo, aparece nas duas abas)
    JLabel rotuloEntradas;
    JLabel rotuloGastos;
    JLabel rotuloSaldo;
    JLabel rotuloFixos;
    JLabel rotuloParcelados;
    JLabel rotuloNoMes;

    public TelaPrincipal(Financas financas) {
        this.financas = financas;

        setTitle("Controle Financeiro");
        setSize(1000, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // JTabbedPane = um painel com abas. Cada addTab cria uma aba nova.
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Gastos", criarAbaGastos());
        abas.addTab("Entradas", criarAbaEntradas());
        abas.addTab("Por categoria", criarAbaCategorias());
        abas.addTab("Gráficos", criarAbaGraficos());

        add(abas, BorderLayout.CENTER);
        add(criarResumo(), BorderLayout.SOUTH);

        atualizarTabela();
    }

    // ===================== ABA GASTOS =====================

    // A aba é um painel com o formulário em cima e a tabela no meio
    // (o mesmo arranjo que antes ficava direto na janela)
    public JPanel criarAbaGastos() {
        JPanel aba = new JPanel(new BorderLayout());

        String[] colunas = {"Modo", "Nome", "Valor", "Categoria", "Pagamento", "Pago?"};
        modeloTabela = new DefaultTableModel(colunas, 0);
        JTable tabela = new JTable(modeloTabela);

        aba.add(criarFormulario(), BorderLayout.NORTH);
        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return aba;
    }

    public JPanel criarFormulario() {
        JPanel painel = new JPanel(new GridLayout(2, 8, 5, 5));

        painel.add(new JLabel("Modo"));
        painel.add(new JLabel("Nome"));
        painel.add(new JLabel("Valor"));
        painel.add(new JLabel("Categoria"));
        painel.add(new JLabel("Pagamento"));
        painel.add(new JLabel("Pago?"));
        painel.add(new JLabel("Dia / Parcelas / Data"));
        painel.add(new JLabel(""));

        campoModo = new JComboBox<>(new String [] {"FIXO", "PARCELADO", "NO MÊS"});
        painel.add(campoModo);
        campoNome = new JTextField();
        painel.add(campoNome);
        campoValor = new JTextField();
        painel.add(campoValor);
        campoCategoria = new JComboBox<>(Financas.CATEGORIAS);
        painel.add(campoCategoria);
        campoPagamento = new JComboBox<>(Financas.PAGAMENTOS);
        painel.add(campoPagamento);
        campoPago = new JCheckBox();
        painel.add(campoPago);
        campoExtra = new JTextField();
        painel.add(campoExtra);
        botaoAdicionar = new JButton("Adicionar");
        painel.add(botaoAdicionar);
        botaoAdicionar.addActionListener(e -> adicionarDoFormulario());

        return painel;
    }

    public void adicionarDoFormulario() {
        String modo = (String) campoModo.getSelectedItem();
        String nome = campoNome.getText();
        String textoValor = campoValor.getText();
        String categoria = (String) campoCategoria.getSelectedItem();
        String pagamento = (String) campoPagamento.getSelectedItem();
        boolean pago = campoPago.isSelected();
        String extra = campoExtra.getText();

        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o nome do gasto!");
            return;
        }

        if (extra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha o campo Dia / Parcelas / Data!");
            return;
        }

        try {
            double valor = Double.parseDouble(textoValor.replace(",", "."));

            Gasto gasto;
            if (modo.equals("FIXO")) {
                gasto = new GastoFixo(nome, valor, categoria, pagamento, pago, Integer.parseInt(extra));
            }
            else if (modo.equals("PARCELADO")) {
                gasto = new Parcelamento(nome, valor, categoria, pagamento, pago, Integer.parseInt(extra));
            }
            else {
                gasto = new GastoDoMes(nome, valor, categoria, pagamento, pago, extra);
            }

            financas.adicionarGasto(gasto);
            salvarArquivo();
            atualizarTabela();
            limparFormulario();
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this, "Valor ou Dia/Parcelas inválido! Digite apenas números.");
        }
    }

    public void limparFormulario() {
        campoNome.setText("");
        campoValor.setText("");
        campoPago.setSelected(false);
        campoExtra.setText("");
    }

    // ===================== ABA ENTRADAS =====================

    // Mesma ideia da aba Gastos, só que com 3 campos: nome, data e valor
    public JPanel criarAbaEntradas() {
        JPanel aba = new JPanel(new BorderLayout());

        JPanel formulario = new JPanel(new GridLayout(2, 4, 5, 5));
        formulario.add(new JLabel("Nome"));
        formulario.add(new JLabel("Data"));
        formulario.add(new JLabel("Valor"));
        formulario.add(new JLabel(""));

        campoEntradaNome = new JTextField();
        formulario.add(campoEntradaNome);
        campoEntradaData = new JTextField();
        formulario.add(campoEntradaData);
        campoEntradaValor = new JTextField();
        formulario.add(campoEntradaValor);
        botaoAdicionarEntrada = new JButton("Adicionar entrada");
        formulario.add(botaoAdicionarEntrada);
        botaoAdicionarEntrada.addActionListener(e -> adicionarEntradaDoFormulario());

        String[] colunas = {"Nome", "Data", "Valor"};
        modeloEntradas = new DefaultTableModel(colunas, 0);
        JTable tabela = new JTable(modeloEntradas);

        aba.add(formulario, BorderLayout.NORTH);
        aba.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return aba;
    }

    public void adicionarEntradaDoFormulario() {
        String nome = campoEntradaNome.getText();
        String data = campoEntradaData.getText();
        String textoValor = campoEntradaValor.getText();

        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o nome da entrada!");
            return;
        }

        try {
            double valor = Double.parseDouble(textoValor.replace(",", "."));
            financas.adicionarEntrada(new Entrada(nome, data, valor));
            salvarArquivo();
            atualizarTabela();

            campoEntradaNome.setText("");
            campoEntradaData.setText("");
            campoEntradaValor.setText("");
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(this, "Valor inválido! Digite apenas números.");
        }
    }

    // ===================== ABA POR CATEGORIA =====================

    // Duas tabelas lado a lado: categorias (com limite) no meio e tipo de pagamento à direita
    public JPanel criarAbaCategorias() {
        JPanel aba = new JPanel(new BorderLayout(10, 0));

        String[] colunasCategoria = {"Categoria", "Limite", "Gasto", "% usado", "Restante", "Situação"};
        modeloCategorias = new DefaultTableModel(colunasCategoria, 0);
        JTable tabelaCategorias = new JTable(modeloCategorias);
        tabelaCategorias.setDefaultRenderer(Object.class, new PintarEstouro());

        String[] colunasPagamento = {"Pagamento", "Total"};
        modeloPagamentos = new DefaultTableModel(colunasPagamento, 0);
        JScrollPane rolagemPagamentos = new JScrollPane(new JTable(modeloPagamentos));
        rolagemPagamentos.setPreferredSize(new Dimension(250, 0)); // 250px de largura

        aba.add(new JScrollPane(tabelaCategorias), BorderLayout.CENTER);
        aba.add(rolagemPagamentos, BorderLayout.EAST);
        return aba;
    }

    public void atualizarCategorias() {
        HashMap<String, Double> gastoPorCategoria = financas.totalPorCategoria();

        modeloCategorias.setRowCount(0);
        for (String categoria : Financas.CATEGORIAS) {
            double limite = financas.limites.getOrDefault(categoria, 0.0);
            double gasto = gastoPorCategoria.getOrDefault(categoria, 0.0);
            double porcentagem = limite > 0 ? gasto / limite * 100 : 0;
            double restante = limite - gasto;
            String situacao = gasto > limite ? "ESTOUROU!" : "OK";

            modeloCategorias.addRow(new Object[] {
                categoria,
                dinheiro(limite),
                dinheiro(gasto),
                String.format("%.1f%%", porcentagem),   // %% mostra o símbolo % na tela
                dinheiro(restante),
                situacao
            });
        }

        HashMap<String, Double> gastoPorPagamento = financas.totalPorPagamento();

        modeloPagamentos.setRowCount(0);
        for (String pagamento : Financas.PAGAMENTOS) {
            modeloPagamentos.addRow(new Object[] {
                pagamento,
                dinheiro(gastoPorPagamento.getOrDefault(pagamento, 0.0))
            });
        }
    }

    // "Pintor" das células: deixa a linha vermelha quando a categoria estourou o limite.
    // Herda de DefaultTableCellRenderer (o pintor padrão) e muda só a cor.
    class PintarEstouro extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                       boolean foco, int linha, int coluna) {
            Component celula = super.getTableCellRendererComponent(tabela, valor, selecionada, foco, linha, coluna);
            boolean estourou = "ESTOUROU!".equals(tabela.getValueAt(linha, 5));
            if (!selecionada) {   // linha selecionada mantém a cor de seleção padrão
                celula.setForeground(estourou ? Color.RED : Color.BLACK);
            }
            return celula;
        }
    }

    // ===================== ABA GRÁFICOS =====================

    // Os 3 gráficos de pizza da planilha, lado a lado
    public JPanel criarAbaGraficos() {
        JPanel aba = new JPanel(new GridLayout(1, 3, 10, 0));

        graficoModo = new GraficoPizza("Por modo de compra");
        graficoPagamento = new GraficoPizza("Por tipo de pagamento");
        graficoCategoria = new GraficoPizza("Por categoria");

        aba.add(graficoModo);
        aba.add(graficoPagamento);
        aba.add(graficoCategoria);
        return aba;
    }

    public void atualizarGraficos() {
        // LinkedHashMap para as fatias aparecerem sempre na mesma ordem
        LinkedHashMap<String, Double> porModo = new LinkedHashMap<>();
        porModo.put("FIXOS", financas.totalPorModo("FIXO"));
        porModo.put("PARCELADOS", financas.totalPorModo("PARCELADO"));
        porModo.put("NO MÊS", financas.totalPorModo("NO MÊS"));
        graficoModo.setDados(porModo);

        HashMap<String, Double> totaisPagamento = financas.totalPorPagamento();
        LinkedHashMap<String, Double> porPagamento = new LinkedHashMap<>();
        for (String pagamento : Financas.PAGAMENTOS) {
            porPagamento.put(pagamento, totaisPagamento.getOrDefault(pagamento, 0.0));
        }
        graficoPagamento.setDados(porPagamento);

        HashMap<String, Double> totaisCategoria = financas.totalPorCategoria();
        LinkedHashMap<String, Double> porCategoria = new LinkedHashMap<>();
        for (String categoria : Financas.CATEGORIAS) {
            porCategoria.put(categoria, totaisCategoria.getOrDefault(categoria, 0.0));
        }
        graficoCategoria.setDados(porCategoria);
    }

    // ===================== RESUMO =====================

    public JPanel criarResumo() {
        JPanel painel = new JPanel(new GridLayout(1, 6, 10, 5));

        rotuloEntradas = new JLabel();
        painel.add(rotuloEntradas);
        rotuloGastos = new JLabel();
        painel.add(rotuloGastos);
        rotuloSaldo = new JLabel();
        painel.add(rotuloSaldo);
        rotuloFixos = new JLabel();
        painel.add(rotuloFixos);
        rotuloParcelados = new JLabel();
        painel.add(rotuloParcelados);
        rotuloNoMes = new JLabel();
        painel.add(rotuloNoMes);

        return painel;
    }

    // Atualiza todas as tabelas e o resumo
    public void atualizarTabela() {
        modeloTabela.setRowCount(0);
        for (Gasto g : financas.gastos) {
            modeloTabela.addRow(new Object[] {
                g.getModo(),
                g.nome,
                dinheiro(g.valor),
                g.categoria,
                g.tipoPagamento,
                g.pago ? "S" : "N"
            });
        }

        modeloEntradas.setRowCount(0);
        for (Entrada e : financas.entradas) {
            modeloEntradas.addRow(new Object[] {
                e.nome,
                e.data,
                dinheiro(e.valor)
            });
        }

        atualizarCategorias();
        atualizarGraficos();
        atualizarResumo();
    }

    public void atualizarResumo() {
        rotuloEntradas.setText("Entradas: " + dinheiro(financas.totalEntradas()));
        rotuloGastos.setText("Gastos: " + dinheiro(financas.totalGastos()));
        rotuloSaldo.setText("Saldo: " + dinheiro(financas.saldo()));
        rotuloFixos.setText("Fixos: " + dinheiro(financas.totalPorModo("FIXO")));
        rotuloParcelados.setText("Parcelados: " + dinheiro(financas.totalPorModo("PARCELADO")));
        rotuloNoMes.setText("No mês: " + dinheiro(financas.totalPorModo("NO MÊS")));

        if (financas.saldo() < 0) {
            rotuloSaldo.setForeground(Color.RED);
        }
        else {
            rotuloSaldo.setForeground(new Color(0, 128, 0));
        }
    }

    // Salva tudo no financas.txt. Chamado a cada gasto ou entrada adicionada,
    // assim nada se perde se o programa for fechado.
    public void salvarArquivo() {
        try {
            ArquivoFinancas.salvar(financas);
        } catch (IOException erro) {
            JOptionPane.showMessageDialog(this, "Não foi possível salvar o arquivo: " + erro.getMessage());
        }
    }

    public String dinheiro(double valor) {
        return "R$ " + String.format("%.2f", valor);
    }
}
