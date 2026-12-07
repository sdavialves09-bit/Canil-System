package view;

import java.sql.SQLException;
import java.util.List;

import model.Compra;
import model.CompraDAO;

public class ComprasView extends CadastroPanel<Compra> {

    private static final long serialVersionUID = 1L;

    private final CompraDAO dao = new CompraDAO();

    public ComprasView() {
        super("compra(s)", CompraDAO.CAMPOS,
                new String[] { "Código", "Cód. fornecedor", "Categoria", "Descrição", "Valor", "Data" },
                new int[] { 60, 110, 120, 260, 100, 90 }, true);
        pesquisar();
    }

    @Override
    protected List<Compra> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(Compra c) {
        return new Object[] { c.getIdCompra(), c.getIdFornecedor(), c.getCategoria(), c.getDescricao(),
                Conversor.numero(c.getValor()), Conversor.data(c.getDataCompra()) };
    }

    @Override
    protected void abrirFormulario(Compra existente) {
        new CompraForm(janela(), existente).setVisible(true);
    }

    @Override
    protected void excluirItem(Compra c) throws SQLException {
        dao.excluir(c.getIdCompra());
    }

    @Override
    protected String descrever(Compra c) {
        return "a compra #" + c.getIdCompra();
    }
}
