package estoque;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO das vendas: registrar a venda e consultas para os relatórios.
public class VendaDAO {

    // Registra a venda inteira numa TRANSAÇÃO:
    // cria a venda, salva cada item, dá baixa no estoque e registra a movimentação.
    // Se UM item não tiver estoque, nada é gravado (rollback).
    // Retorna o número da venda.
    public int registrarVenda(List<ItemVenda> itens, String formaPagamento)
            throws SQLException, EstoqueException {
        if (itens.isEmpty()) {
            throw new EstoqueException("O carrinho está vazio.");
        }
        double total = 0;
        for (ItemVenda item : itens) {
            total += item.getSubtotal();
        }

        try (Connection con = Conexao.conectar()) {
            con.setAutoCommit(false);
            try {
                int idVenda;
                String sqlVenda = "INSERT INTO vendas (forma_pagamento, total) VALUES (?, ?)";
                try (PreparedStatement stmt = con.prepareStatement(sqlVenda, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setString(1, formaPagamento);
                    stmt.setDouble(2, total);
                    stmt.executeUpdate();
                    try (ResultSet chaves = stmt.getGeneratedKeys()) {
                        chaves.next();
                        idVenda = chaves.getInt(1);
                    }
                }

                String sqlBaixa = "UPDATE produtos SET quantidade = quantidade - ? "
                                + "WHERE id_produto = ? AND quantidade >= ?";
                String sqlItem = "INSERT INTO itens_venda (id_venda, id_produto, nome_produto, quantidade, preco_unitario) "
                               + "VALUES (?, ?, ?, ?, ?)";
                String sqlMov = "INSERT INTO movimentacoes (id_produto, tipo, quantidade) VALUES (?, 'SAIDA', ?)";

                try (PreparedStatement baixa = con.prepareStatement(sqlBaixa);
                     PreparedStatement item = con.prepareStatement(sqlItem);
                     PreparedStatement mov = con.prepareStatement(sqlMov)) {
                    for (ItemVenda i : itens) {
                        baixa.setInt(1, i.getQuantidade());
                        baixa.setInt(2, i.getIdProduto());
                        baixa.setInt(3, i.getQuantidade());
                        if (baixa.executeUpdate() == 0) {
                            throw new EstoqueException("Estoque insuficiente para: " + i.getNomeProduto());
                        }

                        item.setInt(1, idVenda);
                        item.setInt(2, i.getIdProduto());
                        item.setString(3, i.getNomeProduto());
                        item.setInt(4, i.getQuantidade());
                        item.setDouble(5, i.getPrecoUnitario());
                        item.executeUpdate();

                        mov.setInt(1, i.getIdProduto());
                        mov.setInt(2, i.getQuantidade());
                        mov.executeUpdate();
                    }
                }

                con.commit();
                return idVenda;
            } catch (SQLException | EstoqueException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // ===================== RELATÓRIOS =====================
    // Cada relatório devolve uma lista de linhas (Object[]) prontas para
    // colocar numa JTable. Os cálculos (SUM, COUNT, GROUP BY) o MySQL faz.

    // Vendas no período: nº, data/hora, forma de pagamento, qtd de itens, total
    public List<Object[]> vendasNoPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT v.id_venda, v.data_hora, v.forma_pagamento, "
                   + "SUM(i.quantidade) AS itens, v.total "
                   + "FROM vendas v JOIN itens_venda i ON i.id_venda = v.id_venda "
                   + "WHERE v.data_hora >= ? AND v.data_hora < ? "
                   + "GROUP BY v.id_venda, v.data_hora, v.forma_pagamento, v.total "
                   + "ORDER BY v.data_hora DESC, v.id_venda DESC";
        return consultar(sql, inicio, fim, rs -> new Object[]{
                rs.getInt("id_venda"),
                rs.getTimestamp("data_hora").toLocalDateTime(),
                rs.getString("forma_pagamento"),
                rs.getInt("itens"),
                rs.getDouble("total")});
    }

    // Produtos mais vendidos no período: produto, quantidade, faturamento
    public List<Object[]> maisVendidos(LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT i.nome_produto, SUM(i.quantidade) AS qtd, "
                   + "SUM(i.quantidade * i.preco_unitario) AS faturamento "
                   + "FROM itens_venda i JOIN vendas v ON v.id_venda = i.id_venda "
                   + "WHERE v.data_hora >= ? AND v.data_hora < ? "
                   + "GROUP BY i.nome_produto ORDER BY qtd DESC, faturamento DESC";
        return consultar(sql, inicio, fim, rs -> new Object[]{
                rs.getString("nome_produto"),
                rs.getInt("qtd"),
                rs.getDouble("faturamento")});
    }

    // Faturamento por forma de pagamento: forma, nº de vendas, total
    public List<Object[]> porFormaPagamento(LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT forma_pagamento, COUNT(*) AS vendas, SUM(total) AS total "
                   + "FROM vendas WHERE data_hora >= ? AND data_hora < ? "
                   + "GROUP BY forma_pagamento ORDER BY total DESC";
        return consultar(sql, inicio, fim, rs -> new Object[]{
                rs.getString("forma_pagamento"),
                rs.getInt("vendas"),
                rs.getDouble("total")});
    }

    // Faturamento por dia: data, nº de vendas, total
    public List<Object[]> porDia(LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT DATE(data_hora) AS dia, COUNT(*) AS vendas, SUM(total) AS total "
                   + "FROM vendas WHERE data_hora >= ? AND data_hora < ? "
                   + "GROUP BY DATE(data_hora) ORDER BY dia";
        return consultar(sql, inicio, fim, rs -> new Object[]{
                rs.getDate("dia").toLocalDate(),
                rs.getInt("vendas"),
                rs.getDouble("total")});
    }

    // Itens de uma venda (para ver o "cupom")
    public List<ItemVenda> itensDaVenda(int idVenda) throws SQLException {
        String sql = "SELECT id_produto, nome_produto, quantidade, preco_unitario "
                   + "FROM itens_venda WHERE id_venda = ? ORDER BY id_item";
        List<ItemVenda> itens = new ArrayList<>();
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idVenda);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    itens.add(new ItemVenda(rs.getInt("id_produto"), rs.getString("nome_produto"),
                            rs.getInt("quantidade"), rs.getDouble("preco_unitario")));
                }
            }
        }
        return itens;
    }

    // ---------- auxiliar ----------

    // "Interface funcional": diz como transformar UMA linha do ResultSet em Object[].
    // Assim cada relatório passa só esse pedaço (uma lambda) e o resto é reaproveitado.
    private interface LeitorDeLinha {
        Object[] ler(ResultSet rs) throws SQLException;
    }

    // O período vai do primeiro minuto de "inicio" até o fim do dia "fim"
    private List<Object[]> consultar(String sql, LocalDate inicio, LocalDate fim, LeitorDeLinha leitor)
            throws SQLException {
        List<Object[]> linhas = new ArrayList<>();
        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(inicio.atStartOfDay()));
            stmt.setTimestamp(2, Timestamp.valueOf(fim.plusDays(1).atStartOfDay()));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    linhas.add(leitor.ler(rs));
                }
            }
        }
        return linhas;
    }
}
