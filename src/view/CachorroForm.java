package view;

import java.awt.Window;
import java.sql.SQLException;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import model.Cachorro;
import model.CachorroDAO;


public class CachorroForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtRaca = new JTextField(25);
    private final JTextField txtNascimento = new JTextField(10);
    private final JTextField txtLinhagem = new JTextField(25);
    private final JTextField txtCusto = new JTextField(12);
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[] { Cachorro.DISPONIVEL, Cachorro.EM_TREINAMENTO, Cachorro.VENDIDO });

    private final CachorroDAO dao = new CachorroDAO();
    private final Integer id;


    public CachorroForm(Window dono, Cachorro existente) {
        super(dono, existente == null ? "Novo cachorro" : "Editar cachorro");
        id = existente == null ? null : existente.getIdCachorro();

        txtNascimento.setToolTipText("Formato dd/mm/aaaa");
        adicionar("Nome", txtNome);
        adicionar("Raça", txtRaca);
        adicionar("Nascimento (dd/mm/aaaa)", txtNascimento);
        adicionar("Linhagem / pedigree", txtLinhagem);
        adicionar("Custo de aquisição", txtCusto);
        adicionar("Status", cmbStatus);

        if (existente != null) {
            txtNome.setText(existente.getNome());
            txtRaca.setText(existente.getRaca());
            txtNascimento.setText(Conversor.data(existente.getDataNascimento()));
            txtLinhagem.setText(existente.getLinhagemPedigree());
            txtCusto.setText(Conversor.paraCampo(existente.getCustoAquisicao()));
            cmbStatus.setSelectedItem(existente.getStatus());
        }
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        Cachorro c = new Cachorro();
        c.setIdCachorro(id);
        c.setNome(txtNome.getText());
        c.setRaca(txtRaca.getText());
        c.setLinhagemPedigree(txtLinhagem.getText());
        c.setStatus((String) cmbStatus.getSelectedItem());
        try {
            c.setDataNascimento(Conversor.paraData(txtNascimento.getText(), "Nascimento"));
            c.setCustoAquisicao(Conversor.paraDecimal(txtCusto.getText(), "Custo de aquisição"));
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        String erro = c.validar();
        if (erro != null) {
            return erro;
        }
        if (id == null) {
            dao.inserir(c);
        } else if (!dao.atualizar(c)) {
            return NAO_ENCONTRADO;
        }
        return null;
    }
}
