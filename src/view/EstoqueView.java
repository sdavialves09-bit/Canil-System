package view;

import java.sql.SQLException;
import java.util.List;

import model.MovimentacaoEstoque;
import model.MovimentacaoEstoqueDAO;


public class EstoqueView extends CadastroPanel<MovimentacaoEstoque> {

    private static final long serialVersionUID = 1L;

    private final MovimentacaoEstoqueDAO dao = new MovimentacaoEstoqueDAO();

    public EstoqueView() {
        super("movimentação(ões)", MovimentacaoEstoqueDAO.CAMPOS,
                new String[] { "Código", "Cód. insumo", "Cód. compra", "Tipo", "Quantidade", "Data" },
                new int[] { 60, 90, 90, 80, 100, 130 }, false);
        pesquisar();
    }

    @Override
    protected List<MovimentacaoEstoque> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(MovimentacaoEstoque m) {
        return new Object[] { m.getIdMovimentacao(), m.getIdInsumo(), m.getIdCompra(), m.getTipo(),
                Conversor.numero(m.getQuantidade()), Conversor.dataHora(m.getDataMovimentacao()) };
    }

    @Override
    protected void abrirFormulario(MovimentacaoEstoque existente) {
        new MovimentacaoForm(janela()).setVisible(true); 
    }

    @Override
    protected void excluirItem(MovimentacaoEstoque m) {
    }

    @Override
    protected String descrever(MovimentacaoEstoque m) {
        return "a movimentação #" + m.getIdMovimentacao();
    }
}
