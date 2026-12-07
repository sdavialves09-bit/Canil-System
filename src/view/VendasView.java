package view;

import java.sql.SQLException;
import java.util.List;

import model.Venda;
import model.VendaDAO;


public class VendasView extends CadastroPanel<Venda> {

    private static final long serialVersionUID = 1L;

    private final VendaDAO dao = new VendaDAO();

    public VendasView() {
        super("venda(s)", VendaDAO.CAMPOS,
                new String[] { "Código", "Cód. cliente", "Data", "Valor total", "Pagamento" },
                new int[] { 60, 90, 100, 110, 120 }, true);
        pesquisar();
    }

    @Override
    protected List<Venda> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(Venda v) {
        return new Object[] { v.getIdVenda(), v.getIdCliente(), Conversor.data(v.getDataVenda()),
                Conversor.numero(v.getValorTotal()), v.getFormaPagamento() };
    }

    @Override
    protected void abrirFormulario(Venda existente) {
        new VendaForm(janela(), existente).setVisible(true);
    }

    @Override
    protected void excluirItem(Venda v) throws SQLException {
        dao.excluir(v.getIdVenda());
    }

    @Override
    protected String descrever(Venda v) {
        return "a venda #" + v.getIdVenda();
    }
}
