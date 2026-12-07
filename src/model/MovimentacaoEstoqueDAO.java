package model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class MovimentacaoEstoqueDAO {

    public static final String[] CAMPOS = { "Código", "Cód. insumo", "Cód. compra", "Tipo", "Quantidade",
            "Data (aaaa-mm-dd)" };
    private static final String[] COLUNAS = { "id_movimentacao", "id_insumo", "id_compra", "tipo",
            "quantidade", "data_movimentacao" };

    private static final String SELECT = "SELECT id_movimentacao, id_insumo, id_compra, tipo, quantidade, "
            + "data_movimentacao FROM estoque.movimentacao_estoque";
    private static final String ORDEM = " ORDER BY data_movimentacao DESC, id_movimentacao DESC";

    public List<MovimentacaoEstoque> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<MovimentacaoEstoque> lista = new ArrayList<>();
        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (!texto.isEmpty()) {
                ps.setString(1, Sql.curinga(texto));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(ler(rs));
                }
            }
        }
        return lista;
    }

 
    public String registrar(MovimentacaoEstoque m) throws SQLException {
        Connection con = Conexao.get();
        try {
            con.setAutoCommit(false);


            BigDecimal atual;
            String nome;
            String unidade;
            String sql = "SELECT nome, unidade_medida, quantidade_atual FROM estoque.insumo "
                    + "WHERE id_insumo = ? FOR UPDATE";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, m.getIdInsumo());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return "Insumo não encontrado.";
                    }
                    nome = rs.getString("nome");
                    unidade = rs.getString("unidade_medida");
                    atual = rs.getBigDecimal("quantidade_atual");
                }
            }

            BigDecimal nova = MovimentacaoEstoque.ENTRADA.equals(m.getTipo())
                    ? atual.add(m.getQuantidade())
                    : atual.subtract(m.getQuantidade());
            if (nova.signum() < 0) {
                con.rollback();
                return "Estoque insuficiente: há " + atual + " " + unidade + " de " + nome
                        + " e a saída é de " + m.getQuantidade() + ".";
            }

            Sql.executar("INSERT INTO estoque.movimentacao_estoque (id_insumo, id_compra, tipo, quantidade, "
                    + "data_movimentacao) VALUES (?, ?, ?, ?, ?)",
                    m.getIdInsumo(), m.getIdCompra(), m.getTipo(), m.getQuantidade(), m.getDataMovimentacao());
            Sql.executar("UPDATE estoque.insumo SET quantidade_atual = ? WHERE id_insumo = ?",
                    nova, m.getIdInsumo());

            con.commit();
            return null;
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    private MovimentacaoEstoque ler(ResultSet rs) throws SQLException {
        MovimentacaoEstoque m = new MovimentacaoEstoque();
        m.setIdMovimentacao(rs.getInt("id_movimentacao"));
        m.setIdInsumo(rs.getInt("id_insumo"));
        m.setIdCompra(rs.getObject("id_compra", Integer.class));
        m.setTipo(rs.getString("tipo"));
        m.setQuantidade(rs.getBigDecimal("quantidade"));
        m.setDataMovimentacao(rs.getObject("data_movimentacao", LocalDateTime.class));
        return m;
    }
}
