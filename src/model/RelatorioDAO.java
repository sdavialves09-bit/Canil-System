package model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class RelatorioDAO {


    public List<LinhaRelatorio> entradas(LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT v.id_venda AS codigo, v.data_venda AS dia, c.nome AS nome, "
                + "v.forma_pagamento AS detalhe, v.valor_total AS valor "
                + "FROM vendas.venda v "
                + "JOIN vendas.cliente c ON c.id_cliente = v.id_cliente "
                + "WHERE v.data_venda BETWEEN ? AND ? "
                + "ORDER BY v.data_venda, v.id_venda";
        return consultar(sql, inicio, fim);
    }

    public List<LinhaRelatorio> saidas(LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT co.id_compra AS codigo, co.data_compra AS dia, f.nome AS nome, "
                + "co.categoria || COALESCE(' - ' || co.descricao, '') AS detalhe, co.valor AS valor "
                + "FROM compras.compra co "
                + "JOIN compras.fornecedor f ON f.id_fornecedor = co.id_fornecedor "
                + "WHERE co.data_compra BETWEEN ? AND ? "
                + "ORDER BY co.data_compra, co.id_compra";
        return consultar(sql, inicio, fim);
    }

    public static BigDecimal somar(List<LinhaRelatorio> linhas) {
        BigDecimal total = BigDecimal.ZERO;
        for (LinhaRelatorio l : linhas) {
            total = total.add(l.getValor());
        }
        return total;
    }

    private List<LinhaRelatorio> consultar(String sql, LocalDate inicio, LocalDate fim) throws SQLException {
        List<LinhaRelatorio> lista = new ArrayList<>();
        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, inicio);
            ps.setObject(2, fim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new LinhaRelatorio(
                            rs.getInt("codigo"),
                            rs.getObject("dia", LocalDate.class),
                            rs.getString("nome"),
                            rs.getString("detalhe"),
                            rs.getBigDecimal("valor")));
                }
            }
        }
        return lista;
    }
}
