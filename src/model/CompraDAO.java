package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CompraDAO {

    public static final String[] CAMPOS = { "Código", "Cód. fornecedor", "Categoria", "Descrição", "Valor",
            "Data (aaaa-mm-dd)" };
    private static final String[] COLUNAS = { "id_compra", "id_fornecedor", "categoria", "descricao",
            "valor", "data_compra" };

    private static final String SELECT = "SELECT id_compra, id_fornecedor, categoria, descricao, valor, "
            + "data_compra FROM compras.compra";
    private static final String ORDEM = " ORDER BY data_compra DESC, id_compra DESC";

    public List<Compra> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<Compra> lista = new ArrayList<>();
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

    public void inserir(Compra c) throws SQLException {
        Sql.executar("INSERT INTO compras.compra (id_fornecedor, categoria, descricao, valor, data_compra) "
                + "VALUES (?, ?, ?, ?, ?)",
                c.getIdFornecedor(), c.getCategoria(), c.getDescricao(), c.getValor(), c.getDataCompra());
    }

    public boolean atualizar(Compra c) throws SQLException {
        return Sql.executar("UPDATE compras.compra SET id_fornecedor = ?, categoria = ?, descricao = ?, "
                + "valor = ?, data_compra = ? WHERE id_compra = ?",
                c.getIdFornecedor(), c.getCategoria(), c.getDescricao(), c.getValor(), c.getDataCompra(),
                c.getIdCompra()) > 0;
    }

    public void excluir(int idCompra) throws SQLException {
        Sql.executar("DELETE FROM compras.compra WHERE id_compra = ?", idCompra);
    }

    private Compra ler(ResultSet rs) throws SQLException {
        Compra c = new Compra();
        c.setIdCompra(rs.getInt("id_compra"));
        c.setIdFornecedor(rs.getInt("id_fornecedor"));
        c.setCategoria(rs.getString("categoria"));
        c.setDescricao(rs.getString("descricao"));
        c.setValor(rs.getBigDecimal("valor"));
        c.setDataCompra(rs.getObject("data_compra", LocalDate.class));
        return c;
    }
}
