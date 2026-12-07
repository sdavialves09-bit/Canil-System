package view;

import java.sql.SQLException;
import java.util.List;

import model.Cachorro;
import model.CachorroDAO;

public class CachorrosView extends CadastroPanel<Cachorro> {

    private static final long serialVersionUID = 1L;

    private final CachorroDAO dao = new CachorroDAO();

    public CachorrosView() {
        super("cachorro(s)", CachorroDAO.CAMPOS,
                new String[] { "Código", "Nome", "Raça", "Nascimento", "Linhagem", "Custo", "Status" },
                new int[] { 60, 150, 150, 90, 150, 90, 100 }, true);
        pesquisar();
    }

    @Override
    protected List<Cachorro> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(Cachorro c) {
        return new Object[] { c.getIdCachorro(), c.getNome(), c.getRaca(), Conversor.data(c.getDataNascimento()),
                c.getLinhagemPedigree(), Conversor.numero(c.getCustoAquisicao()), c.getStatus() };
    }

    @Override
    protected void abrirFormulario(Cachorro existente) {
        new CachorroForm(janela(), existente).setVisible(true);
    }

    @Override
    protected void excluirItem(Cachorro c) throws SQLException {
        dao.excluir(c.getIdCachorro());
    }

    @Override
    protected String descrever(Cachorro c) {
        return "o cachorro " + (c.getNome() != null ? c.getNome() : c.getRaca() + " #" + c.getIdCachorro());
    }
}
