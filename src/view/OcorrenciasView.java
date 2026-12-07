package view;

import java.sql.SQLException;
import java.util.List;

import model.Ocorrencia;
import model.OcorrenciaDAO;


public class OcorrenciasView extends CadastroPanel<Ocorrencia> {

    private static final long serialVersionUID = 1L;

    private final OcorrenciaDAO dao = new OcorrenciaDAO();

    public OcorrenciasView() {
        super("ocorrência(s)", OcorrenciaDAO.CAMPOS,
                new String[] { "Código", "Cód. venda", "Cód. compra", "Cód. entrega", "Descrição", "Data" },
                new int[] { 60, 80, 90, 90, 320, 120 }, true);
        pesquisar();
    }

    @Override
    protected List<Ocorrencia> listar(int campo, String texto) throws SQLException {
        return dao.listar(campo, texto);
    }

    @Override
    protected Object[] linha(Ocorrencia o) {
        return new Object[] { o.getIdOcorrencia(), o.getIdVenda(), o.getIdCompra(), o.getIdEntrega(),
                o.getDescricao(), Conversor.dataHora(o.getDataOcorrencia()) };
    }

    @Override
    protected void abrirFormulario(Ocorrencia existente) {
        new OcorrenciaForm(janela(), existente).setVisible(true);
    }

    @Override
    protected void excluirItem(Ocorrencia o) throws SQLException {
        dao.excluir(o.getIdOcorrencia());
    }

    @Override
    protected String descrever(Ocorrencia o) {
        return "a ocorrência #" + o.getIdOcorrencia();
    }
}
