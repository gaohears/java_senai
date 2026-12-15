package estoque.desktop;

import estoque.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// ABA DE CADASTRO: CRUD de produtos + entrada de estoque + categorias.
// Tabela à esquerda; formulário à direita.
public class PainelProdutos extends JPanel implements Atualizavel {
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final DefaultTableModel modelo = Util.modeloSomenteLeitura(
            "Id", "Produto", "Categoria", "Preço", "Estoque", "Mínimo");
    private final JTable tabela = Util.criarTabela(modelo);
    private List<Produto> produtosNaTabela = new ArrayList<>();

    private final JTextField campoBusca = new JTextField(15);
    private final JCheckBox soEstoqueBaixo = new JCheckBox("Só estoque baixo");

    // Formulário
    private final JLabel rotuloTitulo = new JLabel();
    private final JTextField campoNome = new JTextField(18);
    private final JTextField campoPreco = new JTextField(8);
    private final JTextField campoQuantidade = new JTextField(8);
    private final JTextField campoMinimo = new JTextField(8);
    private final JComboBox<Categoria> campoCategoria = new JComboBox<>();
    private final JButton botaoExcluir = new JButton("Excluir");
    private final JButton botaoEntrada = new JButton("Entrada de estoque...");

    // null = cadastrando um produto novo; senão = editando este produto
    private Produto produtoEmEdicao;

