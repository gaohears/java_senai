package estoque;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO da tabela "produtos": CRUD + entrada/saída de estoque.
//
// Por que PreparedStatement com "?" e não juntar texto ("... WHERE nome = '" + nome + "'")?
// Porque se o usuário digitar algo como  ' OR '1'='1  ele poderia mexer no SQL
// (isso se chama SQL Injection). Com "?" o valor é sempre tratado como dado.
public class ProdutoDAO {

    // Parte do SELECT que se repete: o LEFT JOIN traz o nome da categoria
    private static final String SELECT_BASE =
            "SELECT p.id_produto, p.nome, p.preco, p.quantidade, p.estoque_minimo, "
          + "p.id_categoria, c.nome AS nome_categoria "
          + "FROM produtos p LEFT JOIN categorias c ON c.id_categoria = p.id_categoria ";

    // CREATE
    public int inserir(Produto p) throws SQLException {
        String sql = "INSERT INTO produtos (nome, preco, quantidade, estoque_minimo, id_categoria) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, p.getNome());
            stmt.setDouble(2, p.getPreco());
            stmt.setInt(3, p.getQuantidade());
            stmt.setInt(4, p.getEstoqueMinimo());
            definirCategoria(stmt, 5, p.getIdCategoria());
            stmt.executeUpdate();

            // Pega o id que o AUTO_INCREMENT gerou
            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                return chaves.next() ? chaves.getInt(1) : 0;
            }
        }
    }

    // READ (todos)
    public List<Produto> listar() throws SQLException {
        return consultar(SELECT_BASE + "ORDER BY p.nome");
    }

    // READ (busca por parte do nome)
    public List<Produto> buscarPorNome(String trecho) throws SQLException {
        return consultar(SELECT_BASE + "WHERE p.nome LIKE ? ORDER BY p.nome", "%" + trecho + "%");
    }

    // READ (só os que precisam repor)
    public List<Produto> listarEstoqueBaixo() throws SQLException {
        return consultar(SELECT_BASE + "WHERE p.quantidade < p.estoque_minimo ORDER BY p.quantidade");
    }

    // READ (um)
    public Produto buscarPorId(int id) throws SQLException {
        List<Produto> resultado = consultar(SELECT_BASE + "WHERE p.id_produto = ?", id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    // UPDATE (dados cadastrais; a quantidade muda só por movimentação)
    public boolean atualizar(Produto p) throws SQLException {
        String sql = "UPDATE produtos SET nome = ?, preco = ?, estoque_minimo = ?, id_categoria = ? "
                   + "WHERE id_produto = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, p.getNome());
            stmt.setDouble(2, p.getPreco());
            stmt.setInt(3, p.getEstoqueMinimo());
            definirCategoria(stmt, 4, p.getIdCategoria());
            stmt.setInt(5, p.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE (as movimentações do produto somem junto: ON DELETE CASCADE)
    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM produtos WHERE id_produto = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    // Entrada (compra do fornecedor) ou saída (venda) de estoque.
    // Usa TRANSAÇÃO: o UPDATE do produto e o INSERT da movimentação
    // acontecem os dois juntos, ou nenhum dos dois (commit / rollback).
    public void movimentar(int idProduto, String tipo, int quantidade)
            throws SQLException, EstoqueException {
        if (quantidade <= 0) {
            throw new EstoqueException("A quantidade precisa ser maior que zero.");
        }
        try (Connection con = Conexao.conectar()) {
            con.setAutoCommit(false);   // começa a transação
            try {
                String sqlUpdate;
                if (tipo.equals("ENTRADA")) {
                    sqlUpdate = "UPDATE produtos SET quantidade = quantidade + ? WHERE id_produto = ?";
                } else {
                    // A condição "quantidade >= ?" impede o estoque de ficar negativo
                    sqlUpdate = "UPDATE produtos SET quantidade = quantidade - ? "
                              + "WHERE id_produto = ? AND quantidade >= ?";
                }
                try (PreparedStatement stmt = con.prepareStatement(sqlUpdate)) {
                    stmt.setInt(1, quantidade);
                    stmt.setInt(2, idProduto);
                    if (tipo.equals("SAIDA")) {
                        stmt.setInt(3, quantidade);
                    }
                    if (stmt.executeUpdate() == 0) {
                        throw new EstoqueException(tipo.equals("SAIDA")
                                ? "Estoque insuficiente (ou produto não existe)."
                                : "Produto não encontrado.");
                    }
                }

                String sqlMov = "INSERT INTO movimentacoes (id_produto, tipo, quantidade) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = con.prepareStatement(sqlMov)) {
                    stmt.setInt(1, idProduto);
                    stmt.setString(2, tipo);
                    stmt.setInt(3, quantidade);
                    stmt.executeUpdate();
                }

                con.commit();   // deu tudo certo: grava de vez
            } catch (SQLException | EstoqueException e) {
                con.rollback(); // deu erro: desfaz tudo
                throw e;
            }
        }
    }

    // Histórico de entradas e saídas de um produto
    public List<String> historico(int idProduto) throws SQLException {
        String sql = "SELECT tipo, quantidade, data_hora FROM movimentacoes "
                   + "WHERE id_produto = ? ORDER BY data_hora DESC, id_movimentacao DESC";
        List<String> linhas = new ArrayList<>();
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idProduto);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    linhas.add(String.format("%s  %-8s %5d",
                            rs.getTimestamp("data_hora").toLocalDateTime().toString().replace("T", " "),
                            rs.getString("tipo"), rs.getInt("quantidade")));
                }
            }
        }
        return linhas;
    }

    // ---------- métodos auxiliares (private: só esta classe usa) ----------

    // Roda um SELECT com parâmetros e transforma cada linha num Produto
    private List<Produto> consultar(String sql, Object... parametros) throws SQLException {
        List<Produto> lista = new ArrayList<>();
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                stmt.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(lerProduto(rs));
                }
            }
        }
        return lista;
    }

    private Produto lerProduto(ResultSet rs) throws SQLException {
        int idCategoria = rs.getInt("id_categoria");
        Integer categoria = rs.wasNull() ? null : idCategoria;   // coluna era NULL?
        return new Produto(
                rs.getInt("id_produto"),
                rs.getString("nome"),
                rs.getDouble("preco"),
                rs.getInt("quantidade"),
                rs.getInt("estoque_minimo"),
                categoria,
                rs.getString("nome_categoria"));
    }

    private void definirCategoria(PreparedStatement stmt, int posicao, Integer idCategoria)
            throws SQLException {
        if (idCategoria == null) {
            stmt.setNull(posicao, Types.INTEGER);
        } else {
            stmt.setInt(posicao, idCategoria);
        }
    }
}
