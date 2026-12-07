package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexao {

    private static final String URL = "jdbc:postgresql://localhost:5432/canilsystem";
    private static final String USER = "postgres";
    private static final String SENHA = "1234";

    private static Connection con;

    private Conexao() {
    }

    public static Connection get() throws SQLException {
        if (con == null || con.isClosed() || !con.isValid(2)) {
            con = DriverManager.getConnection(URL, USER, SENHA);
        }
        return con;
    }

    public static void fechar() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar a conexão: " + e.getMessage());
        }
        con = null;
    }

    public static String mensagem(SQLException e) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();

        if (estado.startsWith("08")) {
            return "Não foi possível conectar ao banco de dados.";
        }
        if (estado.startsWith("28")) {
            return "Usuário ou senha do banco de dados incorretos.";
        }
        return switch (estado) {
            case "23505" -> "Já existe um registro com esse valor (por exemplo, CPF repetido).";
            case "23503" -> "Não é possível concluir: existem registros ligados a este item.";
            case "23502" -> "Há um campo obrigatório sem valor.";
            case "22001" -> "Um dos textos é longo demais para o campo.";
            default -> "Erro no banco de dados: " + e.getMessage();
        };
    }
}
