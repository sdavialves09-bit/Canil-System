package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemVendaDAO {

    public static final String[] CAMPOS = { "Código", "Cód. venda", "Tipo do item", "Cód. cachorro",
            "Cód. entrega", "Valor unitário" };
    private static final String[] COLUNAS = { "id_item_venda", "id_venda", "tipo_item", "id_cachorro",
            "id_entrega", "valor_unitario" };

    private static final String SELECT = "SELECT id_item_venda, id_venda, tipo_item, id_cachorro, "
            + "id_entrega, valor_unitario FROM vendas.item_venda";
    private static final String ORDEM = " ORDER BY id_item_venda";

    public List<ItemVenda> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<ItemVenda> lista = new ArrayList<>();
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

    public void inserir(ItemVenda i) throws SQLException {
        Sql.executar("INSERT INTO vendas.item_venda (id_venda, tipo_item, id_cachorro, id_entrega, "
                + "valor_unitario) VALUES (?, ?, ?, ?, ?)",
                i.getIdVenda(), i.getTipoItem(), i.getIdCachorro(), i.getIdEntrega(), i.getValorUnitario());
    }

    public boolean atualizar(ItemVenda i) throws SQLException {
        return Sql.executar("UPDATE vendas.item_venda SET id_venda = ?, tipo_item = ?, id_cachorro = ?, "
                + "id_entrega = ?, valor_unitario = ? WHERE id_item_venda = ?",
                i.getIdVenda(), i.getTipoItem(), i.getIdCachorro(), i.getIdEntrega(), i.getValorUnitario(),
                i.getIdItemVenda()) > 0;
    }

    public void excluir(int idItemVenda) throws SQLException {
        Sql.executar("DELETE FROM vendas.item_venda WHERE id_item_venda = ?", idItemVenda);
    }

    private ItemVenda ler(ResultSet rs) throws SQLException {
        ItemVenda i = new ItemVenda();
        i.setIdItemVenda(rs.getInt("id_item_venda"));
        i.setIdVenda(rs.getInt("id_venda"));
        i.setTipoItem(rs.getString("tipo_item"));
        i.setIdCachorro(rs.getObject("id_cachorro", Integer.class));
        i.setIdEntrega(rs.getObject("id_entrega", Integer.class));
        i.setValorUnitario(rs.getBigDecimal("valor_unitario"));
        return i;
    }
}
