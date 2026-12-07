package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;


final class Sql {

    private Sql() {
    }

    static int executar(String sql, Object... params) throws SQLException {
        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        }
    }

    /** Monta o padrão do ILIKE: "contém o texto" (com % e _ digitados pelo usuário escapados). */
    static String curinga(String texto) {
        String escapado = texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escapado + "%";
    }
}
