package estoque;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO = Data Access Object: a ÚNICA classe que fala SQL com a tabela "categorias".
// O resto do programa só chama os métodos (inserir, listar...) sem ver SQL.
public class CategoriaDAO {

    // CREATE
    public void inserir(Categoria categoria) throws SQLException {
        String sql = "INSERT INTO categorias (nome) VALUES (?)";
        // try-with-resources: fecha a conexão sozinho no final, mesmo se der erro
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, categoria.getNome());   // o "?" número 1 vira o nome
            stmt.executeUpdate();
        }
    }

    // READ (todas)
    public List<Categoria> listar() throws SQLException {
        String sql = "SELECT id_categoria, nome FROM categorias ORDER BY nome";
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {   // cada volta = uma linha do resultado
                lista.add(new Categoria(rs.getInt("id_categoria"), rs.getString("nome")));
            }
        }
        return lista;
    }

    // READ (uma)
    public Categoria buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_categoria, nome FROM categorias WHERE id_categoria = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Categoria(rs.getInt("id_categoria"), rs.getString("nome"));
                }
            }
        }
        return null;
    }

    // UPDATE
    public boolean atualizar(Categoria categoria) throws SQLException {
        String sql = "UPDATE categorias SET nome = ? WHERE id_categoria = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, categoria.getNome());
            stmt.setInt(2, categoria.getId());
            return stmt.executeUpdate() > 0;   // quantas linhas mudaram
        }
    }

    // DELETE (os produtos dessa categoria ficam "Sem categoria": ON DELETE SET NULL)
    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM categorias WHERE id_categoria = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
}
