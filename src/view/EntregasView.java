package view;

import java.sql.SQLException;
import java.util.List;

import model.Entrega;
import model.EntregaDAO;


public class EntregasView extends CadastroPanel<Entrega> {

    private static final long serialVersionUID = 1L;

    private final EntregaDAO dao = new EntregaDAO();

    public EntregasView() {
        super("entrega(s)", EntregaDAO.CAMPOS,
                new String[] { "Código", "Cód. venda", "Endereço", "Data", "Transporte", "Status" },
                new int[] { 60, 90, 280, 90, 90, 90 }, true);
        pesquisar();
    }

    @Override
    protected List<Entrega> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(Entrega e) {
        return new Object[] { e.getIdEntrega(), e.getIdVenda(), e.getEnderecoEntrega(),
                Conversor.data(e.getDataEntrega()), Conversor.numero(e.getCustoTransporte()), e.getStatus() };
    }

    @Override
    protected void abrirFormulario(Entrega existente) {
        new EntregaForm(janela(), existente).setVisible(true);
    }

    @Override
    protected void excluirItem(Entrega e) throws SQLException {
        dao.excluir(e.getIdEntrega());
    }

    @Override
    protected String descrever(Entrega e) {
        return "a entrega #" + e.getIdEntrega();
    }
}
