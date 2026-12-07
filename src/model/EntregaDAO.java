package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EntregaDAO {

    public static final String[] CAMPOS = { "Código", "Cód. venda", "Endereço", "Data (aaaa-mm-dd)",
            "Custo de transporte", "Status" };
    private static final String[] COLUNAS = { "id_entrega", "id_venda", "endereco_entrega", "data_entrega",
            "custo_transporte", "status" };

    private static final String SELECT = "SELECT id_entrega, id_venda, endereco_entrega, data_entrega, "
            + "custo_transporte, status FROM logistica.entrega";
    private static final String ORDEM = " ORDER BY data_entrega DESC, id_entrega DESC";

    public List<Entrega> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<Entrega> lista = new ArrayList<>();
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

    public void inserir(Entrega e) throws SQLException {
        Sql.executar("INSERT INTO logistica.entrega (id_venda, endereco_entrega, data_entrega, "
                + "custo_transporte, status) VALUES (?, ?, ?, ?, ?)",
                e.getIdVenda(), e.getEnderecoEntrega(), e.getDataEntrega(), e.getCustoTransporte(), e.getStatus());
    }

    public boolean atualizar(Entrega e) throws SQLException {
        return Sql.executar("UPDATE logistica.entrega SET id_venda = ?, endereco_entrega = ?, data_entrega = ?, "
                + "custo_transporte = ?, status = ? WHERE id_entrega = ?",
                e.getIdVenda(), e.getEnderecoEntrega(), e.getDataEntrega(), e.getCustoTransporte(),
                e.getStatus(), e.getIdEntrega()) > 0;
    }

    public void excluir(int idEntrega) throws SQLException {
        Sql.executar("DELETE FROM logistica.entrega WHERE id_entrega = ?", idEntrega);
    }

    private Entrega ler(ResultSet rs) throws SQLException {
        Entrega e = new Entrega();
        e.setIdEntrega(rs.getInt("id_entrega"));
        e.setIdVenda(rs.getInt("id_venda"));
        e.setEnderecoEntrega(rs.getString("endereco_entrega"));
        e.setDataEntrega(rs.getObject("data_entrega", LocalDate.class));
        e.setCustoTransporte(rs.getBigDecimal("custo_transporte"));
        e.setStatus(rs.getString("status"));
        return e;
    }
}
