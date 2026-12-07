package view;

import java.sql.SQLException;
import java.util.List;

import model.ItemVenda;
import model.ItemVendaDAO;


public class ItensVendaView extends CadastroPanel<ItemVenda> {

    private static final long serialVersionUID = 1L;

    private final ItemVendaDAO dao = new ItemVendaDAO();

    public ItensVendaView() {
        super("item(ns)", ItemVendaDAO.CAMPOS,
                new String[] { "Código", "Cód. venda", "Tipo", "Cód. cachorro", "Cód. entrega", "Valor unitário" },
                new int[] { 60, 90, 90, 100, 100, 110 }, true);
        pesquisar();
    }

    @Override
    protected List<ItemVenda> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(ItemVenda i) {
        return new Object[] { i.getIdItemVenda(), i.getIdVenda(), i.getTipoItem(), i.getIdCachorro(),
                i.getIdEntrega(), Conversor.numero(i.getValorUnitario()) };
    }

    @Override
    protected void abrirFormulario(ItemVenda existente) {
        new ItemVendaForm(janela(), existente).setVisible(true);
    }

    @Override
    protected void excluirItem(ItemVenda i) throws SQLException {
        dao.excluir(i.getIdItemVenda());
    }

    @Override
    protected String descrever(ItemVenda i) {
        return "o item #" + i.getIdItemVenda() + " da venda #" + i.getIdVenda();
    }
}
