package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InsumoDAO {

    public static final String[] CAMPOS = { "Código", "Nome", "Tipo", "Unidade", "Quantidade atual",
            "Quantidade mínima" };
    private static final String[] COLUNAS = { "id_insumo", "nome", "tipo", "unidade_medida",
            "quantidade_atual", "quantidade_minima" };

    private static final String SELECT = "SELECT id_insumo, nome, tipo, unidade_medida, quantidade_atual, "
            + "quantidade_minima FROM estoque.insumo";
    private static final String ORDEM = " ORDER BY LOWER(nome)";

    public List<Insumo> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<Insumo> lista = new ArrayList<>();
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

    public void inserir(Insumo i) throws SQLException {
        Sql.executar("INSERT INTO estoque.insumo (nome, tipo, unidade_medida, quantidade_atual, "
                + "quantidade_minima) VALUES (?, ?, ?, ?, ?)",
                i.getNome(), i.getTipo(), i.getUnidadeMedida(), i.getQuantidadeAtual(), i.getQuantidadeMinima());
    }

  
    public boolean atualizar(Insumo i) throws SQLException {
        return Sql.executar("UPDATE estoque.insumo SET nome = ?, tipo = ?, unidade_medida = ?, "
                + "quantidade_minima = ? WHERE id_insumo = ?",
                i.getNome(), i.getTipo(), i.getUnidadeMedida(), i.getQuantidadeMinima(), i.getIdInsumo()) > 0;
    }


    public void excluir(int idInsumo) throws SQLException {
        Sql.executar("DELETE FROM estoque.insumo WHERE id_insumo = ?", idInsumo);
    }

    private Insumo ler(ResultSet rs) throws SQLException {
        Insumo i = new Insumo();
        i.setIdInsumo(rs.getInt("id_insumo"));
        i.setNome(rs.getString("nome"));
        i.setTipo(rs.getString("tipo"));
        i.setUnidadeMedida(rs.getString("unidade_medida"));
        i.setQuantidadeAtual(rs.getBigDecimal("quantidade_atual"));
        i.setQuantidadeMinima(rs.getBigDecimal("quantidade_minima"));
        return i;
    }
}
