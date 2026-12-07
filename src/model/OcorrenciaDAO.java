package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class OcorrenciaDAO {

    public static final String[] CAMPOS = { "Código", "Cód. venda", "Cód. compra", "Cód. entrega",
            "Descrição", "Data (aaaa-mm-dd)" };
    private static final String[] COLUNAS = { "id_ocorrencia", "id_venda", "id_compra", "id_entrega",
            "descricao", "data_ocorrencia" };

    private static final String SELECT = "SELECT id_ocorrencia, id_venda, id_compra, id_entrega, "
            + "descricao, data_ocorrencia FROM logistica.ocorrencia";
    private static final String ORDEM = " ORDER BY data_ocorrencia DESC, id_ocorrencia DESC";

    public List<Ocorrencia> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<Ocorrencia> lista = new ArrayList<>();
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

    public void inserir(Ocorrencia o) throws SQLException {
        Sql.executar("INSERT INTO logistica.ocorrencia (id_venda, id_compra, id_entrega, descricao, "
                + "data_ocorrencia) VALUES (?, ?, ?, ?, ?)",
                o.getIdVenda(), o.getIdCompra(), o.getIdEntrega(), o.getDescricao(), o.getDataOcorrencia());
    }

 
    public boolean atualizar(Ocorrencia o) throws SQLException {
        return Sql.executar("UPDATE logistica.ocorrencia SET id_venda = ?, id_compra = ?, id_entrega = ?, "
                + "descricao = ?, data_ocorrencia = ? WHERE id_ocorrencia = ?",
                o.getIdVenda(), o.getIdCompra(), o.getIdEntrega(), o.getDescricao(), o.getDataOcorrencia(),
                o.getIdOcorrencia()) > 0;
    }

    public void excluir(int idOcorrencia) throws SQLException {
        Sql.executar("DELETE FROM logistica.ocorrencia WHERE id_ocorrencia = ?", idOcorrencia);
    }

    private Ocorrencia ler(ResultSet rs) throws SQLException {
        Ocorrencia o = new Ocorrencia();
        o.setIdOcorrencia(rs.getInt("id_ocorrencia"));
        o.setIdVenda(rs.getObject("id_venda", Integer.class));
        o.setIdCompra(rs.getObject("id_compra", Integer.class));
        o.setIdEntrega(rs.getObject("id_entrega", Integer.class));
        o.setDescricao(rs.getString("descricao"));
        o.setDataOcorrencia(rs.getObject("data_ocorrencia", LocalDateTime.class));
        return o;
    }
}
