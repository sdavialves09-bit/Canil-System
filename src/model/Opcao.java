package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class Opcao {

    public static final Opcao NENHUM = new Opcao(null, "(nenhum)");

    private final Integer id;
    private final String texto;

    public Opcao(Integer id, String texto) {
        this.id = id;
        this.texto = texto;
    }

    public Integer getId() {
        return id;
    }

    @Override
    public String toString() {
        return texto;
    }


    public static List<Opcao> clientes() throws SQLException {
        return consultar("SELECT id_cliente, '#' || id_cliente || ' - ' || nome "
                + "FROM vendas.cliente ORDER BY LOWER(nome)");
    }

    public static List<Opcao> cachorros() throws SQLException {
        return consultar("SELECT id_cachorro, '#' || id_cachorro || ' - ' || COALESCE(nome, '(sem nome)') "
                + "|| ' (' || raca || ')' FROM vendas.cachorro ORDER BY id_cachorro");
    }

    public static List<Opcao> vendas() throws SQLException {
        return consultar("SELECT id_venda, 'Venda #' || id_venda || ' - ' || to_char(data_venda, 'DD/MM/YYYY') "
                + "|| ' - R$ ' || valor_total FROM vendas.venda ORDER BY id_venda DESC");
    }

    public static List<Opcao> entregas() throws SQLException {
        return consultar("SELECT id_entrega, 'Entrega #' || id_entrega || ' - ' "
                + "|| to_char(data_entrega, 'DD/MM/YYYY') || ' - ' || status "
                + "FROM logistica.entrega ORDER BY id_entrega DESC");
    }

    public static List<Opcao> fornecedores() throws SQLException {
        return consultar("SELECT id_fornecedor, '#' || id_fornecedor || ' - ' || nome "
                + "FROM compras.fornecedor ORDER BY LOWER(nome)");
    }

    public static List<Opcao> compras() throws SQLException {
        return consultar("SELECT id_compra, 'Compra #' || id_compra || ' - ' || to_char(data_compra, 'DD/MM/YYYY') "
                + "|| ' - R$ ' || valor FROM compras.compra ORDER BY id_compra DESC");
    }

    public static List<Opcao> insumos() throws SQLException {
        return consultar("SELECT id_insumo, '#' || id_insumo || ' - ' || nome || ' (' || unidade_medida || ')' "
                + "FROM estoque.insumo ORDER BY LOWER(nome)");
    }


    public static List<Opcao> comNenhum(List<Opcao> lista) {
        List<Opcao> nova = new ArrayList<>();
        nova.add(NENHUM);
        nova.addAll(lista);
        return nova;
    }

    private static List<Opcao> consultar(String sql) throws SQLException {
        List<Opcao> lista = new ArrayList<>();
        Connection con = Conexao.get();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Opcao(rs.getInt(1), rs.getString(2)));
            }
        }
        return lista;
    }
}
