package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VendaDAO {

    public static final String[] CAMPOS = { "Código", "Cód. cliente", "Data (aaaa-mm-dd)", "Valor total",
            "Forma de pagamento" };
    private static final String[] COLUNAS = { "id_venda", "id_cliente", "data_venda", "valor_total",
            "forma_pagamento" };

    private static final String SELECT = "SELECT id_venda, id_cliente, data_venda, valor_total, "
            + "forma_pagamento FROM vendas.venda";
    private static final String ORDEM = " ORDER BY data_venda DESC, id_venda DESC";

    public List<Venda> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<Venda> lista = new ArrayList<>();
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

    public void inserir(Venda v) throws SQLException {
        Sql.executar("INSERT INTO vendas.venda (id_cliente, data_venda, valor_total, forma_pagamento) "
                + "VALUES (?, ?, ?, ?)",
                v.getIdCliente(), v.getDataVenda(), v.getValorTotal(), v.getFormaPagamento());
    }

    public boolean atualizar(Venda v) throws SQLException {
        return Sql.executar("UPDATE vendas.venda SET id_cliente = ?, data_venda = ?, valor_total = ?, "
                + "forma_pagamento = ? WHERE id_venda = ?",
                v.getIdCliente(), v.getDataVenda(), v.getValorTotal(), v.getFormaPagamento(),
                v.getIdVenda()) > 0;
    }

    public void excluir(int idVenda) throws SQLException {
        Sql.executar("DELETE FROM vendas.venda WHERE id_venda = ?", idVenda);
    }

    private Venda ler(ResultSet rs) throws SQLException {
        Venda v = new Venda();
        v.setIdVenda(rs.getInt("id_venda"));
        v.setIdCliente(rs.getInt("id_cliente"));
        v.setDataVenda(rs.getObject("data_venda", LocalDate.class));
        v.setValorTotal(rs.getBigDecimal("valor_total"));
        v.setFormaPagamento(rs.getString("forma_pagamento"));
        return v;
    }
}
