package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public static final String[] CAMPOS = { "Código", "Nome", "CPF", "Telefone", "CEP",
            "Logradouro", "Número", "Complemento", "Bairro", "Cidade", "UF" };
    private static final String[] COLUNAS = { "id_cliente", "nome", "cpf", "telefone", "cep",
            "logradouro", "numero", "complemento", "bairro", "cidade", "uf" };

    private static final String SELECT = "SELECT id_cliente, nome, cpf, telefone, cep, logradouro, "
            + "numero, complemento, bairro, cidade, uf FROM vendas.cliente";

    public record Vinculos(int vendas, int entregas, int ocorrencias) {
        public boolean temVinculos() {
            return vendas > 0 || entregas > 0 || ocorrencias > 0;
        }
    }

    public List<Cliente> listar(int campo, String texto) throws SQLException {
        texto = texto == null ? "" : texto.trim();
        String coluna = COLUNAS[campo];
        if (coluna.equals("cpf") || coluna.equals("cep")) {
            texto = texto.replaceAll("\\D", ""); // ignora pontos e traços
        }

        String sql = SELECT;
        if (!texto.isEmpty()) {
            sql += " WHERE " + coluna + "::text ILIKE ?";
        }
        sql += " ORDER BY LOWER(nome)";

        List<Cliente> lista = new ArrayList<>();
        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (!texto.isEmpty()) {
                String escapado = texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                ps.setString(1, "%" + escapado + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(ler(rs));
                }
            }
        }
        return lista;
    }


    public void inserir(Cliente c) throws SQLException {
        String sql = "INSERT INTO vendas.cliente (nome, cpf, telefone, cep, logradouro, numero, "
                + "complemento, bairro, cidade, uf) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql, new String[] { "id_cliente" })) {
            preencher(ps, c);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setIdCliente(rs.getInt(1));
                }
            }
        }
    }

    public boolean atualizar(Cliente c) throws SQLException {
        String sql = "UPDATE vendas.cliente SET nome = ?, cpf = ?, telefone = ?, cep = ?, "
                + "logradouro = ?, numero = ?, complemento = ?, bairro = ?, cidade = ?, uf = ? "
                + "WHERE id_cliente = ?";

        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            ps.setInt(11, c.getIdCliente());
            return ps.executeUpdate() > 0;
        }
    }

    public void excluir(int idCliente) throws SQLException {
        executar("DELETE FROM vendas.cliente WHERE id_cliente = ?", idCliente);
    }

    public Vinculos contarVinculos(int idCliente) throws SQLException {
        return new Vinculos(
                contar("SELECT COUNT(*) FROM vendas.venda WHERE id_cliente = ?", idCliente),
                contar("SELECT COUNT(*) FROM logistica.entrega WHERE id_venda IN "
                        + "(SELECT id_venda FROM vendas.venda WHERE id_cliente = ?)", idCliente),
                contar("SELECT COUNT(*) FROM logistica.ocorrencia " + OCORRENCIAS_DO_CLIENTE,
                        idCliente, idCliente));
    }

    public void excluirComTudo(int idCliente) throws SQLException {
        Connection con = Conexao.get();
        try {
            con.setAutoCommit(false);

            executar("UPDATE vendas.cachorro SET status = 'disponivel' WHERE id_cachorro IN ("
                    + "SELECT iv.id_cachorro FROM vendas.item_venda iv "
                    + "JOIN vendas.venda v ON v.id_venda = iv.id_venda "
                    + "WHERE v.id_cliente = ? AND iv.id_cachorro IS NOT NULL)", idCliente);
            executar("DELETE FROM logistica.ocorrencia " + OCORRENCIAS_DO_CLIENTE, idCliente, idCliente);
            executar("DELETE FROM vendas.item_venda WHERE id_venda IN "
                    + "(SELECT id_venda FROM vendas.venda WHERE id_cliente = ?)", idCliente);
            executar("DELETE FROM logistica.entrega WHERE id_venda IN "
                    + "(SELECT id_venda FROM vendas.venda WHERE id_cliente = ?)", idCliente);
            executar("DELETE FROM vendas.venda WHERE id_cliente = ?", idCliente);
            executar("DELETE FROM vendas.cliente WHERE id_cliente = ?", idCliente);

            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    private static final String OCORRENCIAS_DO_CLIENTE =
            "WHERE id_venda IN (SELECT id_venda FROM vendas.venda WHERE id_cliente = ?) "
            + "OR id_entrega IN (SELECT e.id_entrega FROM logistica.entrega e "
            + "JOIN vendas.venda v ON v.id_venda = e.id_venda WHERE v.id_cliente = ?)";


    private Cliente ler(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNome(trim(rs.getString("nome")));
        c.setCpf(trim(rs.getString("cpf")));
        c.setTelefone(trim(rs.getString("telefone")));
        c.setCep(trim(rs.getString("cep")));
        c.setLogradouro(trim(rs.getString("logradouro")));
        c.setNumero(trim(rs.getString("numero")));
        c.setComplemento(trim(rs.getString("complemento")));
        c.setBairro(trim(rs.getString("bairro")));
        c.setCidade(trim(rs.getString("cidade")));
        c.setUf(trim(rs.getString("uf")));
        return c;
    }

    private String trim(String valor) {
        return valor == null ? null : valor.trim();
    }

    private void preencher(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNome());
        ps.setString(2, c.getCpf());
        ps.setString(3, c.getTelefone());
        ps.setString(4, c.getCep());
        ps.setString(5, c.getLogradouro());
        ps.setString(6, c.getNumero());
        ps.setString(7, c.getComplemento());
        ps.setString(8, c.getBairro());
        ps.setString(9, c.getCidade());
        ps.setString(10, c.getUf());
    }

    private int contar(String sql, int... params) throws SQLException {
        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            vincular(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int executar(String sql, int... params) throws SQLException {
        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            vincular(ps, params);
            return ps.executeUpdate();
        }
    }

    private void vincular(PreparedStatement ps, int[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setInt(i + 1, params[i]);
        }
    }
}
