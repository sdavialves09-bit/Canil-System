package view;

import java.sql.SQLException;
import java.util.List;

import model.Insumo;
import model.InsumoDAO;


public class InsumosView extends CadastroPanel<Insumo> {

    private static final long serialVersionUID = 1L;

    private final InsumoDAO dao = new InsumoDAO();

    public InsumosView() {
        super("insumo(s)", InsumoDAO.CAMPOS,
                new String[] { "Código", "Nome", "Tipo", "Unidade", "Qtd. atual", "Qtd. mínima" },
                new int[] { 60, 220, 100, 70, 90, 90 }, true);
        pesquisar();
    }

    @Override
    protected List<Insumo> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(Insumo i) {
        return new Object[] { i.getIdInsumo(), i.getNome(), i.getTipo(), i.getUnidadeMedida(),
                Conversor.numero(i.getQuantidadeAtual()), Conversor.numero(i.getQuantidadeMinima()) };
    }

    @Override
    protected void abrirFormulario(Insumo existente) {
        new InsumoForm(janela(), existente).setVisible(true);
    }

    @Override
    protected void excluirItem(Insumo i) throws SQLException {
        dao.excluir(i.getIdInsumo());
    }

    @Override
    protected String descrever(Insumo i) {
        return "o insumo " + i.getNome();
    }
}
