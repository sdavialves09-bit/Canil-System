package view;

import java.sql.SQLException;
import java.util.List;

import model.Fornecedor;
import model.FornecedorDAO;


public class FornecedoresView extends CadastroPanel<Fornecedor> {

    private static final long serialVersionUID = 1L;

    private final FornecedorDAO dao = new FornecedorDAO();

    public FornecedoresView() {
        super("fornecedor(es)", FornecedorDAO.CAMPOS,
                new String[] { "Código", "Nome", "Telefone", "E-mail", "Tipo fornecido" },
                new int[] { 60, 200, 110, 200, 160 }, true);
        pesquisar();
    }

    @Override
    protected List<Fornecedor> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(Fornecedor f) {
        return new Object[] { f.getIdFornecedor(), f.getNome(), f.getTelefone(), f.getEmail(),
                f.getTipoFornecido() };
    }

    @Override
    protected void abrirFormulario(Fornecedor existente) {
        new FornecedorForm(janela(), existente).setVisible(true);
    }

    @Override
    protected void excluirItem(Fornecedor f) throws SQLException {
        dao.excluir(f.getIdFornecedor());
    }

    @Override
    protected String descrever(Fornecedor f) {
        return "o fornecedor " + f.getNome();
    }
}
