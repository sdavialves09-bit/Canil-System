package view;

import java.awt.Window;
import java.sql.SQLException;

import javax.swing.JTextField;

import model.Fornecedor;
import model.FornecedorDAO;


public class FornecedorForm extends CadastroForm {

    private static final long serialVersionUID = 1L;

    private final JTextField txtNome = new JTextField(30);
    private final JTextField txtTelefone = new JTextField(15);
    private final JTextField txtEmail = new JTextField(30);
    private final JTextField txtTipo = new JTextField(30);

    private final FornecedorDAO dao = new FornecedorDAO();
    private final Integer id;


    public FornecedorForm(Window dono, Fornecedor existente) {
        super(dono, existente == null ? "Novo fornecedor" : "Editar fornecedor");
        id = existente == null ? null : existente.getIdFornecedor();

        adicionar("Nome", txtNome);
        adicionar("Telefone", txtTelefone);
        adicionar("E-mail", txtEmail);
        adicionar("Tipo fornecido", txtTipo);

        if (existente != null) {
            txtNome.setText(existente.getNome());
            txtTelefone.setText(existente.getTelefone());
            txtEmail.setText(existente.getEmail());
            txtTipo.setText(existente.getTipoFornecido());
        }
        montar();
    }

    @Override
    protected String gravar() throws SQLException {
        Fornecedor f = new Fornecedor();
        f.setIdFornecedor(id);
        f.setNome(txtNome.getText());
        f.setTelefone(txtTelefone.getText());
        f.setEmail(txtEmail.getText());
        f.setTipoFornecido(txtTipo.getText());

        String erro = f.validar();
        if (erro != null) {
            return erro;
        }
        if (id == null) {
            dao.inserir(f);
        } else if (!dao.atualizar(f)) {
            return NAO_ENCONTRADO;
        }
        return null;
    }
}