    public PainelProdutos() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(criarBarraDeBusca(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(criarFormulario(), BorderLayout.EAST);

        // Pinta de vermelho as linhas com estoque abaixo do mínimo
        tabela.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionado,
                                                           boolean foco, int linha, int coluna) {
                Component c = super.getTableCellRendererComponent(t, valor, selecionado, foco, linha, coluna);
                if (!selecionado) {
                    boolean baixo = produtosNaTabela.get(linha).estaAbaixoDoMinimo();
                    c.setBackground(baixo ? new Color(255, 225, 225) : Color.WHITE);
                }
                return c;
            }
        });
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);

        // Clicou numa linha: carrega o produto no formulário
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                carregarNoFormulario(produtosNaTabela.get(tabela.getSelectedRow()));
            }
        });

        limparFormulario();
    }

    private JPanel criarBarraDeBusca() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton botaoBuscar = new JButton("Buscar");
        barra.add(new JLabel("Buscar produto:"));
        barra.add(campoBusca);
        barra.add(botaoBuscar);
        barra.add(soEstoqueBaixo);

        botaoBuscar.addActionListener(e -> atualizar());
        campoBusca.addActionListener(e -> atualizar());   // Enter no campo também busca
        soEstoqueBaixo.addActionListener(e -> atualizar());
        return barra;
    }

    private JPanel criarFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Dados do produto"),
                BorderFactory.createEmptyBorder(5, 8, 8, 8)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        rotuloTitulo.setFont(rotuloTitulo.getFont().deriveFont(Font.BOLD, 14f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        form.add(rotuloTitulo, g);
        g.gridwidth = 1;

        adicionarCampo(form, g, 1, "Nome:", campoNome);
        adicionarCampo(form, g, 2, "Preço (R$):", campoPreco);
        adicionarCampo(form, g, 3, "Qtd. inicial:", campoQuantidade);
        adicionarCampo(form, g, 4, "Estoque mínimo:", campoMinimo);

        // Categoria: combo + botão para criar uma nova
        JPanel linhaCategoria = new JPanel(new BorderLayout(4, 0));
        JButton botaoNovaCategoria = new JButton("+");
        botaoNovaCategoria.setToolTipText("Nova categoria");
        linhaCategoria.add(campoCategoria, BorderLayout.CENTER);
        linhaCategoria.add(botaoNovaCategoria, BorderLayout.EAST);
        adicionarCampo(form, g, 5, "Categoria:", linhaCategoria);
        campoCategoria.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int i,
                                                          boolean sel, boolean foco) {
                String texto = (valor instanceof Categoria c) ? c.getNome() : "";
                return super.getListCellRendererComponent(lista, texto, i, sel, foco);
            }
        });

        // Botões
        JButton botaoNovo = new JButton("Novo");
        JButton botaoSalvar = new JButton("Salvar");
        botaoSalvar.setFont(botaoSalvar.getFont().deriveFont(Font.BOLD));
        JPanel botoes = new JPanel(new GridLayout(2, 2, 6, 6));
        botoes.add(botaoNovo);
        botoes.add(botaoSalvar);
        botoes.add(botaoExcluir);
        botoes.add(botaoEntrada);
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        g.insets = new Insets(15, 4, 4, 4);
        form.add(botoes, g);

        // Empurra tudo para cima
        g.gridy = 7; g.weighty = 1;
        form.add(Box.createVerticalGlue(), g);

        botaoNovo.addActionListener(e -> limparFormulario());
        botaoSalvar.addActionListener(e -> salvar());
        botaoExcluir.addActionListener(e -> excluir());
        botaoEntrada.addActionListener(e -> darEntrada());
        botaoNovaCategoria.addActionListener(e -> novaCategoria());

        JPanel lateral = new JPanel(new BorderLayout());
        lateral.add(form, BorderLayout.NORTH);
        return lateral;
    }

    private void adicionarCampo(JPanel form, GridBagConstraints g, int linha, String rotulo, Component campo) {
        g.gridx = 0; g.gridy = linha; g.weightx = 0;
        form.add(new JLabel(rotulo), g);
        g.gridx = 1; g.weightx = 1;
        form.add(campo, g);
    }

    // ===================== AÇÕES =====================

    @Override
    public void atualizar() {
        try {
            String busca = campoBusca.getText().trim();
            List<Produto> lista;
            if (soEstoqueBaixo.isSelected()) {
                lista = produtoDAO.listarEstoqueBaixo();
            } else if (busca.isEmpty()) {
                lista = produtoDAO.listar();
            } else {
                lista = produtoDAO.buscarPorNome(busca);
            }
            preencherTabela(lista);
            carregarCategorias();
        } catch (SQLException e) {
            Util.erro(this, "Erro ao carregar produtos:\n" + e.getMessage());
        }
    }

    private void preencherTabela(List<Produto> lista) {
        produtosNaTabela = lista;
        modelo.setRowCount(0);   // apaga as linhas antigas
        for (Produto p : lista) {
            modelo.addRow(new Object[]{
                    p.getId(), p.getNome(), p.getNomeCategoria(),
                    Util.moeda(p.getPreco()), p.getQuantidade(), p.getEstoqueMinimo()});
        }
    }

    private void carregarCategorias() throws SQLException {
        Object selecionada = campoCategoria.getSelectedItem();
        campoCategoria.removeAllItems();
        campoCategoria.addItem(new Categoria(0, "(Sem categoria)"));
        for (Categoria c : categoriaDAO.listar()) {
            campoCategoria.addItem(c);
        }
        if (selecionada instanceof Categoria c) {
            selecionarCategoria(c.getId());
        }
    }

    private void selecionarCategoria(Integer id) {
        int procurado = (id == null) ? 0 : id;
        for (int i = 0; i < campoCategoria.getItemCount(); i++) {
            if (campoCategoria.getItemAt(i).getId() == procurado) {
                campoCategoria.setSelectedIndex(i);
                return;
            }
        }
        campoCategoria.setSelectedIndex(0);
    }

    private void limparFormulario() {
        produtoEmEdicao = null;
        tabela.clearSelection();
        rotuloTitulo.setText("Novo produto");
        campoNome.setText("");
        campoPreco.setText("");
        campoQuantidade.setText("0");
        campoQuantidade.setEnabled(true);
        campoMinimo.setText("0");
        if (campoCategoria.getItemCount() > 0) campoCategoria.setSelectedIndex(0);
        botaoExcluir.setEnabled(false);
        botaoEntrada.setEnabled(false);
        campoNome.requestFocusInWindow();
    }

    private void carregarNoFormulario(Produto p) {
        produtoEmEdicao = p;
        rotuloTitulo.setText("Editando produto #" + p.getId());
        campoNome.setText(p.getNome());
        campoPreco.setText(String.format("%.2f", p.getPreco()));
        campoQuantidade.setText(String.valueOf(p.getQuantidade()));
        campoQuantidade.setEnabled(false);   // quantidade só muda por entrada/venda
        campoMinimo.setText(String.valueOf(p.getEstoqueMinimo()));
        selecionarCategoria(p.getIdCategoria());
        botaoExcluir.setEnabled(true);
        botaoEntrada.setEnabled(true);
    }

    private void salvar() {
        try {
            String nome = campoNome.getText().trim();
            if (nome.isEmpty()) {
                throw new IllegalArgumentException("Preencha o nome do produto.");
            }
            double preco = Util.lerValor(campoPreco.getText(), "Preço");
            int minimo = Util.lerInteiro(campoMinimo.getText(), "Estoque mínimo");
            Categoria cat = (Categoria) campoCategoria.getSelectedItem();
            Integer idCategoria = (cat == null || cat.getId() == 0) ? null : cat.getId();

            if (produtoEmEdicao == null) {
                int quantidade = Util.lerInteiro(campoQuantidade.getText(), "Qtd. inicial");
                int id = produtoDAO.inserir(new Produto(0, nome, preco, quantidade, minimo, idCategoria, null));
                Util.info(this, "Produto cadastrado com o código " + id + ".");
            } else {
                produtoEmEdicao.setNome(nome);
                produtoEmEdicao.setPreco(preco);
                produtoEmEdicao.setEstoqueMinimo(minimo);
                produtoEmEdicao.setIdCategoria(idCategoria);
                produtoDAO.atualizar(produtoEmEdicao);
                Util.info(this, "Produto atualizado.");
            }
            atualizar();
            limparFormulario();
        } catch (IllegalArgumentException e) {
            Util.aviso(this, e.getMessage());
        } catch (SQLException e) {
            Util.erro(this, "Erro ao salvar:\n" + e.getMessage());
        }
    }

    private void excluir() {
        if (produtoEmEdicao == null) return;
        if (!Util.confirmar(this, "Excluir \"" + produtoEmEdicao.getNome() + "\"?\n"
                + "O histórico de movimentações dele também será apagado.")) {
            return;
        }
        try {
            produtoDAO.excluir(produtoEmEdicao.getId());
            atualizar();
            limparFormulario();
        } catch (SQLException e) {
            Util.erro(this, "Erro ao excluir:\n" + e.getMessage());
        }
    }

    private void darEntrada() {
        if (produtoEmEdicao == null) return;
        String texto = JOptionPane.showInputDialog(this,
                "Quantas unidades de \"" + produtoEmEdicao.getNome() + "\" chegaram?",
                "Entrada de estoque", JOptionPane.QUESTION_MESSAGE);
        if (texto == null) return;   // clicou em Cancelar
        try {
            int quantidade = Util.lerInteiro(texto, "Quantidade");
            produtoDAO.movimentar(produtoEmEdicao.getId(), "ENTRADA", quantidade);
            int id = produtoEmEdicao.getId();
            atualizar();
            Produto atualizado = produtoDAO.buscarPorId(id);
            if (atualizado != null) carregarNoFormulario(atualizado);
        } catch (IllegalArgumentException | EstoqueException e) {
            Util.aviso(this, e.getMessage());
        } catch (SQLException e) {
            Util.erro(this, "Erro na entrada de estoque:\n" + e.getMessage());
        }
    }

    private void novaCategoria() {
        String nome = JOptionPane.showInputDialog(this, "Nome da nova categoria:");
        if (nome == null || nome.isBlank()) return;
        try {
            categoriaDAO.inserir(new Categoria(nome.trim()));
            carregarCategorias();
            // seleciona a que acabou de ser criada
            for (int i = 0; i < campoCategoria.getItemCount(); i++) {
                if (campoCategoria.getItemAt(i).getNome().equalsIgnoreCase(nome.trim())) {
                    campoCategoria.setSelectedIndex(i);
                }
            }
        } catch (SQLException e) {
            Util.erro(this, "Erro ao criar categoria (já existe?):\n" + e.getMessage());
        }
    }
}
