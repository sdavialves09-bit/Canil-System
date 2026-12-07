package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CachorroDAO {

	
    public static final String[] CAMPOS = { "Código", "Nome", "Raça", "Nascimento (aaaa-mm-dd)",
            "Linhagem", "Custo de aquisição", "Status" };
    
    private static final String[] COLUNAS = { "id_cachorro", "nome", "raca", "data_nascimento",
            "linhagem_pedigree", "custo_aquisicao", "status" };

    private static final String SELECT = "SELECT id_cachorro, nome, raca, data_nascimento, "
            + "linhagem_pedigree, custo_aquisicao, status FROM vendas.cachorro";
    private static final String ORDEM = " ORDER BY id_cachorro";

    public List<Cachorro> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + COLUNAS[campo] + "::text ILIKE ?";
        }
        sql += ORDEM;

        List<Cachorro> lista = new ArrayList<>();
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

    public void inserir(Cachorro c) throws SQLException {
        Sql.executar("INSERT INTO vendas.cachorro (nome, raca, data_nascimento, linhagem_pedigree, "
                + "custo_aquisicao, status) VALUES (?, ?, ?, ?, ?, ?)",
                c.getNome(), c.getRaca(), c.getDataNascimento(), c.getLinhagemPedigree(),
                c.getCustoAquisicao(), c.getStatus());
    }


    public boolean atualizar(Cachorro c) throws SQLException {
        return Sql.executar("UPDATE vendas.cachorro SET nome = ?, raca = ?, data_nascimento = ?, "
                + "linhagem_pedigree = ?, custo_aquisicao = ?, status = ? WHERE id_cachorro = ?",
                c.getNome(), c.getRaca(), c.getDataNascimento(), c.getLinhagemPedigree(),
                c.getCustoAquisicao(), c.getStatus(), c.getIdCachorro()) > 0;
    }

    // O banco recusa se o cachorro já estiver em alguma venda. 
    public void excluir(int idCachorro) throws SQLException {
        Sql.executar("DELETE FROM vendas.cachorro WHERE id_cachorro = ?", idCachorro);
    }

    private Cachorro ler(ResultSet rs) throws SQLException {
        Cachorro c = new Cachorro();
        c.setIdCachorro(rs.getInt("id_cachorro"));
        c.setNome(rs.getString("nome"));
        c.setRaca(rs.getString("raca"));
        c.setDataNascimento(rs.getObject("data_nascimento", LocalDate.class));
        c.setLinhagemPedigree(rs.getString("linhagem_pedigree"));
        c.setCustoAquisicao(rs.getBigDecimal("custo_aquisicao"));
        c.setStatus(rs.getString("status"));
        return c;
    }
}
