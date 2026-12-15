package estoque.desktop;

import estoque.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// ABA DE VENDAS (caixa / PDV):
// à esquerda escolhe o produto, à direita fica o carrinho e o total.
public class PainelVendas extends JPanel implements Atualizavel {
    private static final String[] FORMAS_PAGAMENTO = {"Dinheiro", "Pix", "Cartão de débito", "Cartão de crédito"};

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final VendaDAO vendaDAO = new VendaDAO();

    // Produtos disponíveis
    private final JTextField campoBusca = new JTextField(14);
    private final DefaultTableModel modeloProdutos = Util.modeloSomenteLeitura("Id", "Produto", "Preço", "Estoque");
    private final JTable tabelaProdutos = Util.criarTabela(modeloProdutos);
    private List<Produto> produtosNaTabela = new ArrayList<>();
    private final JSpinner campoQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));

    // Carrinho
    private final List<ItemVenda> carrinho = new ArrayList<>();
    private final DefaultTableModel modeloCarrinho = Util.modeloSomenteLeitura("Produto", "Qtd", "Preço unit.", "Subtotal");
    private final JTable tabelaCarrinho = Util.criarTabela(modeloCarrinho);
    private final JLabel rotuloTotal = new JLabel();
    private final JComboBox<String> campoPagamento = new JComboBox<>(FORMAS_PAGAMENTO);

    public PainelVendas() {
        setLayout(new GridLayout(1, 2, 12, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(criarLadoProdutos());
        add(criarLadoCarrinho());
        atualizarCarrinho();
    }

    private JPanel criarLadoProdutos() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createTitledBorder("1. Escolha o produto"));

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar:"));
        busca.add(campoBusca);
        painel.add(busca, BorderLayout.NORTH);

        tabelaProdutos.getColumnModel().getColumn(0).setMaxWidth(45);
        tabelaProdutos.getColumnModel().getColumn(1).setPreferredWidth(180);
        painel.add(new JScrollPane(tabelaProdutos), BorderLayout.CENTER);

        JPanel adicionar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton botaoAdicionar = new JButton("Adicionar ao carrinho  →");
        adicionar.add(new JLabel("Quantidade:"));
        adicionar.add(campoQuantidade);
        adicionar.add(botaoAdicionar);
        painel.add(adicionar, BorderLayout.SOUTH);

        // Busca enquanto digita
        campoBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { atualizar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { atualizar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { atualizar(); }
        });
        campoBusca.addActionListener(e -> adicionarAoCarrinho());
        botaoAdicionar.addActionListener(e -> adicionarAoCarrinho());
        // Duplo clique no produto também adiciona
        tabelaProdutos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) adicionarAoCarrinho();
            }
        });
        return painel;
    }

    private JPanel criarLadoCarrinho() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createTitledBorder("2. Carrinho"));

        tabelaCarrinho.getColumnModel().getColumn(0).setPreferredWidth(180);
        painel.add(new JScrollPane(tabelaCarrinho), BorderLayout.CENTER);

        JButton botaoRemover = new JButton("Remover item");
        JButton botaoCancelar = new JButton("Cancelar venda");
        JButton botaoFinalizar = new JButton("FINALIZAR VENDA");
        // A aparência do Windows ignora a cor de fundo dos botões,
        // então usamos a aparência "básica" do Swing só neste botão.
        botaoFinalizar.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        botaoFinalizar.setFont(botaoFinalizar.getFont().deriveFont(Font.BOLD, 15f));
        botaoFinalizar.setBackground(new Color(46, 125, 50));
        botaoFinalizar.setForeground(Color.WHITE);
        botaoFinalizar.setFocusPainted(false);
        botaoFinalizar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD, 26f));
        rotuloTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel rodape = new JPanel(new GridLayout(0, 1, 4, 6));
        JPanel linhaBotoes = new JPanel(new GridLayout(1, 2, 6, 0));
        linhaBotoes.add(botaoRemover);
        linhaBotoes.add(botaoCancelar);
        JPanel linhaPagamento = new JPanel(new BorderLayout(6, 0));
        linhaPagamento.add(new JLabel("Pagamento:"), BorderLayout.WEST);
        linhaPagamento.add(campoPagamento, BorderLayout.CENTER);

        rodape.add(linhaBotoes);
        rodape.add(rotuloTotal);
        rodape.add(linhaPagamento);
        rodape.add(botaoFinalizar);
        painel.add(rodape, BorderLayout.SOUTH);

        botaoRemover.addActionListener(e -> removerItem());
        botaoCancelar.addActionListener(e -> {
            if (!carrinho.isEmpty() && Util.confirmar(this, "Esvaziar o carrinho?")) {
                carrinho.clear();
                atualizarCarrinho();
            }
        });
        botaoFinalizar.addActionListener(e -> finalizarVenda());
        return painel;
    }

    // ===================== AÇÕES =====================

    @Override
    public void atualizar() {
        try {
            String busca = campoBusca.getText().trim();
            List<Produto> lista = busca.isEmpty() ? produtoDAO.listar() : produtoDAO.buscarPorNome(busca);
            produtosNaTabela = lista;
            modeloProdutos.setRowCount(0);
            for (Produto p : lista) {
                modeloProdutos.addRow(new Object[]{p.getId(), p.getNome(),
                        Util.moeda(p.getPreco()), p.getQuantidade()});
            }
            if (!lista.isEmpty()) {
                tabelaProdutos.setRowSelectionInterval(0, 0);   // já deixa o 1º selecionado
            }
        } catch (SQLException e) {
            Util.erro(this, "Erro ao carregar produtos:\n" + e.getMessage());
        }
    }

    private void adicionarAoCarrinho() {
        int linha = tabelaProdutos.getSelectedRow();
        if (linha < 0) {
            Util.aviso(this, "Selecione um produto na lista.");
            return;
        }
        Produto p = produtosNaTabela.get(linha);
        int quantidade = (Integer) campoQuantidade.getValue();

        // Se o produto já está no carrinho, só soma a quantidade
        ItemVenda existente = null;
        for (ItemVenda item : carrinho) {
            if (item.getIdProduto() == p.getId()) existente = item;
        }
        int jaNoCarrinho = (existente == null) ? 0 : existente.getQuantidade();

        if (jaNoCarrinho + quantidade > p.getQuantidade()) {
            Util.aviso(this, "Estoque insuficiente de \"" + p.getNome() + "\".\n"
                    + "Em estoque: " + p.getQuantidade() + " | Já no carrinho: " + jaNoCarrinho);
            return;
        }

        if (existente == null) {
            carrinho.add(new ItemVenda(p.getId(), p.getNome(), quantidade, p.getPreco()));
        } else {
            existente.somarQuantidade(quantidade);
        }
        campoQuantidade.setValue(1);
        atualizarCarrinho();
        campoBusca.selectAll();
        campoBusca.requestFocusInWindow();
    }

    private void removerItem() {
        int linha = tabelaCarrinho.getSelectedRow();
        if (linha < 0) {
            Util.aviso(this, "Selecione um item do carrinho.");
            return;
        }
        carrinho.remove(linha);
        atualizarCarrinho();
    }

    private double calcularTotal() {
        double total = 0;
        for (ItemVenda item : carrinho) {
            total += item.getSubtotal();
        }
        return total;
    }

    private void atualizarCarrinho() {
        modeloCarrinho.setRowCount(0);
        for (ItemVenda item : carrinho) {
            modeloCarrinho.addRow(new Object[]{item.getNomeProduto(), item.getQuantidade(),
                    Util.moeda(item.getPrecoUnitario()), Util.moeda(item.getSubtotal())});
        }
        rotuloTotal.setText("Total: " + Util.moeda(calcularTotal()));
    }

    private void finalizarVenda() {
        if (carrinho.isEmpty()) {
            Util.aviso(this, "O carrinho está vazio.");
            return;
        }
        double total = calcularTotal();
        String forma = (String) campoPagamento.getSelectedItem();
        String troco = "";

        // Pagamento em dinheiro: pergunta quanto o cliente deu e calcula o troco
        if (forma.equals("Dinheiro")) {
            String texto = JOptionPane.showInputDialog(this,
                    "Total: " + Util.moeda(total) + "\nValor recebido:", "Pagamento em dinheiro",
                    JOptionPane.QUESTION_MESSAGE);
            if (texto == null) return;
            try {
                double recebido = Util.lerValor(texto, "Valor recebido");
                if (recebido < total) {
                    Util.aviso(this, "Valor recebido é menor que o total.");
                    return;
                }
                troco = "\nTroco: " + Util.moeda(recebido - total);
            } catch (IllegalArgumentException e) {
                Util.aviso(this, e.getMessage());
                return;
            }
        } else if (!Util.confirmar(this, "Finalizar venda de " + Util.moeda(total) + " no " + forma + "?")) {
            return;
        }

        try {
            int numero = vendaDAO.registrarVenda(carrinho, forma);
            Util.info(this, "Venda nº " + numero + " registrada!\nTotal: " + Util.moeda(total) + troco);
            carrinho.clear();
            atualizarCarrinho();
            campoBusca.setText("");
            atualizar();
        } catch (EstoqueException e) {
            // Ex.: outro caixa vendeu o produto enquanto este carrinho estava aberto
            Util.aviso(this, e.getMessage() + "\nNada foi gravado. Ajuste o carrinho.");
            atualizar();
        } catch (SQLException e) {
            Util.erro(this, "Erro ao registrar a venda:\n" + e.getMessage());
        }
    }
}
