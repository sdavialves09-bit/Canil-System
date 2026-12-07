package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FornecedorDAO {

    public static final String[] CAMPOS = { "Código", "Nome", "Telefone", "E-mail", "Tipo fornecido" };
    private static final String[] COLUNAS = { "id_fornecedor", "nome", "telefone", "email", "tipo_fornecido" };

    private static final String SELECT = "SELECT id_fornecedor, nome, telefone, email, tipo_fornecido "
            + "FROM compras.fornecedor";
    private static final String ORDEM = " ORDER BY LOWER(nome)";

    public List<Fornecedor> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<Fornecedor> lista = new ArrayList<>();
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

    public void inserir(Fornecedor f) throws SQLException {
        Sql.executar("INSERT INTO compras.fornecedor (nome, telefone, email, tipo_fornecido) "
                + "VALUES (?, ?, ?, ?)",
                f.getNome(), f.getTelefone(), f.getEmail(), f.getTipoFornecido());
    }

    /** @return false se o registro não existe mais (foi excluído por outra pessoa). */
    public boolean atualizar(Fornecedor f) throws SQLException {
        return Sql.executar("UPDATE compras.fornecedor SET nome = ?, telefone = ?, email = ?, "
                + "tipo_fornecido = ? WHERE id_fornecedor = ?",
                f.getNome(), f.getTelefone(), f.getEmail(), f.getTipoFornecido(), f.getIdFornecedor()) > 0;
    }

    public void excluir(int idFornecedor) throws SQLException {
        Sql.executar("DELETE FROM compras.fornecedor WHERE id_fornecedor = ?", idFornecedor);
    }

    private Fornecedor ler(ResultSet rs) throws SQLException {
        Fornecedor f = new Fornecedor();
        f.setIdFornecedor(rs.getInt("id_fornecedor"));
        f.setNome(rs.getString("nome"));
        f.setTelefone(rs.getString("telefone"));
        f.setEmail(rs.getString("email"));
        f.setTipoFornecido(rs.getString("tipo_fornecido"));
        return f;
    }
}
